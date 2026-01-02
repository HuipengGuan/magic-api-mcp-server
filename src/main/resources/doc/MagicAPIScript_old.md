Magic-API 脚本编写规范（AI助手专用版）
📋 一、基础语法规范
1.1 变量定义
```javascript
var 变量名 = 值;  // 使用 var 定义变量
// 示例：
var userName = '张三';
var userAge = 25;
```
1.2 参数接收方式
```javascript
// 1. GET请求参数（URL参数）
var page = page;      // 自动获取 ?page=1 中的 page 参数
var size = size;      // 自动获取 ?size=10 中的 size 参数

// 2. POST请求参数（JSON Body）
var userData = body;  // 获取整个请求体
var username = body.username;  // 获取嵌套属性

// 3. 其他类型参数
var token = header.token;    // 请求头参数
var id = path.id;           // 路径参数（如 /api/users/{id}）
```
🗄️ 二、数据库操作
2.1 查询操作
基础查询
```javascript
// 查询列表（返回数组）
return db.table('表名')
    .column('字段1, 字段2 AS 别名')  // 可选：指定字段和别名
    .where()
        .eq('状态字段', 'active')    // 等于条件
        .gt('数字字段', 10)         // 大于条件
        .like('文本字段', '%关键词%') // 模糊查询
        .in('ID字段', [1, 2, 3])     // IN查询
    .select();  // 返回：[{字段1: 值1, 字段2: 值2}, ...]

// 查询单条（返回对象）
return db.table('表名')
    .where()
        .eq('id', 123)
    .selectOne();  // 返回：{字段: 值}

// 查询数量
return db.table('表名').where().count();
```
分页查询
```javascript
// 方式1：自动分页（使用 page 和 size 参数）
return db.table('表名')
    .where()
        .like('name', `%${keyword}%`)
    .page();  // 返回：{total: 总数, list: [数据数组]}

// 方式2：手动分页
var page = page || 1;      // 当前页码，默认1
var size = size || 10;     // 每页条数，默认10
var offset = (page - 1) * size;

return db.table('表名')
    .where()
        .eq('status', 'active')
    .page(offset, size);  // 注意：第一个参数是偏移量，第二个是条数
```
2.2 保存操作
新增或修改
```javascript
// 自动判断新增或修改（根据主键是否存在）
return db.table('表名')
    .primary('id')  // 指定主键字段
    .save({
        id: id,           // 如果id存在则修改，不存在则新增
        name: name,
        age: age
    });

// 强制新增（不检查是否存在）
return db.table('表名')
    .primary('id')
    .save(body, false);  // 第二个参数false表示不检查
```
单独新增
```javascript
return db.table('表名')
    .primary('id', () => uuid())  // 主键自动生成UUID
    .insert({
        name: '张三',
        email: 'zhangsan@example.com'
    });
```
单独修改
```javascript
return db.table('表名')
    .primary('id')
    .update({
        id: 123,      // 必须包含主键
        name: '新名称'
    });
```
2.3 删除操作
```javascript
// 根据条件删除
return db.table('表名')
    .where()
        .eq('id', 123)
    .delete();

// 批量删除
return db.table('表名')
    .where()
        .in('id', [1, 2, 3])
    .delete();
```
🔍 三、SQL语句执行
3.1 查询语句
```javascript
// 查询列表（返回数组）
var users = db.select("""
    SELECT id, name, age 
    FROM sys_user 
    WHERE status = #{status} 
    LIMIT 10
""");

// 查询单条（返回对象）
var user = db.selectOne("""
    SELECT * FROM sys_user WHERE id = #{id}
""");

// 查询数量（返回数字）
var count = db.selectInt("""
    SELECT COUNT(*) FROM sys_user WHERE age > #{minAge}
""");
```
3.2 更新/删除语句
```javascript
// 更新操作（返回影响行数）
var affectedRows = db.update("""
    UPDATE sys_user 
    SET name = #{name}, age = #{age}
    WHERE id = #{id}
""");

// 删除操作（返回影响行数）
var deletedCount = db.update("""
    DELETE FROM sys_user WHERE id = #{id}
""");
```
3.3 参数绑定
```javascript
// 安全方式：#{参数名}（预编译，防SQL注入）
var result = db.select("SELECT * FROM user WHERE name = #{name}");

// 危险方式：${参数名}（字符串拼接，需自行处理）
var result = db.select("SELECT * FROM user WHERE name = '${name}'");  // 不推荐！
```
🛡️ 四、参数验证与处理
4.1 类型转换
```javascript
// 基本类型转换
var pageNum = page::int;          // 转为整数（失败时返回0）
var price = price::double;        // 转为浮点数
var isActive = active::boolean;   // 转为布尔值
var dateStr = '2024-01-01'::date; // 转为日期

// 带默认值的转换
var page = page::int(1);          // 转换失败时返回默认值1
var price = price::double(0.0);   // 转换失败时返回0.0

// JSON字符串转换
var jsonStr = '{"name":"张三"}';
var jsonObj = jsonStr::json;      // 转为JSON对象
```
4.2 验证函数
必填验证
```javascript
// 简单验证
if (!username || username.trim() === '') {
    exit 400, '用户名不能为空';
}

// 带长度验证
if (!password || password.length < 6) {
    exit 400, '密码至少6位';
}

// 邮箱格式验证
if (email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    exit 400, '邮箱格式不正确';
}
```
数值范围验证
```javascript
// 年龄范围
if (age < 0 || age > 150) {
    exit 400, '年龄必须在0-150之间';
}

// 分页大小限制
if (pageSize < 1 || pageSize > 100) {
    exit 400, '每页条数必须在1-100之间';
}
```
枚举值验证
```javascript
var validGenders = ['male', 'female', 'other'];
if (gender && !validGenders.contains(gender)) {
    exit 400, '性别参数值无效，可选值：' + validGenders.join(', ');
}
```
4.3 默认值处理
```javascript
// 使用 || 运算符（0、false、空字符串也会被替换）
var page = page || 1;
var enabled = enabled || true;

// 使用 ?? 运算符（仅null/undefined时替换）
var page = page ?? 1;

// 三元运算符
var status = status ? status : 'active';
```
📁 五、文件上传处理
```javascript
import request;
import 'java.io.File' as File;

// 1. 获取上传文件
var file = request.getFile('file');
if (!file) {
    exit 400, '请选择要上传的文件';
}

// 2. 验证文件类型
var allowedTypes = ['image/jpeg', 'image/png', 'image/gif'];
if (!allowedTypes.contains(file.getContentType())) {
    exit 400, '只支持JPEG、PNG、GIF格式的图片';
}

// 3. 验证文件大小（5MB限制）
var maxSize = 5 * 1024 * 1024; // 5MB
if (file.getSize() > maxSize) {
    exit 400, '文件大小不能超过5MB';
}

// 4. 生成安全文件名
var originalName = file.getOriginalFilename();
var extension = originalName.substring(originalName.lastIndexOf('.'));
var safeName = Date.now() + '_' + Math.random().toString(36).substr(2) + extension;

// 5. 保存文件
var saveDir = '/uploads/' + new Date().format('yyyy/MM/dd');
var savePath = saveDir + '/' + safeName;

// 创建目录（如果不存在）
new File(saveDir).mkdirs();
file.transferTo(new File(savePath));

// 6. 返回结果
return {
    success: true,
    fileName: originalName,
    filePath: savePath,
    fileSize: file.getSize(),
    fileType: file.getContentType()
};
```
🔄 六、条件构建辅助
6.1 动态条件构建
```javascript
var query = db.table('sys_user').where();

// 根据参数动态添加条件
if (name) {
    query.like('user_name', `%${name}%`);
}

if (minAge) {
    query.gte('age', minAge::int);
}

if (maxAge) {
    query.lte('age', maxAge::int);
}

if (gender) {
    query.eq('gender', gender);
}

if (statusList && statusList.length > 0) {
    query.in('status', statusList);
}

// 执行查询
return query.select();
```
6.2 条件函数封装
```javascript
// 封装条件构建器
var buildQuery = (tableName, filters) => {
    var query = db.table(tableName).where();
    
    filters.each(filter => {
        var { field, operator, value, condition = true } = filter;
        
        if (condition && value != null && value !== '') {
            switch(operator) {
                case 'eq': query.eq(field, value); break;
                case 'like': query.like(field, `%${value}%`); break;
                case 'gt': query.gt(field, value); break;
                case 'gte': query.gte(field, value); break;
                case 'lt': query.lt(field, value); break;
                case 'lte': query.lte(field, value); break;
                case 'in': query.in(field, value); break;
            }
        }
    });
    
    return query;
};

// 使用示例
var query = buildQuery('sys_user', [
    { field: 'name', operator: 'like', value: keyword },
    { field: 'age', operator: 'gte', value: minAge },
    { field: 'status', operator: 'eq', value: 'active', condition: status != null }
]);

return query.page();
```
📝 七、完整示例
7.1 用户注册接口
```javascript
// 1. 接收参数
var { username, password, email, phone, gender = 'male' } = body;

// 2. 参数验证
if (!username || username.trim().length < 3) {
    exit 400, '用户名至少3个字符';
}

if (!password || password.length < 6) {
    exit 400, '密码至少6位';
}

if (email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    exit 400, '邮箱格式不正确';
}

// 3. 检查用户名是否已存在
var exists = db.selectInt("""
    SELECT COUNT(*) FROM sys_user WHERE username = #{username}
""");

if (exists > 0) {
    exit 400, '用户名已存在';
}

// 4. 保存用户（主键自动生成）
var userId = db.table('sys_user')
    .primary('id', () => uuid())
    .insert({
        username: username.trim(),
        password: password,  // 实际应加密
        email: email,
        phone: phone,
        gender: gender,
        create_time: new Date(),
        status: 'active'
    });

// 5. 返回结果
return {
    success: true,
    message: '注册成功',
    data: { userId: userId }
};
```
7.2 分页查询接口
```javascript
// 1. 接收参数并设置默认值
var page = page::int(1);
var size = size::int(10);
var keyword = keyword || '';
var status = status || 'active';

// 2. 验证参数
if (page < 1) exit 400, '页码不能小于1';
if (size < 1 || size > 100) exit 400, '每页条数必须在1-100之间';

// 3. 构建查询
var query = db.table('sys_user')
    .column('id, username, email, phone, gender, create_time')
    .where()
        .eq('status', status);

// 4. 添加关键词搜索
if (keyword) {
    query.like('username', `%${keyword}%`);
}

// 5. 执行分页查询
var result = query.page(page, size);

// 6. 返回结果
return {
    success: true,
    data: result,
    page: page,
    size: size,
    total: result.total
};
```
7.3 批量删除接口
```javascript
// 1. 接收ID数组
var ids = ids;  // 如：[1, 2, 3]

// 2. 验证参数
if (!ids || !Array.isArray(ids) || ids.length === 0) {
    exit 400, '请选择要删除的数据';
}

// 3. 限制一次性删除数量
if (ids.length > 100) {
    exit 400, '一次性最多删除100条数据';
}

// 4. 执行删除（使用事务）
var result = db.transaction(() => {
    return db.table('sys_user')
        .where()
            .in('id', ids)
        .delete();
});

// 5. 返回结果
return {
    success: true,
    message: `成功删除 ${result} 条数据`,
    deletedCount: result
};
```
7.4 数据统计接口
```javascript
// 1. 接收统计参数
var startDate = startDate::date;
var endDate = endDate::date;
var groupBy = groupBy || 'day';  // day/month/year

// 2. 验证日期范围
if (!startDate || !endDate) {
    exit 400, '请指定统计日期范围';
}

if (startDate > endDate) {
    exit 400, '开始日期不能晚于结束日期';
}

// 3. 根据分组类型构建SQL
var dateFormat;
switch(groupBy) {
    case 'day': dateFormat = '%Y-%m-%d'; break;
    case 'month': dateFormat = '%Y-%m'; break;
    case 'year': dateFormat = '%Y'; break;
    default: dateFormat = '%Y-%m-%d';
}

// 4. 执行统计查询
var stats = db.select("""
    SELECT 
        DATE_FORMAT(create_time, #{dateFormat}) as period,
        COUNT(*) as count,
        SUM(amount) as total_amount,
        AVG(amount) as avg_amount
    FROM orders
    WHERE create_time >= #{startDate}
        AND create_time <= #{endDate}
        AND status = 'completed'
    GROUP BY DATE_FORMAT(create_time, #{dateFormat})
    ORDER BY period
""");

// 5. 返回统计结果
return {
    success: true,
    data: stats,
    startDate: startDate,
    endDate: endDate,
    groupBy: groupBy
};
```
💡 八、最佳实践提示
8.1 安全建议
永远使用 #{参数} 进行SQL参数绑定

上传文件必须验证类型和大小

敏感数据（密码）必须加密存储

重要的删除操作需要二次确认

8.2 性能建议
分页查询必须限制每页条数（默认10-100条）

列表查询只返回必要字段

大数据量操作使用分批处理

频繁查询考虑添加缓存

8.3 代码规范
变量使用有意义的英文命名

复杂逻辑添加注释说明

错误信息清晰明确

保持代码简洁，避免嵌套过深
