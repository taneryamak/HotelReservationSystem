@echo off
setlocal enabledelayedexpansion

echo Running Hotel Reservation System Tests...

set total_modules=0
set passed_modules=0
set failed_modules=0

echo === Running Unit Tests ===

REM Test common module
if exist "common" (
    echo Running tests for common...
    cd common
    mvn test
    if !errorlevel! equ 0 (
        echo [32m✓ common tests passed[0m
        set /a passed_modules+=1
    ) else (
        echo [31m✗ common tests failed[0m
        set /a failed_modules+=1
    )
    cd ..
    set /a total_modules+=1
)

REM Test auth-service
if exist "auth-service" (
    echo Running tests for auth-service...
    cd auth-service
    mvn test
    if !errorlevel! equ 0 (
        echo [32m✓ auth-service tests passed[0m
        set /a passed_modules+=1
    ) else (
        echo [31m✗ auth-service tests failed[0m
        set /a failed_modules+=1
    )
    cd ..
    set /a total_modules+=1
)

REM Test hotel-service
if exist "hotel-service" (
    echo Running tests for hotel-service...
    cd hotel-service
    mvn test
    if !errorlevel! equ 0 (
        echo [32m✓ hotel-service tests passed[0m
        set /a passed_modules+=1
    ) else (
        echo [31m✗ hotel-service tests failed[0m
        set /a failed_modules+=1
    )
    cd ..
    set /a total_modules+=1
)

REM Test reservation-service
if exist "reservation-service" (
    echo Running tests for reservation-service...
    cd reservation-service
    mvn test
    if !errorlevel! equ 0 (
        echo [32m✓ reservation-service tests passed[0m
        set /a passed_modules+=1
    ) else (
        echo [31m✗ reservation-service tests failed[0m
        set /a failed_modules+=1
    )
    cd ..
    set /a total_modules+=1
)

REM Test notification-service
if exist "notification-service" (
    echo Running tests for notification-service...
    cd notification-service
    mvn test
    if !errorlevel! equ 0 (
        echo [32m✓ notification-service tests passed[0m
        set /a passed_modules+=1
    ) else (
        echo [31m✗ notification-service tests failed[0m
        set /a failed_modules+=1
    )
    cd ..
    set /a total_modules+=1
)

echo.
echo === Running Integration Tests ===

REM Integration tests for auth-service
if exist "auth-service" (
    echo Running integration tests for auth-service...
    cd auth-service
    mvn verify -DskipUnitTests
    cd ..
)

REM Integration tests for hotel-service
if exist "hotel-service" (
    echo Running integration tests for hotel-service...
    cd hotel-service
    mvn verify -DskipUnitTests
    cd ..
)

REM Integration tests for reservation-service
if exist "reservation-service" (
    echo Running integration tests for reservation-service...
    cd reservation-service
    mvn verify -DskipUnitTests
    cd ..
)

echo.
echo === Test Summary ===
echo Total modules tested: !total_modules!
echo Passed: !passed_modules!
echo Failed: !failed_modules!

if !failed_modules! equ 0 (
    echo.
    echo [32m🎉 All tests passed successfully![0m
    exit /b 0
) else (
    echo.
    echo [31m❌ Some tests failed. Please check the output above.[0m
    exit /b 1
)

pause
