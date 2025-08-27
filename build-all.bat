@echo off

echo Building Hotel Reservation System...

REM Build common module first (required by other services)
echo Building common module...
cd common && mvnw.cmd clean install -DskipTests && cd ..

echo Building eureka-server...
cd eureka-server && mvnw.cmd clean package -DskipTests && cd ..

echo Building api-gateway...
cd api-gateway && mvnw.cmd clean package -DskipTests && cd ..

echo Building auth-service...
cd auth-service && mvnw.cmd clean package -DskipTests && cd ..

echo Building hotel-service...
cd hotel-service && mvnw.cmd clean package -DskipTests && cd ..

echo Building reservation-service...
cd reservation-service && mvnw.cmd clean package -DskipTests && cd ..

echo Building notification-service...
cd notification-service && mvnw.cmd clean package -DskipTests && cd ..

echo All modules built successfully!
echo You can now run 'docker-compose up -d' to start all services.

pause
