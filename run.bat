@echo off
chcp 65001 >nul
echo ==========================================================
echo   Compiling VaraKoto (ভাড়াকত) - Pure Java Web Application
echo ==========================================================

if not exist "target\classes" mkdir "target\classes"

dir /s /b src\main\java\*.java > target\sources.txt
javac -encoding UTF-8 -d target\classes @target\sources.txt

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Compilation failed! Please ensure JDK 21+ is installed.
    pause
    exit /b %ERRORLEVEL%
)

xcopy /E /I /Y "src\main\resources\*" "target\classes\" >nul

echo [OK] Compilation successful! Starting server at http://localhost:8080 ...
java "-Dfile.encoding=UTF-8" -cp target\classes bd.vara.Main
