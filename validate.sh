#!/bin/bash
# Validation script for Spring Boot 2 to 3 migration
# Run this script AFTER migration to verify changes

set -e

echo "============================================"
echo "Spring Boot Migration Validation Script"
echo "============================================"
echo ""

# Color codes
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

pass_count=0
fail_count=0

check_pass() {
    echo -e "${GREEN}[PASS]${NC} $1"
    ((pass_count++))
}

check_fail() {
    echo -e "${RED}[FAIL]${NC} $1"
    ((fail_count++))
}

check_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

echo "=== Pre-Migration Checks (SB2) ==="
echo ""

# Check if this is SB2 (pre-migration)
if grep -q "<version>2.7" pom.xml 2>/dev/null; then
    echo "Detected Spring Boot 2.x project"
    echo ""
    
    echo "--- Checking javax imports (should exist in SB2) ---"
    if grep -rq "import javax.servlet" src/main/java/ 2>/dev/null; then
        check_pass "Found javax.servlet imports"
    else
        check_fail "Missing javax.servlet imports"
    fi
    
    if grep -rq "import javax.persistence" src/main/java/ 2>/dev/null; then
        check_pass "Found javax.persistence imports"
    else
        check_fail "Missing javax.persistence imports"
    fi
    
    if grep -rq "import javax.validation" src/main/java/ 2>/dev/null; then
        check_pass "Found javax.validation imports"
    else
        check_fail "Missing javax.validation imports"
    fi
    
    echo ""
    echo "--- Checking SB2 Security patterns ---"
    if grep -rq "extends WebSecurityConfigurerAdapter" src/main/java/ 2>/dev/null; then
        check_pass "Using WebSecurityConfigurerAdapter (SB2 pattern)"
    else
        check_fail "Missing WebSecurityConfigurerAdapter"
    fi
    
    if grep -rq "antMatchers" src/main/java/ 2>/dev/null; then
        check_pass "Using antMatchers() (SB2 pattern)"
    else
        check_fail "Missing antMatchers()"
    fi
    
    if grep -rq "authorizeRequests()" src/main/java/ 2>/dev/null; then
        check_pass "Using authorizeRequests() (SB2 pattern)"
    else
        check_fail "Missing authorizeRequests()"
    fi
    
    echo ""
    echo "--- Checking SB2 Interceptor pattern ---"
    if grep -rq "extends HandlerInterceptorAdapter" src/main/java/ 2>/dev/null; then
        check_pass "Using HandlerInterceptorAdapter (SB2 pattern)"
    else
        check_fail "Missing HandlerInterceptorAdapter"
    fi
    
    echo ""
    echo "--- Checking Hibernate Dialect ---"
    if grep -q "PostgreSQL10Dialect" src/main/resources/application.properties 2>/dev/null; then
        check_pass "Using version-specific PostgreSQL10Dialect (SB2)"
    else
        check_fail "Missing PostgreSQL10Dialect"
    fi
    
    echo ""
    echo "--- Checking SB2 Properties ---"
    if grep -q "spring.datasource.data=" src/main/resources/application.properties 2>/dev/null; then
        check_pass "Using spring.datasource.data (SB2 property)"
    else
        check_fail "Missing spring.datasource.data property"
    fi
    
    echo ""
    echo "--- Checking NO jakarta imports ---"
    if grep -rq "import jakarta" src/ 2>/dev/null; then
        check_fail "Found jakarta imports in SB2 project!"
    else
        check_pass "No jakarta imports found (correct for SB2)"
    fi
    
else
    echo "=== Post-Migration Checks (SB3) ==="
    echo ""
    
    echo "--- Checking namespace migration ---"
    if grep -rq "import jakarta.servlet" src/main/java/ 2>/dev/null; then
        check_pass "Migrated to jakarta.servlet"
    else
        check_fail "Missing jakarta.servlet imports"
    fi
    
    if grep -rq "import jakarta.persistence" src/main/java/ 2>/dev/null; then
        check_pass "Migrated to jakarta.persistence"
    else
        check_fail "Missing jakarta.persistence imports"
    fi
    
    if grep -rq "import jakarta.validation" src/main/java/ 2>/dev/null; then
        check_pass "Migrated to jakarta.validation"
    else
        check_fail "Missing jakarta.validation imports"
    fi
    
    echo ""
    echo "--- Checking NO javax imports ---"
    if grep -rq "import javax.servlet" src/main/java/ 2>/dev/null; then
        check_fail "Found javax.servlet - should be jakarta"
    else
        check_pass "No javax.servlet found"
    fi
    
    if grep -rq "import javax.persistence" src/main/java/ 2>/dev/null; then
        check_fail "Found javax.persistence - should be jakarta"
    else
        check_pass "No javax.persistence found"
    fi
    
    echo ""
    echo "--- Checking SB3 Security patterns ---"
    if grep -rq "extends WebSecurityConfigurerAdapter" src/main/java/ 2>/dev/null; then
        check_fail "Still using WebSecurityConfigurerAdapter (should use SecurityFilterChain)"
    else
        check_pass "WebSecurityConfigurerAdapter removed"
    fi
    
    if grep -rq "SecurityFilterChain" src/main/java/ 2>/dev/null; then
        check_pass "Using SecurityFilterChain (SB3 pattern)"
    else
        check_warn "SecurityFilterChain not found - may need manual check"
    fi
    
    if grep -rq "requestMatchers" src/main/java/ 2>/dev/null; then
        check_pass "Using requestMatchers() (SB3 pattern)"
    else
        check_fail "Missing requestMatchers() - still using antMatchers?"
    fi
    
    echo ""
    echo "--- Checking Java version ---"
    if grep -q "<java.version>21</java.version>" pom.xml 2>/dev/null; then
        check_pass "Java 21 configured"
    elif grep -q "<java.version>17</java.version>" pom.xml 2>/dev/null; then
        check_pass "Java 17 configured (minimum for SB3)"
    else
        check_fail "Java version not 17 or 21"
    fi
    
    echo ""
    echo "--- Checking Hibernate Dialect ---"
    if grep -q "PostgreSQLDialect" src/main/resources/application.properties 2>/dev/null && \
       ! grep -q "PostgreSQL10Dialect" src/main/resources/application.properties 2>/dev/null; then
        check_pass "Using generic PostgreSQLDialect (SB3)"
    else
        check_warn "Hibernate dialect may need updating"
    fi
fi

echo ""
echo "============================================"
echo "Build and Test"
echo "============================================"

# Run build if mvn is available
if command -v mvn &> /dev/null; then
    echo ""
    echo "Running Maven build..."
    if mvn clean compile -q; then
        check_pass "Maven compile successful"
    else
        check_fail "Maven compile failed"
    fi
    
    echo ""
    echo "Running tests..."
    if mvn test -q; then
        check_pass "All tests passed"
    else
        check_fail "Some tests failed"
    fi
else
    check_warn "Maven not found - skipping build/test"
fi

echo ""
echo "============================================"
echo "Summary"
echo "============================================"
echo -e "Passed: ${GREEN}${pass_count}${NC}"
echo -e "Failed: ${RED}${fail_count}${NC}"
echo ""

if [ $fail_count -eq 0 ]; then
    echo -e "${GREEN}All checks passed!${NC}"
    exit 0
else
    echo -e "${RED}Some checks failed. Please review.${NC}"
    exit 1
fi
