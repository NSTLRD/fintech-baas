# Environment Variables Setup Guide

Este proyecto utiliza variables de entorno para configurar servicios externos y credenciales sensibles.

## Configuración Rápida

1. **Copia el archivo de ejemplo:**
   ```bash
   cp .env.example .env
   ```

2. **Edita el archivo `.env`** con tus credenciales reales:
   ```bash
   nano .env  # o usa tu editor favorito
   ```

3. **Obtén tus API Keys:**

### 🔑 Tatum API (Blockchain & Crypto)
- **Registro:** https://dashboard.tatum.io/
- **Documentación:** https://docs.tatum.io/
- **Variables:**
  ```env
  TATUM_API_KEY=tu-api-key-real
  TATUM_BASE_URL=https://api.tatum.io
  TATUM_TESTNET=true  # Cambiar a false para producción
  ```

### 📈 Alpaca API (Stock Trading)
- **Registro:** https://alpaca.markets/
- **Dashboard:** https://app.alpaca.markets/
- **Documentación:** https://alpaca.markets/docs/
- **Variables:**
  ```env
  ALPACA_API_KEY=tu-alpaca-key
  ALPACA_API_SECRET=tu-alpaca-secret
  ALPACA_BASE_URL=https://paper-api.alpaca.markets  # Paper trading
  ALPACA_PAPER=true  # Cambiar a false para producción
  ```
  > **Nota:** Para producción usar `https://api.alpaca.markets`

### 💸 Felix Pago API (Remittances)
- **Contacto:** Contacta a Felix Pago para obtener credenciales
- **Documentación:** https://docs.felixpago.com/
- **Variables:**
  ```env
  FELIX_PAGO_API_KEY=tu-felix-api-key
  FELIX_PAGO_BASE_URL=https://api.felixpago.com
  FELIX_PAGO_WEBHOOK_SECRET=tu-webhook-secret
  ```

## Variables por Defecto

Las siguientes variables ya están configuradas para desarrollo local:

### Database (PostgreSQL)
```env
DATABASE_URL=jdbc:postgresql://postgres:5432/fintech
DATABASE_USERNAME=myuser
DATABASE_PASSWORD=secret
```

### Keycloak (Authentication)
```env
KEYCLOAK_ISSUER_URI=http://localhost:8080/realms/fintech
KEYCLOAK_JWK_SET_URI=http://keycloak:8080/realms/fintech/protocol/openid-connect/certs
KEYCLOAK_SERVER_URL=http://keycloak:8080
KEYCLOAK_REALM=fintech
KEYCLOAK_ADMIN_USERNAME=admin
KEYCLOAK_ADMIN_PASSWORD=admin
KEYCLOAK_ADMIN_CLIENT_ID=admin-cli
```

## Uso con Docker Compose

Docker Compose lee automáticamente el archivo `.env`:

```bash
# Levantar servicios
docker-compose up -d

# Reconstruir con nuevas variables
docker-compose up --build -d

# Ver variables cargadas
docker-compose config
```

## Seguridad

⚠️ **IMPORTANTE:**
- El archivo `.env` está en `.gitignore` y **NO se debe subir** al repositorio
- Usa `.env.example` como plantilla para compartir con el equipo
- En producción, usa secretos de tu proveedor cloud (AWS Secrets Manager, Azure Key Vault, etc.)
- Rota las API keys regularmente
- Nunca compartas tus credenciales en chat, email o código

## Ambientes

Para diferentes ambientes, puedes crear archivos específicos:

```bash
.env              # Desarrollo local
.env.staging      # Staging
.env.production   # Producción (nunca en git!)
```

Y especificar cuál usar:

```bash
docker-compose --env-file .env.staging up -d
```

## Verificación

Para verificar que las variables están correctamente cargadas:

```bash
# Ver configuración de Docker Compose
docker-compose config

# Ver variables dentro del contenedor
docker-compose exec fintech-app env | grep TATUM
docker-compose exec fintech-app env | grep ALPACA
docker-compose exec fintech-app env | grep FELIX
```

## Troubleshooting

### Error: "variable not set"
- Verifica que el archivo `.env` existe en la raíz del proyecto
- Asegúrate de que las variables están en formato `KEY=value` sin espacios extras
- Reinicia Docker Compose: `docker-compose down && docker-compose up -d`

### API Key inválida
- Verifica que copiaste la key completa sin espacios
- Confirma que la key está activa en el dashboard del proveedor
- Revisa los límites de uso (rate limits)

### Variables no se actualizan
- Reconstruye los contenedores: `docker-compose up --build -d`
- Limpia la cache: `docker-compose down -v && docker-compose up --build -d`
