@echo off
REM Build script for Chat Application
REM This script compiles all Java files

echo Building Chat Application...
javac -d bin src\chat\common\*.java src\chat\server\*.java src\chat\client\*.java

if %errorlevel% equ 0 (
    echo Build successful!
) else (
    echo Build failed!
    exit /b 1
)
