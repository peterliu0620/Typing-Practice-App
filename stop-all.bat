@echo off
REM 停止所有 typing-app 服务进程
echo Stopping typing-app services...

REM 结束 java 进程中命令行包含 typing- 的 jar
wmic process where "name='java.exe' and commandline like '%typing-%'" call terminate >nul 2>&1

echo Done. All typing-app services stopped.
pause
