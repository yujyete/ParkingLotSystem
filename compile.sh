#!/bin/bash
echo "========================================"
echo "Compiling Parking Lot Management System"
echo "========================================"

# Create output directory
mkdir -p class_files

# Phase 1: Compile pattern (no dependencies)
echo ""
echo "Compiling pattern classes..."
javac -d class_files -encoding UTF-8 java_files/main/java/com/parking/pattern/*.java
if [ $? -ne 0 ]; then
    echo ""
    echo "========================================"
    echo "Compilation failed! Please check errors above."
    echo "========================================"
    exit 1
fi

# Phase 2: Compile model (depends on pattern)
echo "Compiling model classes..."
javac -d class_files -encoding UTF-8 -cp class_files java_files/main/java/com/parking/model/*.java
if [ $? -ne 0 ]; then
    echo ""
    echo "========================================"
    echo "Compilation failed! Please check errors above."
    echo "========================================"
    exit 1
fi

# Phase 3: Compile service (depends on model)
echo "Compiling service classes..."
javac -d class_files -encoding UTF-8 -cp class_files java_files/main/java/com/parking/service/*.java
if [ $? -ne 0 ]; then
    echo ""
    echo "========================================"
    echo "Compilation failed! Please check errors above."
    echo "========================================"
    exit 1
fi

# Phase 4: Compile database (depends on model/service)
echo "Compiling database classes..."
javac -d class_files -encoding UTF-8 -cp class_files java_files/main/java/com/parking/database/*.java
if [ $? -ne 0 ]; then
    echo ""
    echo "========================================"
    echo "Compilation failed! Please check errors above."
    echo "========================================"
    exit 1
fi

# Phase 5: Compile ui (depends on everything)
echo "Compiling ui classes..."
javac -d class_files -encoding UTF-8 -cp class_files java_files/main/java/com/parking/ui/*.java
if [ $? -ne 0 ]; then
    echo ""
    echo "========================================"
    echo "Compilation failed! Please check errors above."
    echo "========================================"
    exit 1
fi

echo ""
echo "========================================"
echo "Compilation successful!"
echo "========================================"
echo ""
echo "To run the application, execute: ./run.sh"
echo ""
