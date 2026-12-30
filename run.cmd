@echo off
rem JDK 21 이상을 찾아 개발 서버를 켭니다. PC의 기본 JAVA_HOME은 바꾸지 않습니다.
rem 예: run.cmd        서버 켜기
rem     run.cmd test   테스트 실행
setlocal enabledelayedexpansion
chcp 65001 >nul
cd /d "%~dp0"

set "JDK="
for /d %%d in ("%ProgramFiles%\Java\jdk-*" "%ProgramFiles%\Eclipse Adoptium\jdk-*") do (
    for /f "tokens=2 delims=-." %%v in ("%%~nxd") do if %%v GEQ 21 set "JDK=%%d"
)
if defined JDK set "JAVA_HOME=!JDK!"

if "%~1"=="" (
    call "%~dp0mvnw.cmd" -q test-compile exec:java
) else (
    call "%~dp0mvnw.cmd" %*
)
