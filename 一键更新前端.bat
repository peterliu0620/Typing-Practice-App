@echo off
REM ==================================================================
REM  打字练习 - 一键更新前端
REM  构建 Vue 前端 -> 复制到网关静态目录 -> 重打包网关
REM  用途：修改了 typing-web 里的页面/样式后，双击本脚本让改动生效
REM ==================================================================
chcp 936 >nul

set "BASE=%~dp0"
cd /d "%BASE%"

echo.
echo ==========================================================
echo   打字练习  -  一键更新前端
echo ==========================================================
echo.

if not exist "%BASE%typing-web\node_modules" goto no_modules
where npx >nul 2>&1
if errorlevel 1 goto no_node
where mvn >nul 2>&1
if errorlevel 1 goto no_mvn

REM 打包前必须确保网关已停止，否则 jar 被占用无法覆盖
netstat -ano | findstr ":8080 " | findstr "LISTENING" >nul 2>&1
if not errorlevel 1 goto need_stop

echo [1/3] 构建前端 ...
pushd "%BASE%typing-web"
call npx vite build
popd
if not exist "%BASE%typing-web\dist\index.html" goto build_fail
echo       构建完成

echo [2/3] 复制到网关静态目录 ...
if exist "%BASE%typing-gateway\src\main\resources\static" rd /s /q "%BASE%typing-gateway\src\main\resources\static"
mkdir "%BASE%typing-gateway\src\main\resources\static"
xcopy /e /i /y /q "%BASE%typing-web\dist\*" "%BASE%typing-gateway\src\main\resources\static\" >nul
echo       复制完成

echo [3/3] 重新打包网关 ...
pushd "%BASE%typing-gateway"
call mvn clean package -DskipTests -q
popd
if not exist "%BASE%typing-gateway\target\typing-gateway-1.0.0.jar" goto build_fail
echo       打包完成

echo.
echo ==========================================================
echo   前端已更新！现在双击「一键启动.bat」即可看到新界面
echo ==========================================================
echo.
pause
exit /b 0

:need_stop
echo [提示] 检测到 8080 端口正在运行（网关还没停）。
echo        重新打包会覆盖 jar，必须先停止服务。
echo.
echo        请先双击「一键停止.bat」，然后重新运行本脚本。
echo.
pause
exit /b 1

:no_modules
echo [错误] 未找到 typing-web\node_modules
echo        请先在 typing-web 目录执行：npm install
echo.
pause
exit /b 1

:no_node
echo [错误] 未找到 Node.js / npx，请先安装 Node.js 并加入 PATH
echo.
pause
exit /b 1

:no_mvn
echo [错误] 未找到 Maven，请先安装 Maven 并加入 PATH
echo.
pause
exit /b 1

:build_fail
echo.
echo [错误] 构建或打包失败，请查看上方日志
echo.
pause
exit /b 1
