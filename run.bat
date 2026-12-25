@echo off
echo ========================================
echo Running Parking Lot Management System
echo ========================================
echo.

if not exist class_files (
    echo Output directory not found!
    echo Please compile first using compile.bat
    pause
    exit
)

java -cp class_files com.parking.ui.MainWindow

pause
