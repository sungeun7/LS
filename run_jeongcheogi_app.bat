@echo off
setlocal

cd /d "%~dp0"

set "JAVAC_CMD=javac"
set "JAVA_CMD=java"

where "%JAVAC_CMD%" >nul 2>nul
if errorlevel 1 (
  if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\javac.exe" set "JAVAC_CMD=%JAVA_HOME%\bin\javac.exe"
    if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
  )
)

where "%JAVAC_CMD%" >nul 2>nul
if errorlevel 1 if not exist "%JAVA_HOME%\bin\javac.exe" (
  echo [ERROR] JDK not found.
  echo.
  echo Try one of these:
  echo 1^) Install JDK 17+ and check "Add to PATH"
  echo 2^) Set JAVA_HOME to your JDK folder
  echo    Example: C:\Program Files\Java\jdk-17
  echo.
  pause
  exit /b 1
)

rem Keep java runtime aligned with selected javac.
for %%I in ("%JAVAC_CMD%") do set "JDK_BIN=%%~dpI"
if exist "%JDK_BIN%java.exe" set "JAVA_CMD=%JDK_BIN%java.exe"

echo Building QuestionBank.java and JeongcheogiStudyApp.java...
"%JAVAC_CMD%" -encoding UTF-8 QuestionBank.java JeongcheogiStudyApp.java
if errorlevel 1 (
  echo [ERROR] Build failed.
  pause
  exit /b 1
)

echo Running app...
"%JAVA_CMD%" -cp "." JeongcheogiStudyApp
if errorlevel 1 (
  echo [ERROR] App exited with an error.
  pause
  exit /b 1
)
exit /b 0
