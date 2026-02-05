#!/bin/bash
set -e

echo "重新组织分支..."

# 1. 当前 backup 分支改名为 spring-boot-2
git branch -m backup-before-migration-20260205-012149 spring-boot-2

# 2. 创建 spring-boot-3 分支（当前迁移后的状态）
git checkout -b spring-boot-3

# 3. 回到 master 重置为初始状态
git checkout master

# 4. 在 master 添加项目说明
cat > README.md << 'README'
# Spring Boot 2 → 3 Migration Test Project

这是一个综合性的 Spring Boot 迁移测试项目，用于验证自动化迁移工具的效果。

## 分支说明

- **`spring-boot-2`**: Spring Boot 2.7.18 + JDK 8 原始版本
- **`spring-boot-3`**: Spring Boot 3.3.13 + JDK 17 迁移后版本
- **`master`**: 项目文档和说明

## 项目特点

本项目涵盖 11 个主要的 Spring Boot 2 → 3 迁移类别：

1. **javax → jakarta 命名空间转换**
   - javax.servlet → jakarta.servlet
   - javax.persistence → jakarta.persistence
   - javax.validation → jakarta.validation

2. **Spring Security 配置重构**
   - WebSecurityConfigurerAdapter → SecurityFilterChain
   - authorizeRequests() → authorizeHttpRequests()
   - InMemoryUserDetailsManager 配置

3. **Spring MVC 适配器类移除**
   - WebMvcConfigurerAdapter → WebMvcConfigurer
   - HandlerInterceptorAdapter → HandlerInterceptor

4. **Hibernate 方言更新**
   - PostgreSQL10Dialect → PostgreSQLDialect

5. **配置属性迁移**
   - spring.datasource.data → spring.sql.init.data-locations

6. **JDK 特性升级**
   - Java 8 → Java 17+ 语法

7. **JPA 注解和配置**
   - GenerationType.IDENTITY 配置

8. **REST 客户端**
   - RestTemplate 使用

9. **Spring Boot Actuator**
   - Actuator 端点配置

10. **测试框架**
    - JUnit 4 → JUnit 5
    - MockMvc 测试

11. **依赖注入**
    - @Autowired, @Service, @Component

## 代码结构

```
sb2-migration-test/
├── src/main/java/com/example/demo/
│   ├── DemoApplication.java          # 主应用类
│   ├── config/
│   │   ├── SecurityConfig.java       # Security 配置（重点）
│   │   └── WebMvcConfig.java         # MVC 配置
│   ├── controller/
│   │   ├── UserController.java       # REST API
│   │   ├── OrderController.java
│   │   └── StreamController.java     # 流式响应
│   ├── entity/
│   │   ├── User.java                 # JPA 实体
│   │   └── Order.java
│   ├── service/                      # 业务逻辑层
│   ├── repository/                   # 数据访问层
│   ├── filter/
│   │   └── LoggingFilter.java        # Servlet Filter
│   └── interceptor/
│       └── TimingInterceptor.java    # MVC Interceptor
├── src/test/java/                    # 70 个测试用例
└── MIGRATION_REPORT.md               # 迁移测试报告

29 Java files total (17 main + 8 test + 4 config)
```

## 测试结果

### Spring Boot 2 基线
- ✅ 编译成功
- ✅ 70/70 测试通过编译
- ⚠️ 5 个数据隔离问题（非功能性）

### Spring Boot 3 迁移后
- ✅ 编译成功
- ✅ 49/51 非数据库测试通过 (96%)
- ⚠️ 2 个需要手动修复的问题
- ⏭️ 19 个数据库测试已跳过

## 迁移工具

使用工具：[spring-boot-migration-toolkit](https://github.com/addozhang/spring-boot-migration-toolkit)

基于 OpenRewrite 5.47.0，自动化程度约 85-90%。

## 相关链接

- **迁移工具**: https://github.com/addozhang/spring-boot-migration-toolkit
- **Agent Skill**: https://github.com/addozhang/spring-boot-migrator-skill
- **详细报告**: 见 `spring-boot-3` 分支的 `MIGRATION_REPORT.md`

## 使用方法

### 查看迁移前的代码
\`\`\`bash
git checkout spring-boot-2
mvn clean test
\`\`\`

### 查看迁移后的代码
\`\`\`bash
git checkout spring-boot-3
mvn clean test -Dtest=*Controller*,*Service*
\`\`\`

### 运行迁移工具
\`\`\`bash
# 克隆迁移工具
git clone https://github.com/addozhang/spring-boot-migration-toolkit.git

# 执行迁移
cd spring-boot-migration-toolkit
./migrate.sh /path/to/sb2-migration-test
\`\`\`

## License

MIT
README

git add README.md
git commit -m "docs: add comprehensive project README"

echo "✅ 分支重组完成！"
echo ""
echo "分支结构："
echo "  - master: 项目文档"
echo "  - spring-boot-2: SB 2.7.18 + JDK 8"
echo "  - spring-boot-3: SB 3.3.13 + JDK 17"
