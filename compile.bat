@echo off
echo ========================================
echo Compiling Parking Lot Management System
echo ========================================

REM Create output directory
if not exist class_files mkdir class_files

REM Phase 1: Compile pattern (no dependencies)
echo.
echo Compiling pattern classes...
javac -d class_files -encoding UTF-8 java_files\main\java\com\parking\pattern\*.java
if %errorlevel% neq 0 goto error

REM Phase 2: Compile model (depends on pattern)
echo Compiling model classes...
javac -d class_files -encoding UTF-8 -cp class_files java_files\main\java\com\parking\model\*.java
if %errorlevel% neq 0 goto error

REM Phase 3: Compile service (depends on model)
echo Compiling service classes...
javac -d class_files -encoding UTF-8 -cp class_files java_files\main\java\com\parking\service\*.java
if %errorlevel% neq 0 goto error

REM Phase 4: Compile database (depends on model/service)
echo Compiling database classes...
javac -d class_files -encoding UTF-8 -cp class_files java_files\main\java\com\parking\database\*.java
if %errorlevel% neq 0 goto error

REM Phase 5: Compile ui (depends on everything)
echo Compiling ui classes...
javac -d class_files -encoding UTF-8 -cp class_files java_files\main\java\com\parking\ui\*.java
if %errorlevel% neq 0 goto error

echo.
echo ========================================
echo Compilation successful!
echo ========================================
echo.
echo To run the application, execute: run.bat
echo.
goto end

:error
echo.
echo ========================================
echo Compilation failed! Please check errors above.
echo ========================================

:end
pause
