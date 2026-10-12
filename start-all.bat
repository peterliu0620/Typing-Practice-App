@echo off
REM ============================================
REM  typing-app 一键启动脚本（Windows）
REM  依次启动：用户 / 内容 / 练习 / 排行 / 网关
REM  首次运行前请先执行：mvn clean package -DskipTests
REM ============================================
chcp 65001 >nul
setlocal enabledelayedexpansion

set BASE=%~dp0
set DATA_DIR=%BASE%data

if not exist "%DATA_DIR%" mkdir "%DATA_DIR%"

echo.
echo ================================
echo   typing-app startup
echo ================================
echo.

set JARS[0]=typing-user-service
set JARS[1]=typing-content-service
set JARS[2]=typing-practice-service
set JARS[3]=typing-rank-service

for %%P in (%JARS[0]%,%JARS[1]%,%JARS[2]%,%JARS[3]%) do (
    set JAR=%BASE%%%P\target\%%P-1.0.0.jar
    if not exist "!JAR!" (
        echo [ERROR] Missing: !JAR!
        echo Please run: mvn clean package -DskipTests
        pause
        exit /b 1
    )
)

echo [1/5] Starting typing-user-service (port 8081) ...
start "typing-user-service" cmd /k java -jar "%BASE%typing-user-service\target\typing-user-service-1.0.0.jar"

timeout /t 3 /nobreak >nul

echo [2/5] Starting typing-content-service (port 8082) ...
start "typing-content-service" cmd /k java -jar "%BASE%typing-content-service\target\typing-content-service-1.0.0.jar"

timeout /t 3 /nobreak >nul

echo [3/5] Starting typing-practice-service (port 8083) ...
start "typing-practice-service" cmd /k java -jar "%BASE%typing-practice-service\target\typing-practice-service-1.0.0.jar"

timeout /t 3 /nobreak >nul

echo [4/5] Starting typing-rank-service (port 8084) ...
start "typing-rank-service" cmd /k java -jar "%BASE%typing-rank-service\target\typing-rank-service-1.0.0.jar"

timeout /t 3 /nobreak >nul

echo [5/5] Starting typing-gateway (port 8080) ...
start "typing-gateway" cmd /k java -jar "%BASE%typing-gateway\target\typing-gateway-1.0.0.jar"

echo.
echo All services launched in separate windows.
echo Open in browser:  http://localhost:8080
echo.
echo Tips:
echo   - H2 console: http://localhost:8081/h2-console (user service)
echo   - Each service window shows its own logs.
echo   - Close the windows or run stop-all.bat to stop.
echo.
pause
