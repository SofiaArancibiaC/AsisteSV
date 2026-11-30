@echo off
echo Descargando microservicios Spring Boot...
echo.
echo Descargando eureka.zip...
curl -o eureka.zip "https://start.spring.io/starter.zip?type=maven-project&language=java&bootVersion=4.1.0&baseDir=eureka&groupId=com.js.smartvolt&artifactId=com-js-smartvolt-eureka&name=asiste-api-eureka&description=servicio-eureka&packageName=com.js.smartvolt.eureka&packaging=jar&javaVersion=21&dependencies=cloud-eureka-server,devtools"
echo.
echo Descargando ms-asiste-api.zip...
curl -o ms-asiste-api.zip "https://start.spring.io/starter.zip?type=maven-project&language=java&bootVersion=4.1.0&baseDir=ms-asiste-api&groupId=com.js.smartvolt&artifactId=com-js-smartvolt-asiste-api&name=asiste-api-asiste-api&description=servicio-asiste-api&packageName=com.js.smartvolt.asiste-api&packaging=jar&javaVersion=21&dependencies=web,data-jpa,lombok,postgresql,cloud-feign"
echo.
echo Descarga completada.
pause
