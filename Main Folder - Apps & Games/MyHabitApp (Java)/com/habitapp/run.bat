@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac --module-path "C:\Users\rames\Downloads\javafx sdk\openjfx-27.0.1.1_windows-x64_bin-sdk\javafx-sdk-27.0.1.1\lib" --add-modules javafx.controls,javafx.fxml com/habitapp/Calendar.java -d out
java --module-path "C:\Users\rames\Downloads\javafx sdk\openjfx-27.0.1.1_windows-x64_bin-sdk\javafx-sdk-27.0.1.1\lib" --add-modules javafx.controls,javafx.fxml -cp out com.habitapp.Calendar
pause