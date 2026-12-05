@echo off
setlocal
cd /d "%~dp0"
if not exist build\test mkdir build\test
javac --release 17 -encoding UTF-8 -d build\test src\main\java\br\com\buscacep\*.java src\test\java\br\com\buscacep\TesteViaCep.java
if errorlevel 1 exit /b 1
java -cp build\test br.com.buscacep.TesteViaCep %*
