@echo off
echo ===== Iniciando Eureka Server =====
start "eureka" mvn -f eureka spring-boot:run

timeout /t 5 /nobreak > nul

echo ===== Iniciando Microservicios =====

rem Agrega aqui los demas microservicios si necesitas
start "ms-asiste-api" mvn -f ms-asiste-api spring-boot:run

echo Todos los servicios han sido lanzados.
