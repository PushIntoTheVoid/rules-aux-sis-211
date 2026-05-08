@echo off
setlocal
set "LIB_DIR=lib"
set "BIN_DIR=bin"
set "SRC_DIR=src"
set "TEST_DIR=tests"
set "CP=%BIN_DIR%;%LIB_DIR%\junit-platform-console-standalone.jar"

echo Compilando codigo fuente y pruebas del laboratorio...
if not exist %BIN_DIR% mkdir %BIN_DIR%

javac -d %BIN_DIR% -cp "%LIB_DIR%\junit-platform-console-standalone.jar" ^
    %SRC_DIR%\core\*.java ^
    %SRC_DIR%\models\*.java ^
    %SRC_DIR%\*.java ^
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
