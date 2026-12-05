@echo off
cd /d "%~dp0"
java -jar dist\BuscaCEP.jar
if errorlevel 1 pause
