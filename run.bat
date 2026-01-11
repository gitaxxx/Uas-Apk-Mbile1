@echo off
echo Membersihkan build lama...
if exist build rd /s /q build

echo Mengompilasi Kotlin...
kotlinc -cp ".;lib/*" -include-runtime -d Reservasi_Kelas.jar src\main\kotlin\ReservasiApp.kt

echo Selesai! Jalankan dengan:
echo java -jar Reservasi_Kelas.jar
pause