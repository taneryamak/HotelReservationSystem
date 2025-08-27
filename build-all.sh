#!/bin/bash

echo "Building Hotel Reservation System..."

# Build common module first (required by other services)
echo "Building common module..."
cd common && ./mvnw clean install -DskipTests && cd ..

echo "Building eureka-server..."
cd eureka-server && ./mvnw clean package -DskipTests && cd ..

echo "Building api-gateway..."
cd api-gateway && ./mvnw clean package -DskipTests && cd ..

echo "Building auth-service..."
cd auth-service && ./mvnw clean package -DskipTests && cd ..

echo "Building hotel-service..."
cd hotel-service && ./mvnw clean package -DskipTests && cd ..

echo "Building reservation-service..."
cd reservation-service && ./mvnw clean package -DskipTests && cd ..

echo "Building notification-service..."
cd notification-service && ./mvnw clean package -DskipTests && cd ..

echo "All modules built successfully!"
echo "You can now run 'docker-compose up -d' to start all services."
