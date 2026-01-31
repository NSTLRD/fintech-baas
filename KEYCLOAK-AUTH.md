# Guía de Autenticación Keycloak - Fintech Platform

## 🔐 Configuración de Keycloak

### Realm Configurado
- **Realm Name:** `fintech`
- **Keycloak Admin Console:** http://localhost:8080
- **Admin User:** `admin`
- **Admin Password:** `admin`

---

## 👥 Usuarios de Prueba Creados

| Username | Password | Email | Roles | KYC Status | País |
|----------|----------|-------|-------|------------|------|
| `testuser` | `password123` | testuser@fintech.com | USER | APPROVED | US |
| `admin` | `admin123` | admin@fintech.com | USER, ADMIN | APPROVED | US |
| `juan.perez` | `juan123` | juan.perez@example.com | USER | APPROVED | MX |

---

## 🔑 Clients Configurados

### 1. fintech-client (Aplicación Backend)
- **Client ID:** `fintech-client`
- **Client Secret:** `fintech-secret-2025`
- **Access Type:** Confidential
- **Direct Access Grants:** Enabled ✅

### 2. fintech-swagger (Swagger UI)
- **Client ID:** `fintech-swagger`
- **Access Type:** Public
- **Implicit Flow:** Enabled ✅

---

## 🚀 Cómo Obtener un JWT Token

### Método 1: Usando cURL (Recomendado para Testing)

```bash
curl -X POST 'http://localhost:8080/realms/fintech/protocol/openid-connect/token' \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d 'grant_type=password' \
  -d 'client_id=fintech-client' \
  -d 'client_secret=fintech-secret-2025' \
  -d 'username=testuser' \
  -d 'password=password123' \
  -d 'scope=openid profile email'
```

**Respuesta esperada:**
```json
{
  "access_token": "eyJhbGciOiJSUzI1NiIsInR5cCIgOiAiSldUIiwia2lkIiA6ICI...",
  "expires_in": 3600,
  "refresh_expires_in": 1800,
  "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCIgOiAiSldUIiwia2lkIiA6ICI...",
  "token_type": "Bearer",
  "not-before-policy": 0,
  "session_state": "abc123...",
  "scope": "openid profile email"
}
```

### Método 2: Para cada usuario

**Usuario Regular (testuser):**
```bash
curl -X POST 'http://localhost:8080/realms/fintech/protocol/openid-connect/token' \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d 'grant_type=password' \
  -d 'client_id=fintech-client' \
  -d 'client_secret=fintech-secret-2025' \
  -d 'username=testuser' \
  -d 'password=password123'
```

**Usuario Admin:**
```bash
curl -X POST 'http://localhost:8080/realms/fintech/protocol/openid-connect/token' \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d 'grant_type=password' \
  -d 'client_id=fintech-client' \
  -d 'client_secret=fintech-secret-2025' \
  -d 'username=admin' \
  -d 'password=admin123'
```

**Usuario Juan Pérez:**
```bash
curl -X POST 'http://localhost:8080/realms/fintech/protocol/openid-connect/token' \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d 'grant_type=password' \
  -d 'client_id=fintech-client' \
  -d 'client_secret=fintech-secret-2025' \
  -d 'username=juan.perez' \
  -d 'password=juan123'
```

---

## 📝 Método 3: Usando Postman

1. **Crear una nueva request POST:**
   - URL: `http://localhost:8080/realms/fintech/protocol/openid-connect/token`

2. **Headers:**
   ```
   Content-Type: application/x-www-form-urlencoded
   ```

3. **Body (x-www-form-urlencoded):**
   ```
   grant_type: password
   client_id: fintech-client
   client_secret: fintech-secret-2025
   username: testuser
   password: password123
   scope: openid profile email
   ```

4. **Send** → Copiar el `access_token` de la respuesta

---

## 🔄 Renovar Token (Refresh)

Si tu `access_token` expiró, usa el `refresh_token`:

```bash
curl -X POST 'http://localhost:8080/realms/fintech/protocol/openid-connect/token' \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d 'grant_type=refresh_token' \
  -d 'client_id=fintech-client' \
  -d 'client_secret=fintech-secret-2025' \
  -d 'refresh_token=YOUR_REFRESH_TOKEN_HERE'
```

---

## ✅ Verificar Token

Para decodificar y verificar el contenido de tu JWT:

### Opción 1: jwt.io
1. Ve a https://jwt.io
2. Pega tu `access_token` en el campo "Encoded"
3. Verás el payload decodificado con:
   - `sub`: User ID (Keycloak UUID)
   - `preferred_username`: Username
   - `email`: Email del usuario
   - `roles`: Roles asignados
   - `exp`: Fecha de expiración
   - `iss`: Issuer (http://localhost:8080/realms/fintech)

### Opción 2: Usando cURL
```bash
curl -X POST 'http://localhost:8080/realms/fintech/protocol/openid-connect/token/introspect' \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d 'client_id=fintech-client' \
  -d 'client_secret=fintech-secret-2025' \
  -d 'token=YOUR_ACCESS_TOKEN_HERE'
```

---

## 🧪 Probar con la API de Fintech Platform

Una vez que tengas el `access_token`, úsalo en tus peticiones:

```bash
# Ejemplo: Obtener perfil de usuario actual
curl -X GET 'http://localhost:8081/api/v1/users/me' \
  -H 'Authorization: Bearer YOUR_ACCESS_TOKEN_HERE'

# Ejemplo: Crear wallet
curl -X POST 'http://localhost:8081/api/v1/wallet' \
  -H 'Authorization: Bearer YOUR_ACCESS_TOKEN_HERE'

# Ejemplo: Consultar balance
curl -X GET 'http://localhost:8081/api/v1/wallet/balance?walletId=WALLET_UUID' \
  -H 'Authorization: Bearer YOUR_ACCESS_TOKEN_HERE'
```

---

## 🔧 Script PowerShell para Obtener Token Automáticamente

Guarda esto como `get-token.ps1`:

```powershell
# get-token.ps1
param(
    [string]$username = "testuser",
    [string]$password = "password123"
)

$body = @{
    grant_type = "password"
    client_id = "fintech-client"
    client_secret = "fintech-secret-2025"
    username = $username
    password = $password
    scope = "openid profile email"
}

$response = Invoke-RestMethod -Uri "http://localhost:8080/realms/fintech/protocol/openid-connect/token" `
    -Method Post `
    -ContentType "application/x-www-form-urlencoded" `
    -Body $body

Write-Host "Access Token:" -ForegroundColor Green
Write-Host $response.access_token
Write-Host "`nExpires in: $($response.expires_in) seconds" -ForegroundColor Yellow

# Guardar en variable de entorno (opcional)
$env:FINTECH_TOKEN = $response.access_token
Write-Host "`nToken guardado en variable de entorno: `$env:FINTECH_TOKEN" -ForegroundColor Cyan
```

**Uso:**
```powershell
# Usuario por defecto (testuser)
.\get-token.ps1

# Usuario específico
.\get-token.ps1 -username "admin" -password "admin123"

# Usar el token en una petición
curl -X GET 'http://localhost:8081/api/v1/users/me' -H "Authorization: Bearer $env:FINTECH_TOKEN"
```

---

## 🔍 Troubleshooting

### Error: "Invalid user credentials"
- Verifica que el username y password sean correctos
- Asegúrate de que el usuario esté habilitado en Keycloak

### Error: "Client not found"
- Verifica que `client_id` sea `fintech-client`
- Asegúrate de que Keycloak haya importado el realm correctamente

### Error: "Unauthorized client"
- Verifica que el `client_secret` sea `fintech-secret-2025`
- Revisa que "Direct Access Grants" esté habilitado en el client

### Token expira muy rápido
- El token expira en 3600 segundos (1 hora) por defecto
- Usa el `refresh_token` para obtener un nuevo `access_token` sin re-autenticar

---

## 🌐 Acceder a Keycloak Admin Console

1. Abre el navegador en: http://localhost:8080
2. Click en "Administration Console"
3. Login con:
   - Username: `admin`
   - Password: `admin`
4. Selecciona el realm `fintech` (dropdown en la esquina superior izquierda)

Desde aquí puedes:
- Ver y editar usuarios
- Ver tokens activos
- Configurar clients
- Ver eventos de autenticación
- Agregar nuevos usuarios

---

## 📚 Información Adicional

### Endpoints Útiles de Keycloak

| Endpoint | URL |
|----------|-----|
| Token | http://localhost:8080/realms/fintech/protocol/openid-connect/token |
| User Info | http://localhost:8080/realms/fintech/protocol/openid-connect/userinfo |
| JWKS | http://localhost:8080/realms/fintech/protocol/openid-connect/certs |
| OpenID Config | http://localhost:8080/realms/fintech/.well-known/openid-configuration |
| Logout | http://localhost:8080/realms/fintech/protocol/openid-connect/logout |

### Estructura del JWT Token

```json
{
  "exp": 1735680000,
  "iat": 1735676400,
  "jti": "abc-123-def",
  "iss": "http://localhost:8080/realms/fintech",
  "aud": "account",
  "sub": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "typ": "Bearer",
  "azp": "fintech-client",
  "session_state": "session-uuid",
  "acr": "1",
  "realm_access": {
    "roles": ["USER", "ROLE_USER"]
  },
  "scope": "openid profile email",
  "sid": "session-id",
  "email_verified": true,
  "preferred_username": "testuser",
  "email": "testuser@fintech.com"
}
```

---

**Última actualización:** 31 de Diciembre, 2025
