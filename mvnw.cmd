@REM ----------------------------------------------------------------------------
@REM Maven Wrapper startup script, Windows batch script
@REM ----------------------------------------------------------------------------
@echo off
setlocal

set "MVNW_VERBOSE=false"
if not "%MVNW_VERBOSE%"=="" set "MVNW_VERBOSE=%MVNW_VERBOSE%"

set "BASEDIR=%~dp0"
if "%BASEDIR:~-1%"=="\" set "BASEDIR=%BASEDIR:~0,-1%"

set "WRAPPER_JAR=%BASEDIR%\.mvn\wrapper\maven-wrapper.jar"
set "WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain"

if not exist "%WRAPPER_JAR%" (
  echo Maven Wrapper jar not found at "%WRAPPER_JAR%".
  echo Please ensure .mvn\wrapper\maven-wrapper.jar exists.
  exit /b 1
)

set "JAVA_EXE=java"
if not "%JAVA_HOME%"=="" (
  set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
)

"%JAVA_EXE%" %MAVEN_OPTS% -classpath "%WRAPPER_JAR%" "-Dmaven.multiModuleProjectDirectory=%BASEDIR%" %WRAPPER_LAUNCHER% %*
exit /b %ERRORLEVEL%

