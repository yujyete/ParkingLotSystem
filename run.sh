#!/bin/bash
echo "========================================"
echo "Running Parking Lot Management System"
echo "========================================"
echo ""

if [ ! -d "class_files" ]; then
    echo "Output directory not found!"
    echo "Please compile first using ./compile.sh"
    exit 1
fi

java -cp class_files com.parking.ui.MainWindow
