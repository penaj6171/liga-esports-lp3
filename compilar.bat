@echo off
rem Compila el proyecto en la carpeta out (necesita JDK 17 o superior)
if exist out rmdir /s /q out
mkdir out
dir /s /b src\main\java\*.java > fuentes.txt
javac --release 17 -encoding UTF-8 -cp lib\sqlite-jdbc.jar -d out @fuentes.txt
del fuentes.txt
if errorlevel 1 (echo Hubo errores al compilar.) else (echo Listo. Ahora ejecuta ejecutar.bat)
