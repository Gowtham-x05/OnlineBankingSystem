@echo off
echo ========================================================
echo       Compiling Online Banking System Project...
echo ========================================================
if not exist "target\classes" mkdir "target\classes"

javac -encoding UTF-8 -cp "lib\*" -d "target\classes" src\main\java\com\bank\*.java src\main\java\com\bank\database\*.java src\main\java\com\bank\model\*.java src\main\java\com\bank\dao\*.java src\main\java\com\bank\service\*.java src\main\java\com\bank\util\*.java src\main\java\com\bank\menu\*.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ✅ Compilation SUCCESSFUL! Output written to target\classes\
) else (
    echo.
    echo ❌ Compilation FAILED!
)
pause
