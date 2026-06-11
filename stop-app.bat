@echo off
setlocal
echo Stopping app on port 8080...

powershell -NoProfile -ExecutionPolicy Bypass -Command "$appPids = netstat -ano | Select-String ':8080.*LISTENING' | ForEach-Object { ($_ -split '\s+')[-1] } | Sort-Object -Unique; foreach ($appPid in $appPids) { if ($appPid -and $appPid -ne '0') { Stop-Process -Id $appPid -Force -ErrorAction SilentlyContinue } }"

if errorlevel 1 (
    echo Port stop karne me issue aaya. Agar app chal rahi hai to IDE ka red stop button dabao.
)

echo Done.

if /i "%~1"=="nopause" exit /b 0
pause
