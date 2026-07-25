```
# 零食健康测评APP Snack-Health-App
前后端分离移动端课程项目
客户端：Android Java
后端：SpringBoot 3 + MySQL

## 项目模块
- android-client：Android移动端源码
- springboot-server：后端服务源码

## 功能
1. 零食信息检索、多维度健康自动评分
2. SQLite本地离线缓存、收藏、浏览历史管理
3. 用户登录注册、图片上传、深色模式适配
4. RESTful接口前后端交互

## 技术栈
Java、Android SDK、Fragment、SQLite、SharedPreferences
SpringBoot、MyBatis、MySQL、Git、JUnit、Postman

## 本地运行教程
### 后端
1. 创建MySQL数据库 `snack_db`，执行项目内sql建表脚本
2. 在 `application.properties` 添加数据库配置，参考模板：
```

spring.datasource.url=jdbc:mysql://localhost:3306/snack_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false
spring.datasource.username=text
spring.datasource.password=123456

```
3. 修改为本地MySQL账号密码，启动SpringBoot主程序

### Android客户端
1. Android Studio导入android-client
2. 修改网络请求BASE_URL服务地址
3. 模拟器/真机运行

## 补充
开发调试使用Logcat查看堆栈日志排查异常；支持JUnit单元测试。
项目持续维护中，后续计划完善异常处理逻辑。

```