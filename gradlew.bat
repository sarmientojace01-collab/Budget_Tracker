@rem Gradle wrapper script for Windows
@if "%DEBUG%" == "" @echo off
@rem Set local scope
setlocal
set APP_HOME=%~dp0
set CLASSPATH=%APP_HOME%gradle\wrapper\gradle-wrapper.jar
if not "%JAVA_HOME%" == "" set JAVACMD=%JAVA_HOME%/bin/java.exe
if "%JAVACMD%" == "" set JAVACMD=java
%JAVACMD% -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*
endlocal
