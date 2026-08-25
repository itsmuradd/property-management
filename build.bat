@echo off
echo ========================================================
echo   Compiling Property Management System (Java Swing + JDBC)
echo ========================================================

IF NOT EXIST "bin" mkdir bin

"C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.1.3\jbr\bin\javac.exe" -d bin -cp "lib/*;src" src/enums/*.java src/model/*.java src/util/*.java src/database/*.java src/dao/*.java src/gui/*.java src/Main.java

if %ERRORLEVEL% EQU 0 (
    echo [SUCCESS] Compilation finished cleanly. Compiled classes saved in bin/
) else (
    echo [ERROR] Compilation failed. Please check error output above.
)
pause
