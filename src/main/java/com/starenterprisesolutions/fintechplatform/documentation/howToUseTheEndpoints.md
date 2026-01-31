# Fintech Platform API - Guía de Flujo de Usuario

## 📋 Tabla de Contenidos
- Introducción
- Prerequisitos
- Flujo Completo de Creación de Usuario
- Módulos Disponibles
- Ejemplos de Peticiones

---

## 🎯 Introducción

Esta guía describe el flujo completo para crear un usuario y utilizar todas las funcionalidades de la Fintech Platform API. La plataforma ofrece servicios de wallet USDC, inversiones, remesas y asesoría AI.

**Base URL (Desarrollo):** `http://localhost:8080`  
**Base URL (Producción):** `https://api.fintechplatform.com`

---

## ✅ Prerequisitos

Antes de comenzar, necesitas:

1. **Keycloak configurado** - Sistema de autenticación OAuth2/OIDC
2. **Token JWT** - Obtenido después del login en Keycloak
3. **Headers requeridos en todas las peticiones:**
   ```
   Authorization: Bearer {JWT_TOKEN}
   Content-Type: application/json
   ```

---

## 🚀 Flujo Completo de Creación de Usuario

### **Paso 1: Registro y Autenticación en Keycloak**

> ⚠️ **Nota:** Este paso se realiza fuera de la API de Fintech Platform

1. Registrar usuario en Keycloak
2. Obtener `keycloakId` del usuario registrado
3. Autenticar y obtener JWT token

```bash
# Ejemplo de login en Keycloak (ajustar según tu configuración)
curl -X POST 'http://localhost:8080/realms/{realm}/protocol/openid-connect/token' \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d 'grant_type=password' \
  -d 'client_id={client_id}' \
  -d 'username={username}' \
  -d 'password={password}'
```

**Respuesta esperada:**
```json
{
  "access_token": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...",
  "expires_in": 300,
  "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "token_type": "Bearer"
}
```

---

### **Paso 2: Crear Usuario en Fintech Platform**

**Endpoint:** `POST /api/v1/users`  
**Tag:** User Management  
**Autenticación:** Bearer Token requerido

**Request Body:**
```json
{
  "email": "juan.perez@example.com",
  "keycloakId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "firstName": "Juan",
  "lastName": "Pérez",
  "country": "US",
  "ssn": "123-45-6789",
  "kycStatus": "NOT_STARTED"
}
```

**Ejemplo cURL:**
```bash
curl -X POST 'http://localhost:8080/api/v1/users' \
  -H 'Authorization: Bearer {JWT_TOKEN}' \
  -H 'Content-Type: application/json' \
  -d '{
    "email": "juan.perez@example.com",
    "keycloakId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "firstName": "Juan",
    "lastName": "Pérez",
    "country": "US",
    "ssn": "123-45-6789",
    "kycStatus": "NOT_STARTED"
  }'
```

**Respuesta esperada:**
```json
"3fa85f64-5717-4562-b3fc-2c963f66afa6"
```
*(El UUID del usuario creado)*

---

### **Paso 3: Verificar Perfil de Usuario**

**Endpoint:** `GET /api/v1/users/me`  
**Tag:** User Management

**Ejemplo cURL:**
```bash
curl -X GET 'http://localhost:8080/api/v1/users/me' \
  -H 'Authorization: Bearer {JWT_TOKEN}'
```

**Respuesta esperada:**
```json
{
  "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "email": "juan.perez@example.com",
  "keycloakId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "firstName": "Juan",
  "lastName": "Pérez",
  "country": "US",
  "kycStatus": "NOT_STARTED",
  "active": true,
  "createdAt": "2025-12-31T15:30:00Z",
  "updatedAt": "2025-12-31T15:30:00Z"
}
```

---

## 💼 Módulos Disponibles

Una vez creado el usuario, puedes acceder a los siguientes módulos:

### 1️⃣ **Módulo Wallet (USDC)**
### 2️⃣ **Módulo Investment (Trading)**
### 3️⃣ **Módulo Remittance (Remesas)**
### 4️⃣ **Módulo AI Advisor (Asesoría Inteligente)**

---

## 1️⃣ Módulo Wallet - Gestión de Billetera USDC

### **Paso 4: Crear Wallet USDC**

**Endpoint:** `POST /api/v1/wallet`  
**Tag:** Wallet  
**Descripción:** Crea una wallet USDC automáticamente para el usuario autenticado

> 📝 **Importante:** No requiere body. El `userId` se extrae del JWT token.

**Ejemplo cURL:**
```bash
curl -X POST 'http://localhost:8080/api/v1/wallet' \
  -H 'Authorization: Bearer {JWT_TOKEN}'
```

**Respuesta esperada:**
```json
"7c8d9e0f-1a2b-3c4d-5e6f-7a8b9c0d1e2f"
```
*(El UUID de la wallet creada)*

**Posibles errores:**
- `400 Bad Request` - El usuario ya tiene una wallet

---

### **Paso 5: Consultar Balance de Wallet**

**Endpoint:** `GET /api/v1/wallet/balance?walletId={walletId}`  
**Tag:** Wallet

**Ejemplo cURL:**
```bash
curl -X GET 'http://localhost:8080/api/v1/wallet/balance?walletId=7c8d9e0f-1a2b-3c4d-5e6f-7a8b9c0d1e2f' \
  -H 'Authorization: Bearer {JWT_TOKEN}'
```

**Respuesta esperada:**
```json
{
  "id": "7c8d9e0f-1a2b-3c4d-5e6f-7a8b9c0d1e2f",
  "userId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "currency": "USDC",
  "balance": 0.00,
  "active": true,
  "createdAt": "2025-12-31T15:35:00Z"
}
```

---

### **Paso 6: Transferir USDC a Dirección Externa**

**Endpoint:** `POST /api/v1/wallet/transfer`  
**Tag:** Wallet

**Request Body:**
```json
{
  "walletId": "7c8d9e0f-1a2b-3c4d-5e6f-7a8b9c0d1e2f",
  "amount": 100.50,
  "toAddress": "0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb",
  "memo": "Payment for services"
}
```

**Ejemplo cURL:**
```bash
curl -X POST 'http://localhost:8080/api/v1/wallet/transfer' \
  -H 'Authorization: Bearer {JWT_TOKEN}' \
  -H 'Content-Type: application/json' \
  -d '{
    "walletId": "7c8d9e0f-1a2b-3c4d-5e6f-7a8b9c0d1e2f",
    "amount": 100.50,
    "toAddress": "0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb",
    "memo": "Payment for services"
  }'
```

**Respuesta esperada:**
```json
{
  "transactionId": "9a8b7c6d-5e4f-3a2b-1c0d-9e8f7a6b5c4d",
  "status": "PENDING",
  "txHash": "0xabc123def456..."
}
```

---

## 2️⃣ Módulo Investment - Trading de Acciones

### **Paso 7: Crear Cuenta de Inversión (KYC Requerido)**

**Endpoint:** `POST /api/v1/investment/accounts`  
**Tag:** Investment

> ⚠️ **Prerequisito:** El usuario debe tener `kycStatus: "APPROVED"`

**Request Body:**
```json
{
  "firstName": "Juan",
  "lastName": "Pérez",
  "email": "juan.perez@example.com",
  "phoneNumber": "+1234567890",
  "streetAddress": "123 Main St",
  "city": "New York",
  "state": "NY",
  "postalCode": "10001",
  "dateOfBirth": "1990-01-15",
  "taxId": "123-45-6789"
}
```

**Ejemplo cURL:**
```bash
curl -X POST 'http://localhost:8080/api/v1/investment/accounts' \
  -H 'Authorization: Bearer {JWT_TOKEN}' \
  -H 'Content-Type: application/json' \
  -d '{
    "firstName": "Juan",
    "lastName": "Pérez",
    "email": "juan.perez@example.com",
    "phoneNumber": "+1234567890",
    "streetAddress": "123 Main St",
    "city": "New York",
    "state": "NY",
    "postalCode": "10001",
    "dateOfBirth": "1990-01-15",
    "taxId": "123-45-6789"
  }'
```

**Respuesta esperada:**
```json
"alpaca-account-123456"
```

---

### **Paso 8: Consultar Detalles de Cuenta de Inversión**

**Endpoint:** `GET /api/v1/investment/accounts`  
**Tag:** Investment

**Ejemplo cURL:**
```bash
curl -X GET 'http://localhost:8080/api/v1/investment/accounts' \
  -H 'Authorization: Bearer {JWT_TOKEN}'
```

**Respuesta esperada:**
```json
{
  "id": "alpaca-account-123456",
  "accountNumber": "PA1234567890",
  "status": "ACTIVE",
  "currency": "USD",
  "equity": 10000.00,
  "cash": 10000.00,
  "buyingPower": 20000.00,
  "createdAt": "2025-12-31T16:00:00Z",
  "accountType": "MARGIN"
}
```

---

### **Paso 9: Buscar Activos Disponibles para Trading**

**Endpoint:** `GET /api/v1/investment/assets?status=active&assetClass=us_equity`  
**Tag:** Investment

**Ejemplo cURL:**
```bash
curl -X GET 'http://localhost:8080/api/v1/investment/assets?status=active&assetClass=us_equity' \
  -H 'Authorization: Bearer {JWT_TOKEN}'
```

**Respuesta esperada:**
```json
[
  {
    "id": "asset-uuid-1",
    "symbol": "AAPL",
    "name": "Apple Inc.",
    "exchange": "NASDAQ",
    "assetClass": "us_equity",
    "tradable": true,
    "marginable": true,
    "shortable": true,
    "fractionable": true,
    "status": "active"
  },
  {
    "id": "asset-uuid-2",
    "symbol": "TSLA",
    "name": "Tesla Inc.",
    "exchange": "NASDAQ",
    "assetClass": "us_equity",
    "tradable": true,
    "marginable": true,
    "shortable": false,
    "fractionable": true,
    "status": "active"
  }
]
```

---

### **Paso 10: Verificar si el Mercado está Abierto**

**Endpoint:** `GET /api/v1/investment/clock`  
**Tag:** Investment

**Ejemplo cURL:**
```bash
curl -X GET 'http://localhost:8080/api/v1/investment/clock' \
  -H 'Authorization: Bearer {JWT_TOKEN}'
```

**Respuesta esperada:**
```json
{
  "timestamp": "2025-12-31T16:30:00Z",
  "isOpen": true,
  "nextOpen": "2026-01-02T14:30:00Z",
  "nextClose": "2025-12-31T21:00:00Z"
}
```

---

### **Paso 11: Colocar una Orden de Compra (Market Order)**

**Endpoint:** `POST /api/v1/investment/orders`  
**Tag:** Investment

**Request Body - Market Order:**
```json
{
  "symbol": "AAPL",
  "side": "BUY",
  "type": "MARKET",
  "quantity": 10,
  "orderType": "market",
  "timeInForce": "day"
}
```

**Request Body - Limit Order:**
```json
{
  "symbol": "TSLA",
  "side": "BUY",
  "type": "LIMIT",
  "quantity": 5,
  "limitPrice": 250.00,
  "orderType": "limit",
  "timeInForce": "gtc"
}
```

**Ejemplo cURL:**
```bash
curl -X POST 'http://localhost:8080/api/v1/investment/orders' \
  -H 'Authorization: Bearer {JWT_TOKEN}' \
  -H 'Content-Type: application/json' \
  -d '{
    "symbol": "AAPL",
    "side": "BUY",
    "type": "MARKET",
    "quantity": 10,
    "orderType": "market",
    "timeInForce": "day"
  }'
```

**Respuesta esperada:**
```json
"order-uuid-12345"
```

---

### **Paso 12: Consultar Órdenes de Trading**

**Endpoint:** `GET /api/v1/investment/orders?status=all&limit=50`  
**Tag:** Investment

**Ejemplo cURL:**
```bash
curl -X GET 'http://localhost:8080/api/v1/investment/orders?status=all&limit=50' \
  -H 'Authorization: Bearer {JWT_TOKEN}'
```

**Respuesta esperada:**
```json
[
  {
    "id": "order-uuid-12345",
    "clientOrderId": "client-order-1",
    "symbol": "AAPL",
    "side": "BUY",
    "orderType": "market",
    "qty": 10,
    "filledQty": 10,
    "status": "filled",
    "filledAvgPrice": 175.50,
    "createdAt": "2025-12-31T16:35:00Z",
    "filledAt": "2025-12-31T16:35:05Z"
  }
]
```

---

### **Paso 13: Ver Posiciones Actuales**

**Endpoint:** `GET /api/v1/investment/positions`  
**Tag:** Investment

**Ejemplo cURL:**
```bash
curl -X GET 'http://localhost:8080/api/v1/investment/positions' \
  -H 'Authorization: Bearer {JWT_TOKEN}'
```

**Respuesta esperada:**
```json
[
  {
    "symbol": "AAPL",
    "qty": 10,
    "avgEntryPrice": "175.50",
    "currentPrice": 178.25,
    "marketValue": 1782.50,
    "costBasis": 1755.00,
    "unrealizedPl": 27.50,
    "unrealizedPlpc": 0.0157,
    "side": "long"
  }
]
```

---

### **Paso 14: Cancelar una Orden**

**Endpoint:** `DELETE /api/v1/investment/orders/{orderId}`  
**Tag:** Investment

**Ejemplo cURL:**
```bash
curl -X DELETE 'http://localhost:8080/api/v1/investment/orders/order-uuid-12345' \
  -H 'Authorization: Bearer {JWT_TOKEN}'
```

**Respuesta:** `200 OK` (sin body)

---

## 3️⃣ Módulo Remittance - Envío de Remesas a LATAM

### **Paso 15: Enviar Remesa a Beneficiario**

**Endpoint:** `POST /api/v1/remittance/send`  
**Tag:** Remittance

**Request Body:**
```json
{
  "beneficiaryId": "beneficiary-uuid-789",
  "amount": 500.00,
  "currency": "USD"
}
```

**Ejemplo cURL:**
```bash
curl -X POST 'http://localhost:8080/api/v1/remittance/send' \
  -H 'Authorization: Bearer {JWT_TOKEN}' \
  -H 'Content-Type: application/json' \
  -d '{
    "beneficiaryId": "beneficiary-uuid-789",
    "amount": 500.00,
    "currency": "USD"
  }'
```

**Respuesta esperada:**
```json
{
  "id": "remittance-uuid-456",
  "beneficiaryId": "beneficiary-uuid-789",
  "sourceAmount": 500.00,
  "sourceCurrency": "USD",
  "destinationAmount": 10250.00,
  "destinationCurrency": "MXN",
  "exchangeRate": 20.50,
  "fee": 5.00,
  "status": "CREATED",
  "createdAt": "2025-12-31T17:00:00Z"
}
```

---

### **Paso 16: Consultar Estado de Remesa**

**Endpoint:** `GET /api/v1/remittance/{id}`  
**Tag:** Remittance

**Ejemplo cURL:**
```bash
curl -X GET 'http://localhost:8080/api/v1/remittance/remittance-uuid-456' \
  -H 'Authorization: Bearer {JWT_TOKEN}'
```

**Respuesta esperada:**
```json
{
  "id": "remittance-uuid-456",
  "beneficiaryId": "beneficiary-uuid-789",
  "sourceAmount": 500.00,
  "sourceCurrency": "USD",
  "destinationAmount": 10250.00,
  "destinationCurrency": "MXN",
  "exchangeRate": 20.50,
  "fee": 5.00,
  "status": "COMPLETED",
  "createdAt": "2025-12-31T17:00:00Z",
  "completedAt": "2025-12-31T17:05:00Z"
}
```

**Estados posibles:**
- `CREATED` - Remesa creada
- `STARTED` - Procesamiento iniciado
- `IN_PROGRESS` - En proceso
- `COMPLETED` - Completada exitosamente
- `FAILED` - Falló
- `CANCELLED` - Cancelada

---

## 4️⃣ Módulo AI Advisor - Asesoría Inteligente de Inversiones

### **Paso 17: Verificar Salud del Servicio AI**

**Endpoint:** `GET /api/v1/ai-advisor/health`  
**Tag:** AI Advisor

**Ejemplo cURL:**
```bash
curl -X GET 'http://localhost:8080/api/v1/ai-advisor/health' \
  -H 'Authorization: Bearer {JWT_TOKEN}'
```

**Respuesta esperada:**
```json
{
  "status": "HEALTHY",
  "model": "Claude Sonnet 4.5",
  "version": "1.0.0",
  "timestamp": "2025-12-31T17:30:00Z",
  "aiService": {
    "status": "UP",
    "message": "AI service operational",
    "responseTime": 150
  },
  "marketDataService": {
    "status": "UP",
    "message": "Market data available",
    "responseTime": 85
  },
  "database": {
    "status": "UP",
    "message": "Database connected",
    "responseTime": 25
  }
}
```

---

### **Paso 18: Chatear con el AI Advisor**

**Endpoint:** `POST /api/v1/ai-advisor/chat`  
**Tag:** AI Advisor

**Request Body:**
```json
{
  "userId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "message": "¿Cuál es el mejor momento para comprar acciones de tecnología?",
  "context": {
    "riskProfile": "MEDIUM",
    "horizon": "LONG_TERM",
    "portfolioValue": "10000",
    "includePortfolioData": true
  }
}
```

**Ejemplo cURL:**
```bash
curl -X POST 'http://localhost:8080/api/v1/ai-advisor/chat' \
  -H 'Authorization: Bearer {JWT_TOKEN}' \
  -H 'Content-Type: application/json' \
  -d '{
    "userId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
    "message": "¿Cuál es el mejor momento para comprar acciones de tecnología?",
    "context": {
      "riskProfile": "MEDIUM",
      "horizon": "LONG_TERM",
      "portfolioValue": "10000",
      "includePortfolioData": true
    }
  }'
```

**Respuesta esperada:**
```json
{
  "sessionId": "session-uuid-abc123",
  "reply": "Basándome en el análisis de mercado actual y tu perfil de riesgo medio con horizonte de largo plazo, te recomiendo considerar lo siguiente...",
  "followUps": [
    "¿Qué acciones de tecnología específicas debo considerar?",
    "¿Cuánto debería invertir del total de mi portafolio?",
    "¿Cuáles son los riesgos de invertir en tecnología ahora?"
  ],
  "suggestedActions": [
    {
      "type": "GET_MARKET_INSIGHT",
      "label": "Analizar sector tecnológico",
      "description": "Obtener análisis detallado del sector tech",
      "payload": {
        "symbols": ["AAPL", "MSFT", "GOOGL"]
      }
    }
  ],
  "disclaimer": "Esta información es solo educativa y no constituye asesoría financiera profesional.",
  "timestamp": "2025-12-31T18:00:00Z",
  "tokensUsed": 450,
  "confidence": 0.85
}
```

---

### **Paso 19: Generar Insight de Mercado para un Símbolo**

**Endpoint:** `POST /api/v1/ai-advisor/insights/market`  
**Tag:** AI Advisor

**Request Body:**
```json
{
  "symbol": "AAPL",
  "timeframe": "1D",
  "lookbackDays": 30,
  "userContext": {
    "riskProfile": "MEDIUM",
    "horizon": "MEDIUM_TERM",
    "goal": "Growth and income"
  }
}
```

**Ejemplo cURL:**
```bash
curl -X POST 'http://localhost:8080/api/v1/ai-advisor/insights/market' \
  -H 'Authorization: Bearer {JWT_TOKEN}' \
  -H 'Content-Type: application/json' \
  -d '{
    "symbol": "AAPL",
    "timeframe": "1D",
    "lookbackDays": 30,
    "userContext": {
      "riskProfile": "MEDIUM",
      "horizon": "MEDIUM_TERM",
      "goal": "Growth and income"
    }
  }'
```

**Respuesta esperada:**
```json
{
  "symbol": "AAPL",
  "generatedAt": "2025-12-31T18:15:00Z",
  "indicators": {
    "rsi14": 58.5,
    "sma20": 175.30,
    "sma50": 172.80,
    "sma200": 168.50,
    "macd": {
      "value": 2.15,
      "signal": 1.85,
      "histogram": 0.30
    },
    "volumeRatio": 1.25,
    "volatility": 0.18
  },
  "risk": {
    "level": "MEDIUM",
    "reasons": [
      "Volatilidad moderada en últimas 30 sesiones",
      "RSI en zona neutral (40-60)",
      "Tendencia alcista de mediano plazo intacta"
    ],
    "score": 5.5
  },
  "insight": {
    "summary": "AAPL muestra una tendencia alcista consolidada con momentum positivo. Los indicadores técnicos sugieren continuidad en el precio.",
    "scenarios": [
      {
        "title": "Escenario Alcista (60% probabilidad)",
        "text": "Si el precio se mantiene sobre SMA50 ($172.80), podría alcanzar $185 en 2-3 semanas",
        "probability": "HIGH"
      },
      {
        "title": "Escenario Neutral (30% probabilidad)",
        "text": "Consolidación lateral entre $170-$180 mientras el mercado espera resultados trimestrales",
        "probability": "MEDIUM"
      },
      {
        "title": "Escenario Bajista (10% probabilidad)",
        "text": "Ruptura bajo SMA50 podría llevar a corrección hacia $165",
        "probability": "LOW"
      }
    ],
    "keyPoints": [
      "Precio operando sobre todas las medias móviles principales",
      "MACD muestra cruce alcista reciente",
      "Volumen ligeramente superior al promedio",
      "Soporte clave en $172.80 (SMA50)",
      "Resistencia en $180.00"
    ],
    "disclaimer": "Este análisis es solo informativo y no constituye recomendación de inversión."
  },
  "confidence": 0.82
}
```

---

### **Paso 20: Generar Ideas de Trading (Trade Ideas)**

**Endpoint:** `POST /api/v1/ai-advisor/trade-ideas`  
**Tag:** AI Advisor

**Request Body:**
```json
{
  "symbol": "TSLA",
  "style": "SWING",
  "riskProfile": "MEDIUM",
  "capital": 5000,
  "timeframe": "4H",
  "lookbackDays": 14
}
```

**Ejemplo cURL:**
```bash
curl -X POST 'http://localhost:8080/api/v1/ai-advisor/trade-ideas' \
  -H 'Authorization: Bearer {JWT_TOKEN}' \
  -H 'Content-Type: application/json' \
  -d '{
    "symbol": "TSLA",
    "style": "SWING",
    "riskProfile": "MEDIUM",
    "capital": 5000,
    "timeframe": "4H",
    "lookbackDays": 14
  }'
```

**Respuesta esperada:**
```json
{
  "symbol": "TSLA",
  "generatedAt": "2025-12-31T18:30:00Z",
  "idea": {
    "bias": "BULLISH",
    "entry": {
      "type": "LIMIT",
      "from": 248.50,
      "to": 252.00,
      "reasoning": "Zona de soporte en SMA20 y retroceso Fibonacci 0.618"
    },
    "stop": {
      "type": "TRAILING",
      "level": 240.00,
      "why": "Bajo el mínimo reciente y SMA50",
      "riskAmount": 125.00
    },
    "takeProfit": [
      {
        "level": 265.00,
        "percentage": 50,
        "reasoning": "Resistencia previa + extensión Fibonacci 1.272"
      },
      {
        "level": 278.00,
        "percentage": 50,
        "reasoning": "Máximo histórico reciente"
      }
    ],
    "positionSizing": {
      "suggestedQty": 10,
      "maxRiskAmount": 125.00,
      "note": "2.5% del capital total en riesgo",
      "riskRewardRatio": 2.8
    },
    "timeHorizon": "5-10 días de trading",
    "keyLevels": [
      "Soporte: $240, $235, $228",
      "Resistencia: $265, $278, $285"
    ]
  },
  "riskNotes": [
    "Considerar noticias macroeconómicas que puedan afectar el sector tech",
    "Volatilidad alta esperada - ajustar tamaño de posición si es necesario",
    "Monitorear volumen - validación importante para la entrada"
  ],
  "disclaimer": "Esta idea de trading es educativa. Consulta con un asesor financiero antes de operar.",
  "confidence": 0.78
}
```

---

### **Paso 21: Analizar Portfolio Completo**

**Endpoint:** `POST /api/v1/ai-advisor/insights/portfolio`  
**Tag:** AI Advisor

**Request Body:**
```json
{
  "userId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "brokerAccountId": "alpaca-account-123456",
  "constraints": {
    "maxSingleAssetPct": 0.15,
    "avoidSectors": ["Energy"],
    "preferredAssets": ["AAPL", "MSFT"],
    "minCashPosition": 0.05,
    "rebalanceFrequency": "monthly"
  }
}
```

**Ejemplo cURL:**
```bash
curl -X POST 'http://localhost:8080/api/v1/ai-advisor/insights/portfolio' \
  -H 'Authorization: Bearer {JWT_TOKEN}' \
  -H 'Content-Type: application/json' \
  -d '{
    "userId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
    "brokerAccountId": "alpaca-account-123456",
    "constraints": {
      "maxSingleAssetPct": 0.15,
      "avoidSectors": ["Energy"],
      "preferredAssets": ["AAPL", "MSFT"],
      "minCashPosition": 0.05,
      "rebalanceFrequency": "monthly"
    }
  }'
```

**Respuesta esperada:**
```json
{
  "generatedAt": "2025-12-31T19:00:00Z",
  "overview": {
    "riskLevel": "MEDIUM",
    "diversificationScore": 7.2,
    "totalValue": 12500.00,
    "positionCount": 8,
    "cashPercentage": 8.5,
    "topConcentrations": [
      {
        "symbol": "AAPL",
        "percentage": 18.5,
        "sector": "Technology"
      },
      {
        "symbol": "MSFT",
        "percentage": 15.2,
        "sector": "Technology"
      },
      {
        "symbol": "GOOGL",
        "percentage": 12.3,
        "sector": "Technology"
      }
    ]
  },
  "suggestions": [
    {
      "type": "REDUCE_CONCENTRATION",
      "title": "Reducir exposición a tecnología",
      "detail": "El portafolio tiene 46% en tecnología. Considera reducir a 35% para mejor diversificación.",
      "candidates": [],
      "priority": "HIGH",
      "actionable": "Vender 5% de AAPL y 3% de GOOGL"
    },
    {
      "type": "ADD_SECTOR",
      "title": "Agregar exposición a Healthcare",
      "detail": "Portfolio carece de exposición al sector salud, que muestra resiliencia en mercados volátiles.",
      "candidates": ["JNJ", "UNH", "PFE"],
      "priority": "MEDIUM",
      "actionable": "Considerar 10-15% del portafolio en Healthcare"
    },
    {
      "type": "REBALANCE",
      "title": "Rebalanceo sugerido",
      "detail": "Algunas posiciones han crecido desproporcionadamente vs objetivos originales.",
      "candidates": [],
      "priority": "MEDIUM",
      "actionable": "Vender ganadores parcialmente, reinvertir en rezagados"
    }
  ],
  "disclaimer": "Este análisis es solo informativo. Consulta con un asesor financiero certificado antes de tomar decisiones."
}
```

---

### **Paso 22: Explicar una Orden Antes de Ejecutarla**

**Endpoint:** `POST /api/v1/ai-advisor/explain/order`  
**Tag:** AI Advisor

**Request Body:**
```json
{
  "symbol": "NVDA",
  "side": "BUY",
  "type": "LIMIT",
  "limitPrice": 485.00,
  "qty": 20,
  "timeInForce": "day"
}
```

**Ejemplo cURL:**
```bash
curl -X POST 'http://localhost:8080/api/v1/ai-advisor/explain/order' \
  -H 'Authorization: Bearer {JWT_TOKEN}' \
  -H 'Content-Type: application/json' \
  -d '{
    "symbol": "NVDA",
    "side": "BUY",
    "type": "LIMIT",
    "limitPrice": 485.00,
    "qty": 20,
    "timeInForce": "day"
  }'
```

**Respuesta esperada:**
```json
{
  "explanation": "Esta orden de compra limitada para 20 acciones de NVDA a $485 se ejecutará solo si el precio alcanza o cae por debajo de ese nivel durante el día de hoy. Si el precio actual es $490, esperarías una caída de $5 para que se ejecute.",
  "risks": [
    "La orden puede no ejecutarse si el precio no alcanza $485",
    "Si se ejecuta parcialmente, tendrás menos acciones de las esperadas",
    "Volatilidad de NVDA puede causar gaps de precio",
    "Comisiones y fees aplicarán"
  ],
  "benefits": [
    "Control total sobre el precio de entrada",
    "Evitas pagar de más en un mercado volátil",
    "Puedes establecer tu precio objetivo basado en análisis técnico",
    "No hay riesgo de ejecución a precio desfavorable"
  ],
  "confirmChecklist": [
    "✓ Verificar que $485 es un nivel de soporte técnico válido",
    "✓ Confirmar que tienes suficiente capital ($9,700)",
    "✓ Revisar noticias recientes de NVDA",
    "✓ Confirmar que la orden expira al final del día",
    "✓ Tener plan de stop-loss si la orden se ejecuta"
  ],
  "costAnalysis": {
    "estimatedFees": 0.00,
    "totalCost": 9700.00,
    "totalReceive": 0.00,
    "impactOnPortfolio": 0.776,
    "marginRequirement": 4850.00
  },
  "recommendation": "PROCEED_WITH_CAUTION: El precio límite de $485 está 1% por debajo del precio actual. Considera si realmente esperas esa caída o si deberías ajustar a $487-$488 para mayor probabilidad de ejecución.",
  "disclaimer": "Esta explicación es educativa. Verifica todos los detalles antes de confirmar la orden."
}
```

---

### **Paso 23: Crear Alertas Inteligentes**

**Endpoint:** `POST /api/v1/ai-advisor/alerts`  
**Tag:** AI Advisor

**Request Body - Alerta de RSI:**
```json
{
  "userId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "symbol": "AAPL",
  "ruleType": "RSI_BELOW",
  "thresholdValue": 30,
  "timeframe": "1D",
  "condition": "BELOW",
  "delivery": ["PUSH", "EMAIL"],
  "description": "Alertar cuando AAPL entre en zona de sobreventa"
}
```

**Request Body - Alerta de Precio:**
```json
{
  "userId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "symbol": "TSLA",
  "ruleType": "PRICE_ABOVE",
  "thresholdValue": 300,
  "condition": "ABOVE",
  "delivery": ["IN_APP", "PUSH"],
  "description": "Alertar cuando TSLA rompa resistencia de $300"
}
```

**Ejemplo cURL:**
```bash
curl -X POST 'http://localhost:8080/api/v1/ai-advisor/alerts' \
  -H 'Authorization: Bearer {JWT_TOKEN}' \
  -H 'Content-Type: application/json' \
  -d '{
    "userId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
    "symbol": "AAPL",
    "ruleType": "RSI_BELOW",
    "thresholdValue": 30,
    "timeframe": "1D",
    "condition": "BELOW",
    "delivery": ["PUSH", "EMAIL"],
    "description": "Alertar cuando AAPL entre en zona de sobreventa"
  }'
```

**Respuesta esperada:**
```json
"alert-rule-uuid-xyz789"
```

---

### **Paso 24: Consultar Alertas Activas**

**Endpoint:** `GET /api/v1/ai-advisor/alerts?symbol=AAPL&activeOnly=true`  
**Tag:** AI Advisor

**Ejemplo cURL:**
```bash
curl -X GET 'http://localhost:8080/api/v1/ai-advisor/alerts?symbol=AAPL&activeOnly=true' \
  -H 'Authorization: Bearer {JWT_TOKEN}'
```

**Respuesta esperada:**
```json
[
  {
    "ruleId": "alert-rule-uuid-xyz789",
    "userId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
    "symbol": "AAPL",
    "ruleName": null,
    "ruleType": "RSI_BELOW",
    "thresholdValue": 30.0,
    "timeframe": "1D",
    "condition": "BELOW",
    "deliveryMethods": ["PUSH", "EMAIL"],
    "isActive": true,
    "lastTriggeredAt": null,
    "triggerCount": 0,
    "cooldownMinutes": 60,
    "description": "Alertar cuando AAPL entre en zona de sobreventa",
    "createdAt": "2025-12-31T19:30:00Z"
  }
]
```

---

### **Paso 25: Eliminar una Alerta**

**Endpoint:** `DELETE /api/v1/ai-advisor/alerts/{alertId}`  
**Tag:** AI Advisor

**Ejemplo cURL:**
```bash
curl -X DELETE 'http://localhost:8080/api/v1/ai-advisor/alerts/alert-rule-uuid-xyz789' \
  -H 'Authorization: Bearer {JWT_TOKEN}'
```

**Respuesta:** `200 OK` (sin body)

---

### **Paso 26: Consultar Historial de Insights**

**Endpoint:** `GET /api/v1/ai-advisor/insights?symbol=AAPL&type=MARKET_SNAPSHOT&page=0&size=20&includeArchived=false`  
**Tag:** AI Advisor

**Ejemplo cURL:**
```bash
curl -X GET 'http://localhost:8080/api/v1/ai-advisor/insights?symbol=AAPL&type=MARKET_SNAPSHOT&page=0&size=20&includeArchived=false' \
  -H 'Authorization: Bearer {JWT_TOKEN}'
```

**Respuesta esperada:**
```json
{
  "content": [
    {
      "insightId": "insight-uuid-1",
      "userId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
      "symbol": "AAPL",
      "insightType": "MARKET_SNAPSHOT",
      "title": "Análisis de mercado AAPL - 31 Dic 2025",
      "summary": "AAPL muestra tendencia alcista consolidada...",
      "riskLevel": "MEDIUM",
      "confidenceScore": 0.82,
      "generatedAt": "2025-12-31T18:15:00Z",
      "isArchived": false
    }
  ],
  "totalElements": 15,
  "totalPages": 1,
  "size": 20,
  "number": 0,
  "first": true,
  "last": true,
  "empty": false
}
```

---

## 📊 Resumen del Flujo Completo

### Orden Recomendado de Operaciones:

1. **Autenticación** → Obtener JWT de Keycloak
2. **Crear Usuario** → `POST /api/v1/users`
3. **Verificar Perfil** → `GET /api/v1/users/me`
4. **Crear Wallet** → `POST /api/v1/wallet`
5. **Consultar Balance** → `GET /api/v1/wallet/balance`
6. **Completar KYC** → (Proceso externo)
7. **Crear Cuenta Inversión** → `POST /api/v1/investment/accounts`
8. **Explorar Activos** → `GET /api/v1/investment/assets`
9. **Verificar Mercado** → `GET /api/v1/investment/clock`
10. **Usar AI Advisor** → Chatear, generar insights, crear alertas
11. **Colocar Órdenes** → `POST /api/v1/investment/orders`
12. **Monitorear Posiciones** → `GET /api/v1/investment/positions`
13. **Enviar Remesas** → `POST /api/v1/remittance/send` (si aplica)

---

## 🔒 Seguridad

Todos los endpoints requieren:
- **Header:** `Authorization: Bearer {JWT_TOKEN}`
- **Content-Type:** `application/json` (para POST/PUT)

---

## ⚠️ Disclaimers Importantes

1. **No Asesoría Financiera**: La información del AI Advisor es educativa, no constituye asesoría financiera profesional
2. **Riesgo de Inversión**: Las inversiones pueden perder valor. Solo invierte capital que puedas permitirte perder
3. **KYC Requerido**: Funciones de inversión requieren verificación de identidad aprobada
4. **Fees**: Aplican comisiones en transferencias, remesas y trading (consultar documentación de fees)

---

## 📚 Recursos Adicionales

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`
- **Health Check:** `http://localhost:8080/actuator/health`

---

## 🆘 Soporte

**Contacto:**
- Email: contact@mentorly.blog
- Website: https://mentorly.blog/

---

**Versión:** 1.0.0  
**Última Actualización:** 31 de Diciembre, 2025