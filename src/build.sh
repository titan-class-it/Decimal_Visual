#!/bin/bash
echo "Building Decimal Visualizer..."

# Очистка
rm -rf dist bin
mkdir -p bin dist

# Компиляция
javac -d bin src/*.java src/visualizer/*.java src/core/*.java src/button/*.java src/converter/*.java

if [ $? -eq 0 ]; then
    echo "Compilation successful!"
    
    # Создание JAR
    jar cfe dist/DecimalVisual.jar Main -C bin .
    
    # Копирование иконки
    cp icon.png dist/ 2>/dev/null
    
    # Создание запускающего скрипта
    echo '#!/bin/bash' > dist/run.sh
    echo 'java -jar "$(dirname "$0")/DecimalVisual.jar"' >> dist/run.sh
    chmod +x dist/run.sh
    
    # Создание .desktop файла
    echo "[Desktop Entry]" > DecimalVisual.desktop
    echo "Name=Decimal Visualizer" >> DecimalVisual.desktop
    echo "Exec=$(pwd)/dist/run.sh" >> DecimalVisual.desktop
    echo "Icon=$(pwd)/dist/icon.png" >> DecimalVisual.desktop
    echo "Type=Application" >> DecimalVisual.desktop
    echo "Categories=Utility;" >> DecimalVisual.desktop
    
    echo "Build complete!"
    echo "Run: java -jar dist/DecimalVisual.jar"
    echo "Or double-click DecimalVisual.desktop"
else
    echo "Compilation failed!"
fi