@echo off
chcp 65001 > nul
title URL Shortener

echo ========================================
echo        URL Shortener Service
echo ========================================
echo.

cd /d "%~dp0"

echo Checking Java...
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java not found! Please install Java 11+
    pause
    exit /b 1
)

echo Compiling project...
if exist target\classes rmdir /s /q target\classes
mkdir target\classes

echo Step 1/6: Compiling models...
javac -d target\classes -cp "." src\main\java\com\urlshortener\model\*.java
if errorlevel 1 goto error

echo Step 2/6: Compiling repositories...
javac -d target\classes -cp "target\classes" src\main\java\com\urlshortener\repository\*.java
if errorlevel 1 goto error

echo Step 3/6: Compiling utilities...
javac -d target\classes -cp "target\classes" src\main\java\com\urlshortener\util\*.java
if errorlevel 1 goto error

echo Step 4/6: Compiling exceptions...
javac -d target\classes -cp "target\classes" src\main\java\com\urlshortener\exception\*.java
if errorlevel 1 goto error

echo Step 5/6: Compiling services...
javac -d target\classes -cp "target\classes" src\main\java\com\urlshortener\service\*.java
if errorlevel 1 goto error

echo Step 6/6: Compiling main class...
javac -d target\classes -cp "target\classes" src\main\java\com\urlshortener\*.java
if errorlevel 1 goto error

echo Copying configuration...
if exist config.properties copy config.properties target\classes\ >nul
if exist src\main\resources\config.properties copy src\main\resources\config.properties target\classes\ >nul

echo.
echo ========================================
echo        STARTING APPLICATION
echo ========================================
echo.

java -cp "target\classes" com.urlshortener.Main

pause
exit /b 0

:error
echo.
echo ========================================
echo        COMPILATION FAILED!
echo ========================================
echo.
pause
exit /b 1
