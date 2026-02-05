# Spring Boot 2 项目完整验证测试方案

## 📋 测试概览

**目标**: 确保 Spring Boot 2.7 + Java 8 项目正确构建并运行，然后再测试迁移工具。

**测试阶段**:
1. ✅ 静态验证 (已完成)
2. 🔨 编译验证
3. 🧪 测试验证
4. 🚀 运行验证
5. 🌐 API 验证

---

## 阶段 1: 静态验证 ✅ (已完成)

**脚本**: `./verify-sb2-patterns.sh`

**结果**: 
- ✅ Spring Boot 2.7.x
- ✅ Java 1.8
- ✅ 40 处 javax.* imports
- ✅ 0 处 jakarta.* imports
- ✅ WebSecurityConfigurerAdapter
- ✅ HandlerInterceptorAdapter
- ✅ SB2 配置属性

---

## 阶段 2: 编译验证 🔨

### 步骤 2.1: 清理编译

```bash
cd ~/sb2-migration-test
mvn clean compile
```

**预期结果**: `BUILD SUCCESS`

**检查点**:
- ✅ 所有 Java 文件编译成功
- ✅ 没有 javax → jakarta 的错误
- ✅ 依赖下载成功

**如果失败**:
```bash
# 查看详细错误
mvn clean compile -X 2>&1 | tee compile.log

# 检查常见问题
grep -i "error" compile.log
grep -i "cannot find symbol" compile.log
```

---

## 阶段 3: 测试验证 🧪

### 步骤 3.1: 运行单元测试

```bash
mvn test
```

**预期结果**: 
- ✅ 8 个测试类运行
- ✅ 所有测试通过
- ✅ 测试覆盖率 60-70%

**测试清单**:
- [ ] DemoApplicationTests - 应用上下文加载
- [ ] UserControllerTest - User CRUD 端点
- [ ] OrderControllerTest - Order 端点
- [ ] StreamControllerTest - JDK 特性端点
- [ ] UserServiceTest - 业务逻辑
- [ ] OrderServiceTest - RestTemplate 集成
- [ ] UserRepositoryTest - JPA 仓库
- [ ] OrderRepositoryTest - 自定义查询

**如果失败**:
```bash
# 查看测试报告
cat target/surefire-reports/*.txt

# 只运行特定测试
mvn test -Dtest=UserControllerTest
```

### 步骤 3.2: 打包验证

```bash
mvn clean package
```

**预期结果**:
- ✅ BUILD SUCCESS
- ✅ target/demo-0.0.1-SNAPSHOT.jar 创建成功
- ✅ JAR 大小 ~35-45 MB

---

## 阶段 4: 运行验证 🚀

### 步骤 4.1: 启动应用

**终端 1** (启动应用):
```bash
cd ~/sb2-migration-test
mvn spring-boot:run
```

**预期输出**:
```
Started DemoApplication in X.XXX seconds
Tomcat started on port(s): 8080 (http)
```

**检查点**:
- ✅ 应用启动无错误
- ✅ 监听端口 8080
- ✅ H2 数据库初始化成功
- ✅ data.sql 执行成功
- ✅ Security 配置加载
- ✅ 拦截器注册成功

**如果失败**:
```bash
# 检查常见启动问题
grep -i "error" logs/spring.log
grep -i "failed" logs/spring.log

# 检查端口占用
lsof -i :8080
```

---

## 阶段 5: API 验证 🌐

**终端 2** (测试端点):

### 步骤 5.1: 健康检查

```bash
# 测试 Actuator
curl http://localhost:8080/actuator/health
```

**预期**: `{"status":"UP"}`

### 步骤 5.2: 认证测试

```bash
# 无认证 (应该 401)
curl -i http://localhost:8080/api/users

# 用户认证
curl -u user:password http://localhost:8080/api/users

# 管理员认证
curl -u admin:admin http://localhost:8080/api/users
```

**预期**:
- ✅ 无认证返回 401
- ✅ 用户认证返回 200
- ✅ 返回空数组 `[]` 或初始数据

### 步骤 5.3: 用户 CRUD 测试

```bash
# 创建用户
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -u user:password \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123",
    "fullName": "Test User"
  }'

# 列表 (分页)
curl -u user:password "http://localhost:8080/api/users?page=0&size=10"

# 获取单个 (假设 ID=1)
curl -u user:password http://localhost:8080/api/users/1

# 更新
curl -X PUT http://localhost:8080/api/users/1 \
  -H "Content-Type: application/json" \
  -u user:password \
  -d '{"email": "updated@example.com", "fullName": "Updated Name"}'

# 删除 (需要 admin)
curl -X DELETE http://localhost:8080/api/users/1 -u admin:admin
```

**预期**:
- ✅ POST 返回 201 Created
- ✅ GET 返回用户列表
- ✅ PUT 返回更新后的用户
- ✅ DELETE 用户认证返回 403，admin 返回 204

### 步骤 5.4: 订单 API 测试

```bash
# 创建订单
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -u user:password \
  -d '{
    "userId": 1,
    "productName": "Laptop",
    "quantity": 2,
    "totalPrice": 2000.00
  }'

# 订单列表
curl -u user:password "http://localhost:8080/api/orders?page=0&size=10"

# 按用户过滤
curl -u user:password "http://localhost:8080/api/orders?userId=1"
```

### 步骤 5.5: JDK 特性端点测试

```bash
# Optional API 示例
curl -u user:password http://localhost:8080/api/stream/optionals

# Collection 处理示例
curl -u user:password http://localhost:8080/api/stream/collections

# String API 示例
curl -u user:password http://localhost:8080/api/stream/text
```

**预期**: 返回 JSON 展示 JDK 8 模式

### 步骤 5.6: 拦截器和过滤器验证

查看日志，应该看到:
```
LoggingFilter: Request to /api/users
TimingInterceptor: Request URL: /api/users started at ...
TimingInterceptor: Request URL: /api/users completed in XXX ms
```

---

## 验证脚本汇总

### 快速验证脚本

```bash
#!/bin/bash
# 快速 API 验证

cd ~/sb2-migration-test

echo "🚀 启动应用 (后台)..."
mvn spring-boot:run > /dev/null 2>&1 &
APP_PID=$!

echo "⏳ 等待应用启动..."
sleep 20

echo ""
echo "🧪 测试 API..."

# 健康检查
echo "1️⃣  Health check..."
curl -s http://localhost:8080/actuator/health | jq .

# 用户列表
echo "2️⃣  User list..."
curl -s -u user:password http://localhost:8080/api/users | jq .

# 创建用户
echo "3️⃣  Create user..."
curl -s -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -u user:password \
  -d '{"username":"test","email":"test@example.com","password":"pass123","fullName":"Test"}' \
  | jq .

# Stream 端点
echo "4️⃣  Stream features..."
curl -s -u user:password http://localhost:8080/api/stream/optionals | jq .

echo ""
echo "✅ API 验证完成"
echo ""
echo "🛑 停止应用..."
kill $APP_PID
```

保存为 `quick-api-test.sh`

---

## 完整测试检查清单

### ✅ 阶段 1: 静态验证
- [x] Spring Boot 2.7.18
- [x] Java 1.8
- [x] javax.* imports
- [x] WebSecurityConfigurerAdapter
- [x] HandlerInterceptorAdapter
- [x] SB2 配置属性

### 🔨 阶段 2: 编译
- [ ] mvn clean compile 成功
- [ ] 无编译错误
- [ ] 依赖正确下载

### 🧪 阶段 3: 测试
- [ ] mvn test 通过
- [ ] 8 个测试类全部通过
- [ ] mvn package 成功

### 🚀 阶段 4: 运行
- [ ] 应用启动成功
- [ ] 端口 8080 监听
- [ ] 无启动错误

### 🌐 阶段 5: API
- [ ] Actuator health 返回 UP
- [ ] 认证工作正常
- [ ] User CRUD 端点正常
- [ ] Order 端点正常
- [ ] Stream 端点正常
- [ ] 拦截器日志输出
- [ ] 过滤器日志输出

---

## 🎯 完整测试命令序列

```bash
# 进入项目目录
cd ~/sb2-migration-test

# 阶段 1: 静态验证
./verify-sb2-patterns.sh

# 阶段 2: 编译
mvn clean compile

# 阶段 3: 测试
mvn test
mvn clean package

# 阶段 4-5: 运行和 API 验证
# 终端 1
mvn spring-boot:run

# 终端 2 (等待应用启动后)
curl http://localhost:8080/actuator/health
curl -u user:password http://localhost:8080/api/users
# ... 更多 API 测试
```

---

## ❌ 故障排除

### 编译失败
```bash
# 清理 Maven 缓存
rm -rf ~/.m2/repository/org/springframework/boot

# 强制更新
mvn clean compile -U
```

### 测试失败
```bash
# 跳过测试先打包
mvn clean package -DskipTests

# 单独运行失败的测试
mvn test -Dtest=FailedTestClass -X
```

### 应用启动失败
```bash
# 检查端口
lsof -i :8080

# 使用不同端口
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

---

## ✅ 验证成功标准

所有以下条件满足才算验证成功:

1. ✅ 静态验证无错误
2. ✅ mvn clean package 成功
3. ✅ 所有测试通过
4. ✅ 应用成功启动
5. ✅ 至少 3 个 API 端点返回正确响应
6. ✅ 日志中看到拦截器/过滤器输出

**验证成功后，即可进行迁移测试！**
