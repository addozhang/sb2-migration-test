# 🧪 本地测试指南

## ⚠️ 重要说明

OpenClaw 沙箱环境中**没有安装 Maven 和 Java**，需要在你的**本地开发环境**中进行测试。

---

## 📋 前提条件

确保本地环境已安装:
- ✅ **Java 8** (JDK 1.8) 或更高版本
- ✅ **Maven 3.6+**
- ✅ **Git** (可选，用于版本控制)

验证安装:
```bash
java -version   # 应显示 1.8.x 或更高
mvn -version    # 应显示 Maven 版本
```

---

## 🚀 快速开始

### 步骤 1: 复制项目到本地

**如果在同一台机器**:
```bash
# 项目已在 ~/sb2-migration-test/
cd ~/sb2-migration-test
```

**如果在不同机器** (通过 SCP/rsync):
```bash
# 从服务器复制到本地
scp -r user@server:~/sb2-migration-test ~/sb2-migration-test
cd ~/sb2-migration-test
```

**或通过 Git** (如果已推送):
```bash
git clone <your-repo-url>
cd sb2-migration-test
```

---

## ✅ 测试步骤

### 阶段 1: 静态验证 ✅ (已完成)

```bash
./verify-sb2-patterns.sh
```

**结果**: ✅ 0 错误，0 警告

---

### 阶段 2: 编译验证 🔨

```bash
mvn clean compile
```

**预期输出**:
```
[INFO] BUILD SUCCESS
[INFO] Total time: 10-30 s
```

**如果失败**:
- 检查 Java 版本是否 >= 1.8
- 运行 `mvn clean compile -X` 查看详细错误
- 检查网络连接 (下载依赖)

---

### 阶段 3: 测试验证 🧪

```bash
# 运行所有测试
mvn test
```

**预期输出**:
```
Tests run: XX, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

**测试文件**:
- DemoApplicationTests
- UserControllerTest
- OrderControllerTest  
- StreamControllerTest
- UserServiceTest
- OrderServiceTest
- UserRepositoryTest
- OrderRepositoryTest

**完整打包**:
```bash
mvn clean package
```

**生成文件**: `target/demo-0.0.1-SNAPSHOT.jar` (~35-45 MB)

---

### 阶段 4: 运行验证 🚀

**启动应用**:
```bash
mvn spring-boot:run
```

**预期输出**:
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::        (v2.7.18)

...
Started DemoApplication in X.XXX seconds
```

**监听端口**: 8080

**日志中应该看到**:
- ✅ H2 数据库初始化
- ✅ data.sql 执行
- ✅ SecurityConfig 加载
- ✅ TimingInterceptor 注册
- ✅ LoggingFilter 注册

**停止**: `Ctrl+C`

---

### 阶段 5: API 验证 🌐

**打开新终端**，运行以下测试:

#### 5.1 健康检查
```bash
curl http://localhost:8080/actuator/health
```
**预期**: `{"status":"UP"}`

#### 5.2 认证测试
```bash
# 无认证 (应返回 401)
curl -i http://localhost:8080/api/users

# 用户认证 (应返回 200)
curl -u user:password http://localhost:8080/api/users
```

#### 5.3 创建用户
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -u user:password \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123",
    "fullName": "Test User"
  }'
```
**预期**: `201 Created` + 用户 JSON

#### 5.4 用户列表 (分页)
```bash
curl -u user:password "http://localhost:8080/api/users?page=0&size=10"
```
**预期**: 分页响应

#### 5.5 获取用户
```bash
curl -u user:password http://localhost:8080/api/users/1
```

#### 5.6 更新用户
```bash
curl -X PUT http://localhost:8080/api/users/1 \
  -H "Content-Type: application/json" \
  -u user:password \
  -d '{"email": "updated@example.com", "fullName": "Updated Name"}'
```

#### 5.7 删除用户 (需要 admin)
```bash
# 用 user 删除 (应返回 403)
curl -X DELETE http://localhost:8080/api/users/1 -u user:password

# 用 admin 删除 (应返回 204)
curl -X DELETE http://localhost:8080/api/users/1 -u admin:admin
```

#### 5.8 订单 API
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
```

#### 5.9 JDK 特性端点
```bash
# Optional API
curl -u user:password http://localhost:8080/api/stream/optionals

# Collection 处理
curl -u user:password http://localhost:8080/api/stream/collections

# String API
curl -u user:password http://localhost:8080/api/stream/text
```

---

## 📊 验证检查清单

完成以下所有项才算验证成功:

- [ ] ✅ 阶段 1: 静态验证通过
- [ ] 🔨 阶段 2: mvn clean compile 成功
- [ ] 🧪 阶段 3: mvn test 全部通过
- [ ] 🧪 阶段 3: mvn package 成功
- [ ] 🚀 阶段 4: 应用启动成功
- [ ] 🌐 阶段 5: /actuator/health 返回 UP
- [ ] 🌐 阶段 5: 认证工作正常
- [ ] 🌐 阶段 5: User CRUD 端点正常
- [ ] 🌐 阶段 5: Order 端点正常
- [ ] 🌐 阶段 5: Stream 端点正常

---

## 🎯 一键测试脚本

将以下内容保存为 `run-all-tests.sh`:

```bash
#!/bin/bash
set -e

echo "=========================================="
echo "  Spring Boot 2 项目完整测试"
echo "=========================================="

# 阶段 1: 静态验证
echo ""
echo "阶段 1: 静态验证..."
./verify-sb2-patterns.sh || exit 1

# 阶段 2: 编译
echo ""
echo "阶段 2: 编译..."
mvn clean compile || exit 1

# 阶段 3: 测试
echo ""
echo "阶段 3: 运行测试..."
mvn test || exit 1

echo ""
echo "阶段 3: 打包..."
mvn clean package || exit 1

# 阶段 4-5: 启动和 API 测试
echo ""
echo "阶段 4: 启动应用..."
mvn spring-boot:run > app.log 2>&1 &
APP_PID=$!

echo "等待应用启动 (20秒)..."
sleep 20

echo ""
echo "阶段 5: API 测试..."

# 健康检查
echo "  - 健康检查..."
curl -s http://localhost:8080/actuator/health | grep -q "UP" && echo "    ✅ Health check OK" || echo "    ❌ Health check failed"

# 用户列表
echo "  - 用户列表..."
curl -s -u user:password http://localhost:8080/api/users > /dev/null && echo "    ✅ User list OK" || echo "    ❌ User list failed"

# 创建用户
echo "  - 创建用户..."
curl -s -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -u user:password \
  -d '{"username":"test","email":"test@example.com","password":"pass","fullName":"Test"}' \
  > /dev/null && echo "    ✅ Create user OK" || echo "    ❌ Create user failed"

# Stream 端点
echo "  - Stream 端点..."
curl -s -u user:password http://localhost:8080/api/stream/optionals > /dev/null && echo "    ✅ Stream OK" || echo "    ❌ Stream failed"

echo ""
echo "=========================================="
echo "  ✅ 所有测试完成！"
echo "=========================================="

echo ""
echo "停止应用..."
kill $APP_PID

echo "查看应用日志: tail -50 app.log"
```

运行:
```bash
chmod +x run-all-tests.sh
./run-all-tests.sh
```

---

## ❌ 常见问题

### Q: Maven 下载依赖慢
**A**: 配置国内镜像 (~/.m2/settings.xml):
```xml
<mirrors>
  <mirror>
    <id>aliyun</id>
    <mirrorOf>central</mirrorOf>
    <url>https://maven.aliyun.com/repository/public</url>
  </mirror>
</mirrors>
```

### Q: 端口 8080 被占用
**A**: 使用其他端口:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

### Q: 测试失败
**A**: 查看详细日志:
```bash
mvn test -X
cat target/surefire-reports/*.txt
```

### Q: 编译失败
**A**: 清理并强制更新:
```bash
mvn clean compile -U
```

---

## ✅ 验证成功后

所有测试通过后，即可进行 Spring Boot 2 → 3 迁移测试:

```bash
# 使用 standalone toolkit
cd ~/sb2-migration-test
~/spring-boot-migration-toolkit/migrate.sh

# 或使用 OpenClaw skill
# openclaw: "使用 spring-boot-migrator skill 迁移 ~/sb2-migration-test"
```

---

## 📞 需要帮助？

- 查看 `TEST_PLAN.md` - 完整测试方案
- 查看 `verify-sb2-patterns.sh` - 静态验证脚本
- 查看 `validate.sh` - 迁移后验证脚本
- 查看日志: `app.log`, `target/surefire-reports/`

**祝测试顺利！** 🚀
