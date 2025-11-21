@echo off
title DAM2Chess - Juego de Ajedrez
echo Iniciando DAM2Chess...
echo.

REM Intenta ejecutar con java del PATH
java -jar "%~dp0DAM2Chess.jar"

REM Si falla, muestra mensaje de error
if errorlevel 1 (
    echo.
    echo ERROR: No se pudo ejecutar el juego.
    echo.
    echo Posibles causas:
    echo   - Java no esta instalado
    echo   - Java no esta en el PATH del sistema
    echo.
    echo Por favor instala Java 17 o superior desde:
    echo   https://www.oracle.com/java/technologies/downloads/
    echo.
    pause
)
