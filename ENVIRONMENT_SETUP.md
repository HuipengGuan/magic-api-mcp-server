# Magic API 项目环境配置指南

## 环境要求

在运行 Magic API 项目之前，您需要安装以下软件：

### 1. Java Development Kit (JDK) 1.8+

**下载地址**: https://www.oracle.com/java/technologies/javase/javase8-archive-downloads.html

**安装步骤**:
1. 下载适合您系统的 JDK 安装包
2. 运行安装程序，按照提示完成安装
3. 配置环境变量：
   - 新建系统变量 `JAVA_HOME`，值为 JDK 安装路径（如：`C:\Program Files\Java\jdk1.8.0_XXX`）
   - 在系统变量 `Path` 中添加 `%JAVA_HOME%\bin`

**验证安装**:
```cmd
java -version
javac -version
```

### 2. Apache Maven 3.6+

**下载地址**: https://maven.apache.org/download.cgi

**安装步骤**:
1. 下载 Maven 二进制文件（apache-maven-3.x.x-bin.zip）
2. 解压到指定目录（如：`C:\Program Files\Apache\maven`）
3. 配置环境变量：
   - 新建系统变量 `MAVEN_HOME`，值为 Maven 解压路径
   - 在系统变量 `Path` 中添加 `%MAVEN_HOME%\bin`

**验证安装**:
```cmd
mvn -version
```

### 3. MySQL 5.7+

**下载地址**: https://dev.mysql.com/downloads/mysql/

**安装步骤**:
1. 下载 MySQL 安装程序
2. 运行安装程序，选择 "Developer Default" 或 "Server only"
3. 设置 root 用户密码（建议设置为 `123456` 以匹配项目配置）
4. 启动 MySQL 服务

**验证安装**:
```cmd
mysql -u root -p
```

## 项目启动步骤

### 1. 创建数据库

使用 MySQL 客户端或命令行工具执行以下命令：

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS `magic-api-new` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE `magic-api-new`;

-- 执行项目中的 init.sql 脚本
SOURCE src/main/resources/sql/init.sql;
```

### 2. 修改数据库配置

编辑 `src/main/resources/application.yml` 文件，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/magic-api-new?autoReconnect=true&useUnicode=true&characterEncoding=utf-8&autoReconnect=true&serverTimezone=Asia/Shanghai
    username: root  # 修改为你的数据库用户名
    password: 123456  # 修改为你的数据库密码
```

### 3. 编译和启动项目

```cmd
# 编译项目
mvn clean compile

# 启动项目
mvn spring-boot:run
```

### 4. 访问应用

项目启动成功后，访问以下地址：

- **Magic API 管理界面**: http://localhost:9999/api/web/index.html
- **默认用户名**: admin
- **默认密码**: 123456

## 常见问题解决

### 问题1: 找不到 java 命令
**解决方案**: 检查 JAVA_HOME 环境变量是否正确设置，确保 JDK 已正确安装。

### 问题2: 找不到 mvn 命令
**解决方案**: 检查 MAVEN_HOME 环境变量是否正确设置，确保 Maven 已正确安装。

### 问题3: 数据库连接失败
**解决方案**: 
- 检查 MySQL 服务是否启动
- 验证数据库连接信息是否正确
- 确认数据库 `magic-api-new` 已创建

### 问题4: 端口 9999 被占用
**解决方案**: 
- 修改 `application.yml` 中的 `server.port` 配置
- 或者停止占用 9999 端口的其他服务

## IDE 推荐

推荐使用以下 IDE 进行开发：

- **IntelliJ IDEA**: https://www.jetbrains.com/idea/
- **Eclipse**: https://www.eclipse.org/downloads/
- **Visual Studio Code**: https://code.visualstudio.com/

## 下一步

环境配置完成后，您可以：

1. 启动项目并访问 Magic API 管理界面
2. 创建您的第一个 API 接口
3. 学习 Magic API 的高级功能
4. 参考官方文档进行深入开发

## 获取帮助

如果遇到问题，可以：

1. 查看项目 README.md 文件
2. 访问 [Magic API 官方文档](https://www.ssssssss.org/magic-api)
3. 在项目 Issues 中提问