@echo off
echo ========================================================
echo        Starting Online Banking System Console App        
echo ========================================================
if not exist "target\classes\com\bank\Main.class" (
    echo Compiling source files first...
    call compile.bat
)

java -cp "lib\*;target\classes" com.bank.Main
pause
