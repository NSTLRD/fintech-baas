# 🏦 Fintech Platform - AI-Powered Investment Advisor

## 📋 Tabla de Contenidos
- [Pre-requisitos](#-pre-requisitos)
- [Instalación](#-instalación)
- [Configuración](#-configuración)
- [Ejecución](#-ejecución)
- [APIs y Documentación](#-apis-y-documentación)
- [Testing](#-testing)

---

## 🛠️ Pre-requisitos

### Obligatorios
- ☕ **Java 17+** (recomendado OpenJDK 21)
- 🗄️ **PostgreSQL 14+** 
- 🔑 **Keycloak** (para autenticación)

### APIs Externas (para funcionalidad completa)
- 🤖 **OpenAI API Key** - Para insights de IA
- 📈 **Alpaca API Key** - Para datos de mercado (Paper Trading)
- 💰 **Tatum API Key** - Para blockchain/USDC
- 💸 **Felix Pago API Key** - Para remesas

---

## 📦 Instalación

### Opción 1: Sin Docker (Recomendada para desarrollo)

#### 1. Instalar PostgreSQL
```bash
# Windows (con chocolatey)
choco install postgresql

# O descargar desde: https://www.postgresql.org/download/
```

#### 2. Crear base de datos
```sql
-- Conectar a PostgreSQL como superuser
CREATE DATABASE fintech_dev;
CREATE USER fintech_dev WITH PASSWORD 'dev_password';
GRANT ALL PRIVILEGES ON DATABASE fintech_dev TO fintech_dev;
```

#### 3. Instalar Keycloak (Opcional para testing)
```bash
# Descargar Keycloak desde: https://www.keycloak.org/downloads
# O usar version dockerizada si tienes Docker
```

### Opción 2: Con Docker Compose

```bash
# Instalar Docker Desktop desde: https://www.docker.com/products/docker-desktop/

# Una vez instalado Docker:
docker-compose up postgres keycloak -d
```

---

## ⚙️ Configuración

### 1. Variables de Entorno

Crea un archivo `.env` en la raíz del proyecto:

```bash
# Base de datos
export DB_URL=jdbc:postgresql://localhost:5432/fintech_dev
export DB_USERNAME=fintech_dev
export DB_PASSWORD=dev_password

# Keycloak (Opcional para testing básico)
export KEYCLOAK_ISSUER_URI=http://localhost:8080/realms/fintech-dev
export KEYCLOAK_JWK_SET_URI=http://localhost:8080/realms/fintech-dev/protocol/openid-connect/certs

# OpenAI para AI Advisor
export OPENAI_API_KEY=sk-tu-clave-openai-aqui
export OPENAI_MODEL=gpt-4o-mini

# Alpaca Paper Trading
export ALPACA_API_KEY=tu-alpaca-paper-key
export ALPACA_API_SECRET=tu-alpaca-paper-secret
export ALPACA_BASE_URL=https://paper-api.alpaca.markets

# Perfil de desarrollo
export SPRING_PROFILES_ACTIVE=dev
```

### 2. Aplicar Variables (Windows)
```cmd
# Cargar variables desde .env
for /f "delims=" %i in (.env) do %i
```

### 3. Aplicar Variables (Linux/Mac)
```bash
# Cargar variables desde .env
source .env
```

---

## 🚀 Ejecución

### Método 1: Maven Wrapper (Recomendado)

#### Sin Docker Compose
```bash
# Deshabilitar Docker Compose automático y ejecutar
./mvnw spring-boot:run -Dspring.docker.compose.enabled=false

# O con todas las variables inline
SPRING_PROFILES_ACTIVE=dev \
SPRING_DOCKER_COMPOSE_ENABLED=false \
DB_URL=jdbc:postgresql://localhost:5432/fintech_dev \
DB_USERNAME=fintech_dev \
DB_PASSWORD=dev_password \
OPENAI_API_KEY=tu-clave \
./mvnw spring-boot:run
```

#### Con Docker Compose (si tienes Docker)
```bash
# Ejecutar con Docker automático
./mvnw spring-boot:run
```

### Método 2: Java Directo
```bash
# Compilar
./mvnw clean package -DskipTests

# Ejecutar JAR
java -jar target/fintech-platform-0.0.1-SNAPSHOT.jar \
  --spring.profiles.active=dev \
  --spring.docker.compose.enabled=false
```

### Método 3: IDE
1. Abrir en **IntelliJ IDEA** o **VS Code**
2. Configurar variables de entorno en Run Configuration
3. Agregar VM option: `-Dspring.docker.compose.enabled=false`
4. Ejecutar `FintechPlatformApplication.main()`

---

## 📚 APIs y Documentación

### 🌐 URLs del Proyecto

| Servicio | URL | Descripción |
|----------|-----|-------------|
| **Aplicación** | http://localhost:8080 | API Principal |
| **Swagger UI** | http://localhost:8080/swagger-ui.html | Documentación interactiva |
| **Health Check** | http://localhost:8080/actuator/health | Estado de la aplicación |
| **AI Advisor Health** | http://localhost:8080/api/v1/ai-advisor/health | Estado del módulo IA |

### 🤖 Endpoints Principales del AI Advisor

```bash
# Health Check (sin autenticación)
curl -X GET http://localhost:8080/api/v1/ai-advisor/health

# Insight de mercado (requiere JWT)
curl -X POST http://localhost:8080/api/v1/ai-advisor/insights/market \
  -H "Authorization: Bearer tu-jwt-token" \
  -H "Content-Type: application/json" \
  -d '{
    "symbol": "AAPL",
    "timeframe": "1Day",
    "lookbackDays": 30,
    "userContext": {
      "riskProfile": "MEDIUM",
      "horizon": "LONG_TERM",
      "goal": "WEALTH_BUILDING"
    }
  }'
```

### 📈 Endpoints de Investment

```bash
# Obtener activos disponibles (sin auth)
curl -X GET http://localhost:8080/api/v1/investment/assets

# Estado del mercado (sin auth)
curl -X GET http://localhost:8080/api/v1/investment/clock

# Crear cuenta de inversión (requiere JWT)
curl -X POST http://localhost:8080/api/v1/investment/accounts \
  -H "Authorization: Bearer tu-jwt-token" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Juan",
    "lastName": "Pérez",
    "email": "juan@example.com"
  }'
```

---

## 🔧 Configuración Mínima para Testing

### Sin APIs Externas
Para probar la aplicación sin configurar APIs externas:

```bash
# Solo con base de datos local
./mvnw spring-boot:run \
  -Dspring.docker.compose.enabled=false \
  -Dspring.profiles.active=dev
```

Esto ejecutará la aplicación con:
- ✅ Base de datos PostgreSQL
- ✅ Endpoints básicos funcionando
- ⚠️ AI Advisor en modo placeholder
- ⚠️ Sin autenticación (endpoints públicos)

### Con OpenAI únicamente
```bash
export OPENAI_API_KEY=sk-tu-clave-real
export SPRING_PROFILES_ACTIVE=dev
./mvnw spring-boot:run -Dspring.docker.compose.enabled=false
```

---

## 🧪 Testing

### Health Checks
```bash
# Aplicación general
curl http://localhost:8080/actuator/health

# Módulo AI Advisor
curl http://localhost:8080/api/v1/ai-advisor/health

# Base de datos
curl http://localhost:8080/actuator/health/db
```

### Ejecutar Tests
```bash
# Tests unitarios
./mvnw test

# Tests de integración (requiere DB)
./mvnw verify

# Tests específicos del AI Advisor
./mvnw test -Dtest="*AdvisorTest"
```

---

## 🐛 Solución de Problemas

### Error: "Docker not found"
```bash
# Solución: Deshabilitar Docker Compose
./mvnw spring-boot:run -Dspring.docker.compose.enabled=false
```

### Error: "Database connection failed"
```bash
# Verificar que PostgreSQL esté corriendo
psql -h localhost -p 5432 -U fintech_dev -d fintech_dev

# O verificar los logs de PostgreSQL
```

### Error: "OpenAI API authentication failed"
```bash
# Verificar que la API key sea válida
curl https://api.openai.com/v1/models \
  -H "Authorization: Bearer tu-clave"
```

### Error: "Port 8080 already in use"
```bash
# Cambiar puerto
./mvnw spring-boot:run -Dserver.port=8081
```

---

## 📊 Monitoreo y Métricas

### Actuator Endpoints
- `/actuator/health` - Estado de la aplicación
- `/actuator/metrics` - Métricas de rendimiento  
- `/actuator/env` - Variables de entorno
- `/actuator/configprops` - Propiedades de configuración

### Prometheus Metrics
- Disponible en: `/actuator/prometheus`
- Para integración con Grafana

---

## 🚀 Deploy en Producción

### Variables de Entorno para Producción
```bash
export SPRING_PROFILES_ACTIVE=prod
export DB_URL=jdbc:postgresql://tu-db-prod:5432/fintech
export OPENAI_API_KEY=tu-clave-prod
export ALPACA_BASE_URL=https://api.alpaca.markets  # Live trading
```

### Comandos de Deploy
```bash
# Compilar para producción
./mvnw clean package -Pprod

# Ejecutar en producción
java -Xms512m -Xmx2g -jar target/fintech-platform-0.0.1-SNAPSHOT.jar
```

---

## 📞 Soporte

Para problemas o preguntas:
1. Verificar logs en `logs/application.log`
2. Revisar [Issues en GitHub](#)
3. Consultar documentación de Swagger

¡Tu plataforma fintech con IA está lista! 🎉