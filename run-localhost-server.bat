@echo off
cd /d "%~dp0"
"C:\Users\bharg\OneDrive\Desktop\FSAD\apache-maven-3.9.9\bin\mvn.cmd" -q -Dmaven.repo.local=C:\Users\bharg\OneDrive\Desktop\fsad\.m2\repository org.apache.maven.plugins:maven-dependency-plugin:3.6.1:build-classpath -Dmdep.outputFile=classpath.tmp > server.out.log 2> server.err.log
for /f "usebackq delims=" %%A in ("classpath.tmp") do set "APP_CLASSPATH=%%A"
java -cp "target\classes;%APP_CLASSPATH%" com.klef.fsad.exam.LocalhostServer >> server.out.log 2>> server.err.log
