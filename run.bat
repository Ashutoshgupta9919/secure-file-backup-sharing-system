@echo off
setlocal

cd /d "%~dp0"

echo Starting Secure File Backup app...
echo.

call "%~dp0stop-app.bat" nopause
echo.

set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot"

if not exist "%JAVA_HOME%\bin\java.exe" (
    for /d %%J in ("C:\Program Files\Eclipse Adoptium\jdk-17*") do set "JAVA_HOME=%%~fJ"
)

if not exist "%JAVA_HOME%\bin\java.exe" (
    echo Java JDK 17 nahi mila.
    echo Pehle JDK 17 install karo, phir dobara run.bat chalao.
    pause
    exit /b 1
)

set "PATH=%JAVA_HOME%\bin;%PATH%"
set "MAVEN_HOME=%CD%\.tools\apache-maven-3.9.9"
set "MAVEN_REPO=%CD%\.m2\repository"

if exist ".env" (
    for /f "usebackq tokens=1,* delims==" %%A in (".env") do (
        if not "%%A"=="" set "%%A=%%B"
    )
)

if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
    echo Maven project ke andar download ho raha hai. Pehli baar thoda time lagega...
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; New-Item -ItemType Directory -Force '.tools' | Out-Null; Invoke-WebRequest -Uri 'https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip' -OutFile '.tools\maven.zip'; Expand-Archive -Force '.tools\maven.zip' '.tools'; Remove-Item '.tools\maven.zip'"

    if errorlevel 1 (
        echo Maven download fail ho gaya. Internet connection check karo.
        pause
        exit /b 1
    )
)

echo.
echo App start ho rahi hai...
echo Browser URL: http://localhost:8080/login.html
echo.

set "APP_JAR=%CD%\target\secure-file-backup-sharing-system-0.0.1-SNAPSHOT.jar"

if not exist "%APP_JAR%" (
    echo Jar file nahi mili, isliye pehle project build kar raha hoon...
    call "%MAVEN_HOME%\bin\mvn.cmd" -Dmaven.repo.local="%MAVEN_REPO%" -DskipTests package

    if errorlevel 1 (
        echo Build fail ho gaya. IntelliJ IDEA se Run Secure Backup App run karo.
        pause
        exit /b 1
    )
)

"%JAVA_HOME%\bin\java.exe" -jar "%APP_JAR%"

pause
