@echo off
setlocal
set "LIB_DIR=lib"
set "BIN_DIR=bin"
set "SRC_DIR=src"
set "TEST_DIR=test"
set "CP=%BIN_DIR%;%LIB_DIR%\junit-platform-console-standalone.jar"

echo Compilando codigo fuente y pruebas del laboratorio...
if not exist %BIN_DIR% mkdir %BIN_DIR%

@REM src/core/interfaces/*.java src/core/models/*.java src/io/*.java src/indexing/*.java src/ranking/*.java src/search/*.java src/App.java

javac -d %BIN_DIR% -cp "%LIB_DIR%\junit-platform-console-standalone.jar" ^
    %SRC_DIR%\core\interfaces\*.java ^
    %SRC_DIR%\core\models\*.java ^
    %SRC_DIR%\io\*.java ^
    %SRC_DIR%\indexing\*.java ^
    %SRC_DIR%\ranking\*.java ^
    %SRC_DIR%\search\*.java ^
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