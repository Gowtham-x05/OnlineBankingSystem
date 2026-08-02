@echo off
rem Maven Wrapper launcher script
set "MAVEN_EXE=C:\Users\Gowtham\.m2\wrapper\dists\apache-maven-3.9.16-bin\5grr65jo27hi51sujmtcldfovl\apache-maven-3.9.16\bin\mvn.cmd"
if exist "%MAVEN_EXE%" (
    "%MAVEN_EXE%" %*
) else (
    echo [WARN] Maven binary not found at %MAVEN_EXE%.
    echo Running standalone compile script instead...
    call compile.bat
)
