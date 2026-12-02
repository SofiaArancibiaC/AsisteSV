@echo off
echo ===== Iniciando Eureka Server =====
start "EUREKA" java -jar eureka\target\com.js.smartvolt-eureka-1.0-SNAPSHOT.jar --spring.profiles.active=test

timeout /t 5 /nobreak > nul

echo ===== Iniciando Microservicios =====

rem Agrega aqui los demas microservicios si necesitas

echo Todos los servicios han sido lanzados.
