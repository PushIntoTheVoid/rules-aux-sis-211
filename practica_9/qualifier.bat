@echo off
setlocal
set "LIB_DIR=lib"
set "BIN_DIR=bin"
set "SRC_DIR=src"
set "TEST_DIR=test"
set "CP=%BIN_DIR%;%LIB_DIR%\junit-platform-console-standalone.jar"

echo Compilando codigo fuente y pruebas del laboratorio...
if not exist %BIN_DIR% mkdir %BIN_DIR%

javac -d %BIN_DIR% -cp "%LIB_DIR%\junit-platform-console-standalone.jar" ^
    %SRC_DIR%\ui\*.java ^
    %SRC_DIR%\Window.java ^
    %SRC_DIR%\App.java ^
    %TEST_DIR%\*.java

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Error de compilacion.
    pause
    exit /b %ERRORLEVEL%
)

echo.
echo Ejecutando sistema de calificacion automatica...
java -cp "%CP%" Grader
echo.
pause