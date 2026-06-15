@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF)
@REM Maven Wrapper startup batch script
@REM ----------------------------------------------------------------------------
@IF "%__MVNW_ARG0_NAME__%"=="" (SET "MVN_CMD=%MAVEN_WRAPPER_DIR%\mvn") ELSE (SET "MVN_CMD=%__MVNW_ARG0_NAME__%.cmd")

@SET MAVEN_WRAPPER_DIR=%~dp0.mvn\wrapper
@SET DOWNLOAD_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.6/apache-maven-3.9.6-bin.zip

@IF EXIST "%MAVEN_WRAPPER_DIR%\maven-wrapper.jar" GOTO runWrapperJar

:downloadMaven
@echo Downloading Maven wrapper...
@powershell -Command "Invoke-WebRequest -Uri '%DOWNLOAD_URL%' -OutFile '%MAVEN_WRAPPER_DIR%\apache-maven-3.9.6-bin.zip' -UseBasicParsing"
@powershell -Command "Expand-Archive -Path '%MAVEN_WRAPPER_DIR%\apache-maven-3.9.6-bin.zip' -DestinationPath '%MAVEN_WRAPPER_DIR%'"
@SET "MVN_CMD=%MAVEN_WRAPPER_DIR%\apache-maven-3.9.6\bin\mvn.cmd"
@GOTO :runMaven

:runWrapperJar
@java -jar "%MAVEN_WRAPPER_DIR%\maven-wrapper.jar" %*
@GOTO :end

:runMaven
@CALL "%MVN_CMD%" %*

:end
