@echo off
echo ===================================
echo Decimal Visualizer Builder
echo ===================================

:: Очистка
if exist dist rmdir /s /q dist
if exist bin rmdir /s /q bin
mkdir bin
mkdir dist

:: Проверка наличия src
if not exist src (
    echo ERROR: src folder not found!
    pause
    exit /b 1
)

:: Компиляция
echo Compiling...
javac -d bin src\Main.java src\visualizer\*.java src\core\*.java src\button\*.java src\converter\*.java

if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Compilation successful!

:: Создание JAR
echo Creating JAR...
jar cfe dist\DecimalVisual.jar Main -C bin .

echo JAR created: dist\DecimalVisual.jar

:: Копирование иконки
if exist VD_icon_Win.ico (
    copy VD_icon_Win.ico dist\VD_icon_Win.ico
    echo Icon copied
) else (
    echo Warning: VD_icon_Win.ico not found
)

:: Создание запускающего скрипта
(
echo @echo off
echo start javaw -jar "%%~dp0DecimalVisual.jar"
) > dist\run.bat

:: Создание VBS скрипта для ярлыка с иконкой
(
echo Set oWS = WScript.CreateObject^("WScript.Shell"^)
echo sLinkFile = "Decimal Visualizer.lnk"
echo Set oLink = oWS.CreateShortcut^(sLinkFile^)
echo oLink.TargetPath = "javaw.exe"
echo oLink.Arguments = "-jar """ ^& WScript.Arguments(0) ^& "\DecimalVisual.jar"""
echo oLink.WorkingDirectory = WScript.Arguments(0)
echo oLink.Description = "Decimal Visualizer"
echo if WScript.Arguments.Count ^> 1 then
echo    oLink.IconLocation = WScript.Arguments(1)
echo end if
echo oLink.Save
) > dist\create_shortcut.vbs

echo Done! Files in dist folder
echo.
echo To create desktop shortcut:
echo   1. Open dist folder
echo   2. Run: cscript create_shortcut.vbs "%%CD%%" "VD_icon_Win.ico"
echo.
pause