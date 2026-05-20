#!/bin/bash
echo "🛑 Deteniendo procesos Java anteriores..."
pkill -f "spring-boot" 2>/dev/null
pkill -f "ProyectosApplication" 2>/dev/null
sleep 2

echo "🧹 Limpiando compilación anterior..."
./mvnw clean

echo "🚀 Iniciando Nova..."
./mvnw spring-boot:run
