@echo off
REM ==================================================================
REM  打字练习 - 一键启动
REM  检查环境 -> 缺 jar 自动构建 -> 启动 5 个微服务 -> 等就绪 -> 开浏览器
REM  停止请双击【一键停止.bat】
REM ==================================================================
chcp 936 >nul

set "BASE=%~dp0"
cd /d "%BASE%"

echo.
echo ==========================================================
echo   打字练习  -  一键启动
echo ==========================================================
echo.

where java >nul 2>&1
if errorlevel 1 goto no_java

if not exist "%BASE%typing-user-service\target\typing-user-service-1.0.0.jar" goto need_build
if not exist "%BASE%typing-content-service\target\typing-content-service-1.0.0.jar" goto need_build
if not exist "%BASE%typing-practice-service\target\typing-practice-service-1.0.0.jar" goto need_build
if not exist "%BASE%typing-rank-service\target\typing-rank-service-1.0.0.jar" goto need_build
if not exist "%BASE%typing-gateway\target\typing-gateway-1.0.0.jar" goto need_build
echo [构建] jar 已存在，跳过构建。
goto jars_ok

:need_build
echo [构建] 检测到 jar 缺失，开始构建（首次约 1-3 分钟，请耐心等待）...
where mvn >nul 2>&1
if errorlevel 1 goto no_mvn
call mvn clean package -DskipTests
if errorlevel 1 goto build_fail

:jars_ok
if not exist "%BASE%data" mkdir "%BASE%data"

echo.
echo [启动] 依次启动微服务 ...
call :start_svc typing-user-service     8081
call :start_svc typing-content-service  8082
call :start_svc typing-practice-service 8083
call :start_svc typing-rank-service     8084
call :start_svc typing-gateway          8080

echo.
echo [等待] 等待网关就绪 ...
call :wait_port 8080

echo.
echo ==========================================================
echo   正在打开浏览器： http://localhost:8080
echo   停止服务：双击【一键停止.bat】
echo   查看日志：任务栏中已最小化的各服务窗口
echo ==========================================================
start "" "http://localhost:8080"
call :sleep 4
exit /b 0

REM ==================== 子过程 ====================
:start_svc
set "SVC=%~1"
set "PORT=%~2"
netstat -ano | findstr ":%PORT% " | findstr "LISTENING" >nul 2>&1
if not errorlevel 1 (
    echo    - %SVC% 已在端口 %PORT% 运行，跳过
    goto :eof
)
echo    - 启动 %SVC%  [端口 %PORT%]
start "%SVC%" /min cmd /k java -jar "%BASE%%SVC%\target\%SVC%-1.0.0.jar" --server.port=%PORT%
call :sleep 2
goto :eof

:wait_port
set "P=%~1"
set "N=0"
:wait_loop
call :sleep 1
netstat -ano | findstr ":%P% " | findstr "LISTENING" >nul 2>&1
if not errorlevel 1 goto ready
set /a N+=1
if %N% lss 60 goto wait_loop
echo [警告] 等待超时（60 秒）。服务可能仍在启动，请稍后手动刷新浏览器。
goto :eof
:ready
echo [就绪] 全部服务已启动。
goto :eof

REM 延时 N 秒（用 ping 实现，不受 stdin 重定向影响）
:sleep
set "S=%~1"
set /a S+=1
"%SystemRoot%\System32\ping.exe" -n %S% 127.0.0.1 >nul 2>&1
goto :eof

:no_java
echo [错误] 未找到 Java，请先安装 JDK 17 并加入 PATH。
echo.
pause
exit /b 1

:no_mvn
echo [错误] 未找到 Maven，请安装 Maven 并加入 PATH 后重试。
echo.
pause
exit /b 1

:build_fail
echo.
echo [错误] 构建失败，请查看上方日志。
echo.
pause
exit /b 1
