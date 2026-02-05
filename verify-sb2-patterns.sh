#!/bin/bash
# Spring Boot 2 项目静态验证脚本

echo "=========================================="
echo "  Spring Boot 2 项目静态验证"
echo "=========================================="
echo ""

ERRORS=0
WARNINGS=0

# 1. 检查 Spring Boot 版本
echo "1️⃣  检查 Spring Boot 版本..."
if grep -q "<version>2\.7" pom.xml; then
    echo "   ✅ Spring Boot 2.7.x"
else
    echo "   ❌ Spring Boot 版本不正确"
    ((ERRORS++))
fi

# 2. 检查 Java 版本
echo "2️⃣  检查 Java 版本..."
if grep -q "<java.version>1\.8</java.version>" pom.xml; then
    echo "   ✅ Java 1.8"
else
    echo "   ❌ Java 版本不是 1.8"
    ((ERRORS++))
fi

# 3. 检查 javax.* imports (应该存在)
echo "3️⃣  检查 javax.* 命名空间..."
JAVAX_SERVLET=$(grep -r "import javax\.servlet" src/main/java/ | wc -l)
JAVAX_PERSISTENCE=$(grep -r "import javax\.persistence" src/main/java/ | wc -l)
JAVAX_VALIDATION=$(grep -r "import javax\.validation" src/main/java/ | wc -l)

if [ $JAVAX_SERVLET -gt 0 ]; then
    echo "   ✅ javax.servlet: $JAVAX_SERVLET 处"
else
    echo "   ❌ 未找到 javax.servlet imports"
    ((ERRORS++))
fi

if [ $JAVAX_PERSISTENCE -gt 0 ]; then
    echo "   ✅ javax.persistence: $JAVAX_PERSISTENCE 处"
else
    echo "   ❌ 未找到 javax.persistence imports"
    ((ERRORS++))
fi

if [ $JAVAX_VALIDATION -gt 0 ]; then
    echo "   ✅ javax.validation: $JAVAX_VALIDATION 处"
else
    echo "   ⚠️  未找到 javax.validation imports"
    ((WARNINGS++))
fi

# 4. 检查 jakarta.* imports (不应该存在)
echo "4️⃣  检查 jakarta.* 命名空间 (不应该存在)..."
JAKARTA_COUNT=$(grep -r "import jakarta" src/ 2>/dev/null | wc -l)
if [ $JAKARTA_COUNT -eq 0 ]; then
    echo "   ✅ 没有 jakarta imports"
else
    echo "   ❌ 发现 $JAKARTA_COUNT 处 jakarta imports (这是 SB3 的)"
    grep -r "import jakarta" src/
    ((ERRORS++))
fi

# 5. 检查 WebSecurityConfigurerAdapter
echo "5️⃣  检查 WebSecurityConfigurerAdapter..."
if grep -q "extends WebSecurityConfigurerAdapter" src/main/java/com/example/demo/config/SecurityConfig.java 2>/dev/null; then
    echo "   ✅ SecurityConfig extends WebSecurityConfigurerAdapter"
else
    echo "   ❌ SecurityConfig 未使用 WebSecurityConfigurerAdapter"
    ((ERRORS++))
fi

# 6. 检查 HandlerInterceptorAdapter
echo "6️⃣  检查 HandlerInterceptorAdapter..."
if grep -q "extends HandlerInterceptorAdapter" src/main/java/com/example/demo/interceptor/TimingInterceptor.java 2>/dev/null; then
    echo "   ✅ TimingInterceptor extends HandlerInterceptorAdapter"
else
    echo "   ❌ TimingInterceptor 未使用 HandlerInterceptorAdapter"
    ((ERRORS++))
fi

# 7. 检查 Security 配置方法 (SB2 模式)
echo "7️⃣  检查 Security 配置方法..."
if grep -q "authorizeRequests()" src/main/java/com/example/demo/config/SecurityConfig.java 2>/dev/null; then
    echo "   ✅ 使用 authorizeRequests() (SB2)"
else
    echo "   ❌ 未使用 authorizeRequests()"
    ((ERRORS++))
fi

if grep -q "antMatchers(" src/main/java/com/example/demo/config/SecurityConfig.java 2>/dev/null; then
    echo "   ✅ 使用 antMatchers() (SB2)"
else
    echo "   ❌ 未使用 antMatchers()"
    ((ERRORS++))
fi

# 8. 检查 Hibernate Dialect
echo "8️⃣  检查 Hibernate Dialect..."
if grep -q "PostgreSQL10Dialect" src/main/resources/application.properties 2>/dev/null; then
    echo "   ✅ 使用 PostgreSQL10Dialect (版本特定)"
else
    echo "   ⚠️  未找到 PostgreSQL10Dialect"
    ((WARNINGS++))
fi

# 9. 检查 SB2 配置属性
echo "9️⃣  检查 Spring Boot 2 配置属性..."
if grep -q "spring\.datasource\.data" src/main/resources/application.properties 2>/dev/null; then
    echo "   ✅ spring.datasource.data (SB2)"
else
    echo "   ⚠️  未找到 spring.datasource.data"
    ((WARNINGS++))
fi

# 10. 检查项目结构
echo "🔟 检查项目结构..."
REQUIRED_DIRS=(
    "src/main/java/com/example/demo/config"
    "src/main/java/com/example/demo/controller"
    "src/main/java/com/example/demo/entity"
    "src/main/java/com/example/demo/repository"
    "src/main/java/com/example/demo/service"
    "src/main/java/com/example/demo/interceptor"
    "src/main/java/com/example/demo/filter"
    "src/test/java/com/example/demo"
)

for dir in "${REQUIRED_DIRS[@]}"; do
    if [ -d "$dir" ]; then
        echo "   ✅ $dir"
    else
        echo "   ❌ 缺少目录: $dir"
        ((ERRORS++))
    fi
done

# 11. 统计文件
echo ""
echo "📊 文件统计:"
JAVA_FILES=$(find src -name "*.java" | wc -l)
TEST_FILES=$(find src/test -name "*.java" | wc -l)
echo "   - Java 文件: $JAVA_FILES"
echo "   - 测试文件: $TEST_FILES"
echo "   - pom.xml: $([ -f pom.xml ] && echo '✅' || echo '❌')"
echo "   - application.properties: $([ -f src/main/resources/application.properties ] && echo '✅' || echo '❌')"
echo "   - data.sql: $([ -f src/main/resources/data.sql ] && echo '✅' || echo '❌')"

# 总结
echo ""
echo "=========================================="
echo "  验证结果"
echo "=========================================="
echo "❌ 错误: $ERRORS"
echo "⚠️  警告: $WARNINGS"
echo ""

if [ $ERRORS -eq 0 ]; then
    echo "✅ 静态验证通过！项目符合 Spring Boot 2 规范。"
    exit 0
else
    echo "❌ 发现 $ERRORS 个错误，请修复后再继续。"
    exit 1
fi
