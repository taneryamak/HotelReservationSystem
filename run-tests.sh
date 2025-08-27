#!/bin/bash

echo "Running Hotel Reservation System Tests..."

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to run tests for a module
run_module_tests() {
    local module=$1
    echo -e "${YELLOW}Running tests for $module...${NC}"
    
    cd $module
    if mvn test; then
        echo -e "${GREEN}✓ $module tests passed${NC}"
        cd ..
        return 0
    else
        echo -e "${RED}✗ $module tests failed${NC}"
        cd ..
        return 1
    fi
}

# Function to run integration tests for a module
run_module_integration_tests() {
    local module=$1
    echo -e "${YELLOW}Running integration tests for $module...${NC}"
    
    cd $module
    if mvn verify -DskipUnitTests; then
        echo -e "${GREEN}✓ $module integration tests passed${NC}"
        cd ..
        return 0
    else
        echo -e "${RED}✗ $module integration tests failed${NC}"
        cd ..
        return 1
    fi
}

# Initialize counters
total_modules=0
passed_modules=0
failed_modules=0

# List of modules to test
modules=("common" "auth-service" "hotel-service" "reservation-service" "notification-service")

echo -e "${YELLOW}=== Running Unit Tests ===${NC}"

# Run unit tests for each module
for module in "${modules[@]}"; do
    if [ -d "$module" ]; then
        total_modules=$((total_modules + 1))
        if run_module_tests $module; then
            passed_modules=$((passed_modules + 1))
        else
            failed_modules=$((failed_modules + 1))
        fi
    else
        echo -e "${YELLOW}Warning: Module $module not found, skipping...${NC}"
    fi
done

echo -e "\n${YELLOW}=== Running Integration Tests ===${NC}"

# Run integration tests for services that have them
integration_modules=("auth-service" "hotel-service" "reservation-service")

for module in "${integration_modules[@]}"; do
    if [ -d "$module" ]; then
        echo -e "${YELLOW}Running integration tests for $module...${NC}"
        run_module_integration_tests $module
    fi
done

# Print summary
echo -e "\n${YELLOW}=== Test Summary ===${NC}"
echo -e "Total modules tested: $total_modules"
echo -e "${GREEN}Passed: $passed_modules${NC}"
echo -e "${RED}Failed: $failed_modules${NC}"

if [ $failed_modules -eq 0 ]; then
    echo -e "\n${GREEN}🎉 All tests passed successfully!${NC}"
    exit 0
else
    echo -e "\n${RED}❌ Some tests failed. Please check the output above.${NC}"
    exit 1
fi
