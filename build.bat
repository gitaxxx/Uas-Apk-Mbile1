@echo off
echo Building Reservasi_Kelas Application...
gradlew clean shadowJar
if %ERRORLEVEL% equ 0 (
    echo Build successful!
    echo JAR file created at: build\libs\Reservasi_Kelas-1.0.0.jar
    echo.
    echo To run the application:
    echo java -jar build\libs\Reservasi_Kelas-1.0.0.jar
) else (
    echo Build failed!
    pause
)