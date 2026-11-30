@echo off
echo ===== Iniciando Eureka Server =====
start "EUREKA" java -jar eureka\target\com.js.smartvolt-eureka-1.0-SNAPSHOT.jar --spring.profiles.active=test

timeout /t 5 /nobreak > nul

echo ===== Iniciando Microservicios =====
start "MS-ASISTE-API" java -jar ms-asiste-api\target\com.js.smartvolt-asiste-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=test
rem Agrega aqui los demas microservicios si necesitas

echo Todos los servicios han sido lanzados.
