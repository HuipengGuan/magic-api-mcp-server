# Magic-API 脚本编写规范

> AI助手专用精简版

---

## 一、基本语法结构

### 1.1 变量定义

```javascript
var username = '张三';          // 字符串
var age = 25;                   // 整数
var price = 99.99::double;      // 明确类型转换
var isActive = true;            // 布尔值
var list = [1, 2, 3];           // 数组
var map = {name: '张三', age: 25};  // 映射
```

### 1.2 参数获取（自动注入）

```javascript
var page = page::int(1);        // URL参数 ?page=1
var size = size::int(10);       // URL参数 ?size=10
var bodyData = body;            // JSON请求体
var username = body.username;   // JSON嵌套属性
var token = header.token;       // 请求头参数
var id = path.id;               // 路径参数 /api/{id}
```

---

## 二、数据库操作（核心方法）

### 2.1 查询操作

**分页查询**（返回：`{total: 总数, list: [数据]}`）

```javascript
var result = db.table('user')
    .where()
    .like('name', `%${keyword}%`)
    .eq('status', 'active')
    .page(page, size);
```

**查询单条**（返回：对象或 null）

```javascript
var user = db.table('user')
    .where()
    .eq('id', id)
    .selectOne();
```

**查询列表**（返回：数组）

```javascript
var users = db.table('user')
    .where()
    .in('status', ['active', 'pending'])
    .select();
```

### 2.2 保存操作

**新增/更新**（自动判断主键）

```javascript
var savedId = db.table('user')
    .primary('id')
    .save({
        id: id,      // 有id则更新，无id则新增
        name: name,
        age: age
    });
```

**强制新增**（避免查询）

```javascript
var newId = db.table('user')
    .primary('id', () => uuid())  // 主键生成函数
    .insert(body, false);         // false表示不检查是否存在
```

### 2.3 删除操作

```javascript
// 单条删除
var deleted = db.table('user')
    .where()
    .eq('id', id)
    .delete();

// 批量删除
var deletedCount = db.table('user')
    .where()
    .in('id', ids)
    .delete();
```

---

## 三、SQL执行（参数绑定）

### 3.1 安全查询（使用 `#{}` 防注入）

```javascript
var users = db.select("""
    SELECT id, name, email
    FROM user
    WHERE status = #{status}
      AND age > #{minAge}
    ORDER BY create_time DESC
    LIMIT #{size} OFFSET #{offset}
""");
```

### 3.2 查询单值和数量

```javascript
var count = db.selectInt("SELECT COUNT(*) FROM user WHERE status = #{status}");
var email = db.selectValue("SELECT email FROM user WHERE id = #{id}");
```

### 3.3 更新操作

```javascript
var affected = db.update("""
    UPDATE user
    SET name = #{name}, age = #{age}
    WHERE id = #{id}
""");
```

### 3.4 动态SQL（使用 `?{}` 条件）

```javascript
var sql = """
    SELECT * FROM user
    WHERE 1=1
    ?{status != null, AND status = #{status}}
    ?{keyword != null, AND name LIKE '%${keyword}%'}
    ORDER BY id DESC
""";
var result = db.select(sql);
```

---

## 四、参数验证与处理

### 4.1 类型转换（推荐方式）

```javascript
var pageNum = page::int(1);           // 转整数，失败返回1
var price = price::double(0.0);       // 转浮点数
var isValid = active::boolean(false); // 转布尔值
var date = createTime::date();        // 转日期
```

### 4.2 必填验证

```javascript
if (!username || username.trim() === '') {
    exit 400, '用户名不能为空';
}
```

### 4.3 范围验证

```javascript
if (age < 0 || age > 150) {
    exit 400, '年龄必须在0-150之间';
}
```

### 4.4 默认值处理

```javascript
var status = status || 'active';      // 空值用'active'
var pageSize = size ?? 10;            // 仅null/undefined用10
```

---

## 五、文件上传处理

```javascript
import request;

var file = request.getFile('file');
if (file) {
    // 验证文件类型
    var allowedTypes = ['image/jpeg', 'image/png'];
    if (!allowedTypes.contains(file.getContentType())) {
        exit 400, '只支持JPEG、PNG格式';
    }
    
    // 验证大小（5MB）
    if (file.getSize() > 5 * 1024 * 1024) {
        exit 400, '文件不能超过5MB';
    }
    
    // 生成安全文件名
    var ext = file.getOriginalFilename().substringAfterLast('.');
    var filename = Date.now() + '_' + Math.random().toString(36).substr(2) + '.' + ext;
    
    // 保存文件
    var savePath = '/uploads/' + filename;
    file.transferTo(new java.io.File(savePath));
}
```

---

## 六、条件构建（动态查询）

```javascript
var query = db.table('user').where();

// 动态添加条件
if (keyword) {
    query.like('name', `%${keyword}%`);
}
if (minAge) {
    query.gte('age', minAge::int);
}
if (maxAge) {
    query.lte('age', maxAge::int);
}
if (statusList && statusList.length > 0) {
    query.in('status', statusList);
}

// 执行查询
var result = query.page(page, size);
```

---

## 七、最佳实践模板

### 7.1 分页查询接口

```javascript
var page = page::int(1);
var size = size::int(10);
var keyword = keyword || '';

if (size < 1 || size > 100) {
    exit 400, '每页条数1-100';
}

var result = db.table('user')
    .column('id, name, email, create_time')
    .where()
    .like('name', `%${keyword}%`)
    .eq('status', 'active')
    .page(page, size);

return {
    success: true,
    data: result.list,
    pagination: {
        page: page,
        size: size,
        total: result.total
    }
};
```

### 7.2 保存接口

```javascript
var { name, email, age } = body;

// 参数验证
if (!name || name.trim().length < 2) {
    exit 400, '姓名至少2个字符';
}
if (email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    exit 400, '邮箱格式错误';
}

// 检查重复
var exists = db.selectInt("""
    SELECT COUNT(*) FROM user
    WHERE email = #{email} AND id != #{id ?: -1}
""");
if (exists > 0) {
    exit 400, '邮箱已存在';
}

// 保存数据
var userId = db.table('user')
    .primary('id', () => uuid())
    .save({
        id: id,
        name: name.trim(),
        email: email,
        age: age::int(),
        update_time: new Date()
    });

return {
    success: true,
    message: id ? '更新成功' : '新增成功',
    data: { id: userId }
};
```

### 7.3 批量操作（事务）

```javascript
var result = db.transaction(() => {
    var successCount = 0;
    
    for (var item in items) {
        var affected = db.table('order_item')
            .insert({
                order_id: orderId,
                product_id: item.product_id,
                quantity: item.quantity,
                price: item.price
            });
        successCount += affected;
    }
    
    return successCount;
});
```

---

## 八、高级特性

```javascript
// 缓存查询（5分钟）
var cachedUsers = db.cache('users', 300)
    .select("SELECT * FROM user WHERE status = 'active'");

// 数据源切换
var slaveData = db.slave.select("SELECT * FROM log ORDER BY id DESC LIMIT 100");

// 列名转换（蛇形转驼峰）
var users = db.camel().select("SELECT user_name, create_time FROM user");

// MyBatis动态SQL
var sql = """
    SELECT * FROM user
    <where>
        <if test="name != null">AND name = #{name}</if>
        <if test="status != null">AND status = #{status}</if>
        <if test="minAge != null">AND age >= #{minAge}</if>
        <if test="maxAge != null">AND age <= #{maxAge}</if>
    </where>
    ORDER BY id DESC
""";
var users = db.select(sql, { name: name, status: status });
```

---

## 九、关键注意事项

| 序号 | 注意事项 |
|:---:|---------|
| 1 | 永远使用 `#{param}` 进行SQL参数绑定，避免注入 |
| 2 | 分页必须限制条数（建议 10-100） |
| 3 | 重要操作使用事务 `db.transaction()` |
| 4 | 上传文件必须验证类型和大小 |
| 5 | 敏感数据加密存储 |
| 6 | 错误信息明确，不要暴露系统细节 |
| 7 | 复杂逻辑添加注释 |
| 8 | 变量使用有意义的英文命名 |

---

## 快速参考卡片

### 参数获取

| 类型 | 语法 | 示例 |
|-----|------|-----|
| URL参数 | `name::type(default)` | `page = page::int(1)` |
| Body参数 | `body.属性名` | `data = body.username` |
| 头部参数 | `header.属性名` | `token = header.token` |
| 路径参数 | `path.属性名` | `id = path.id` |

### 数据库操作

| 操作 | 方法 |
|-----|------|
| 查询列表 | `.select()` |
| 查询单条 | `.selectOne()` |
| 分页查询 | `.page(page, size)` |
| 新增/更新 | `.save(data)` |
| 条件构建 | `.where().eq().like().in()` |

### SQL执行

| 语法 | 用途 |
|-----|------|
| `#{param}` | 安全参数绑定（防注入） |
| `${param}` | 字符串拼接（慎用） |
| `?{cond, sql}` | 动态条件语句 |

### 参数验证

| 操作 | 语法 |
|-----|------|
| 类型转换 | `value::type(default)` |
| 必填验证 | `if (!value) exit 400, 'msg'` |
| 格式验证 | 正则表达式 |

### 文件上传

```javascript
request.getFile('name')  // 获取文件
// 必须验证：类型、大小
// 必须使用：安全文件名
```

### 最佳实践

| 实践 | 说明 |
|-----|------|
| 分页限制 | `size ≤ 100` |
| 错误处理 | `exit 状态码, '消息'` |
| 事务操作 | `db.transaction(() => {})` |
| 缓存使用 | `db.cache(name, ttl)` |
