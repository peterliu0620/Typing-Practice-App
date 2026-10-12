@echo off
REM ==================================================================
REM  打字练习 - 一键停止
REM  按端口 8080-8084 定位监听进程并结束（不依赖已被移除的 wmic）
REM ==================================================================
chcp 936 >nul

echo.
echo ==========================================================
echo   打字练习  -  一键停止
echo ==========================================================
echo.

for %%P in (8080 8081 8082 8083 8084) do call :kill_port %%P

echo.
echo    完成。
echo.
"%SystemRoot%\System32\ping.exe" -n 4 127.0.0.1 >nul 2>&1
exit /b 0

REM ==================== 子过程 ====================
:kill_port
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":%~1 " ^| findstr "LISTENING"') do (
    echo    结束端口 %~1 上的进程 PID %%a
    taskkill /F /PID %%a >nul 2>&1
)
goto :eof
