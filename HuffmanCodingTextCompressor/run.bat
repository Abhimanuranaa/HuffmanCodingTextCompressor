@echo off
REM Compile the Java backend and start the server (Windows)
cd /d "%~dp0"
if not exist backend\out mkdir backend\out
dir /s /b backend\src\*.java > sources.txt
javac -encoding UTF-8 -d backend\out @sources.txt
if errorlevel 1 (
  echo Compilation failed. Is the JDK installed?
  del sources.txt
  pause
  exit /b 1
)
del sources.txt
echo Compiled OK. Starting server...
java -cp backend\out Main
pause
