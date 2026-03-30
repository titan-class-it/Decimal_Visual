@echo off
echo ===================================
echo Installing Decimal Visualizer
echo ===================================

:: Проверка наличия собранного JAR
if not exist dist\DecimalVisual.jar (
    echo Please run build.bat first!
    pause
    exit /b 1
)

:: Копирование в Program Files (требует прав администратора)
echo Copying files...
if not exist "%ProgramFiles%\DecimalVisual" mkdir "%ProgramFiles%\DecimalVisual"
xcopy /E /Y dist "%ProgramFiles%\DecimalVisual"

:: Создание ярлыка на рабочем столе
echo Creating desktop shortcut...
if exist "%ProgramFiles%\DecimalVisual\icon.ico (
    cscript "%ProgramFiles%\DecimalVisual\create_shortcut.vbs" "%ProgramFiles%\DecimalVisual" "%ProgramFiles%\DecimalVisual\icon.ico"
) else (
    cscript "%ProgramFiles%\DecimalVisual\create_shortcut.vbs" "%ProgramFiles%\DecimalVisual"
)

:: Создание ярлыка в меню Пуск
echo Creating start menu shortcut...
if not exist "%AppData%\Microsoft\Windows\Start Menu\Programs\DecimalVisual" mkdir "%AppData%\Microsoft\Windows\Start Menu\Programs\DecimalVisual"
copy "%USERPROFILE%\Desktop\Decimal Visualizer.lnk" "%AppData%\Microsoft\Windows\Start Menu\Programs\DecimalVisual\"

echo ===================================
echo Installation complete!
echo Desktop shortcut created!
echo Start menu shortcut created!
echo ===================================
pause