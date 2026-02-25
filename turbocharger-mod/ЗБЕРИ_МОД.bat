@echo off
chcp 65001 >nul
echo ============================================
echo    Turbocharger Mod - Збірка
echo ============================================
echo.

:: Перевірка Java
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ПОМИЛКА] Java не знайдена!
    echo Завантаж Java 17: https://adoptium.net/
    echo.
    pause
    exit /b 1
)
echo [OK] Java знайдена

:: Перевірка Gradle
where gradle >nul 2>&1
if %errorlevel% equ 0 (
    echo [OK] Gradle знайдений, збираємо...
    gradle build
    goto done
)

:: Завантаження Gradle Wrapper JAR якщо відсутній
if not exist "gradle\wrapper\gradle-wrapper.jar" (
    echo [INFO] Завантажую gradle-wrapper.jar...
    powershell -Command "& { [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://github.com/gradle/gradle/raw/v8.4.0/gradle/wrapper/gradle-wrapper.jar' -OutFile 'gradle\wrapper\gradle-wrapper.jar' }"
    if not exist "gradle\wrapper\gradle-wrapper.jar" (
        echo [ПОМИЛКА] Не вдалося завантажити gradle-wrapper.jar
        echo Встанови Gradle вручну: https://gradle.org/releases/
        echo або відкрий проект в IntelliJ IDEA
        pause
        exit /b 1
    )
    echo [OK] gradle-wrapper.jar завантажено
)

echo [INFO] Запускаємо збірку...
call gradlew.bat build

:done
echo.
if exist "build\libs\*.jar" (
    echo ============================================
    echo [УСПІХ] Мод зібрано!
    echo Файл знаходиться в: build\libs\
    echo Скопіюй .jar в папку mods\ Minecraft
    echo ============================================
    explorer build\libs
) else (
    echo [ПОМИЛКА] Збірка не вдалася. Перевір помилки вище.
)
echo.
pause
