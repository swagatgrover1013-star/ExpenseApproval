@echo off
chcp 65001 >nul
cd /d "%~dp0"
set JDK=C:\Program Files\Java\jdk-21.0.12\bin
set JAR=D:\mysql-connector-j-26.10.0\mysql-connector-j-26.10.0\mysql-connector-j-26.10.0.jar
"%JDK%\javac.exe" -encoding UTF-8 -d bin -cp "%JAR%" src\*.java
if errorlevel 1 (pause & exit /b 1)
"%JDK%\java.exe" -Dstdout.encoding=UTF-8 -cp "bin;%JAR%" Main
pause
