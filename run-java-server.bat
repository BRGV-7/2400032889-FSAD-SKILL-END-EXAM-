@echo off
cd /d "%~dp0"
for /f "usebackq delims=" %%A in ("classpath.tmp") do set "APP_CLASSPATH=%%A"
java -cp "target\classes;%APP_CLASSPATH%" com.klef.fsad.exam.LocalhostServer > server.out.log 2> server.err.log
