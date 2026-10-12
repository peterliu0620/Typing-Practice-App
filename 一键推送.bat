@echo off
REM ==================================================================
REM  打字练习 - 一键推送到 GitHub
REM  先检查远程仓库是否存在；存在则直接 push，不存在则引导新建
REM ==================================================================
setlocal
chcp 936 >nul
cd /d "%~dp0"

set "REPO=peterliu0620/Typing-Practice-App"
set "URL=https://github.com/%REPO%"

echo.
echo ==========================================================
echo   打字练习  -  一键推送到 GitHub
echo   仓库：%REPO%
echo ==========================================================
echo.

echo [检查] 正在检查远程仓库是否存在 ...
set "CODE="
for /f %%c in ('curl -s -L --ssl-no-revoke -o NUL -w "%%{http_code}" %URL%') do set "CODE=%%c"

if not "%CODE%"=="200" (
    echo.
    echo [提示] 远程仓库还不存在或无法访问（HTTP %CODE%）。
    echo.
    echo        请先创建空仓库，再重新双击本文件：
    echo          1. 稍等浏览器会自动打开新建页面
    echo          2. Repository name 填： Typing-Practice-App
    echo          3. 选 Public
    echo          4. 不要勾选 README / .gitignore / license 任何一项
    echo          5. 点 Create repository，然后回来重新双击本文件
    echo.
    start "" "https://github.com/new?name=Typing-Practice-App&visibility=public"
    pause
    exit /b 1
)

echo [检查] 仓库存在，开始推送 ...
echo.
git push -u origin main
set "RC=%errorlevel%"
echo.
if not "%RC%"=="0" (
    echo [失败] 推送未成功（退出码 %RC%）。常见原因：
    echo   - 需要登录：在弹出的窗口用 peterliu0620 登录 GitHub
    echo   - 认证失效：可先执行  git config --global --unset credential.helper
    echo.
    pause
    exit /b 1
)
echo [成功] 已推送完成！
echo        访问： %URL%
echo.
pause
exit /b 0
