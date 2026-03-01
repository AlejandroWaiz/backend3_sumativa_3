# Desarrollando Microservicios y Resiliencia en la Nube con Spring Cloud

## Objetivo

Proyecto académico que implementa una arquitectura de microservicios para el procesamiento de datos financieros legacy (CSV), utilizando:

- **Spring Boot 3.3** y **Spring Cloud 2023.0.x**
- **Service Discovery** con Eureka
- **API Gateway** con Spring Cloud Gateway
- **Seguridad OAuth2/JWT** con Keycloak
- **Mensajería asíncrona** con Apache Kafka
- **Tolerancia a fallos** con Resilience4j (CircuitBreaker + Retry)
- **Contenerización** con Docker y Docker Compose

---

## Arquitectura

```
                                    ┌─────────────────┐
                                    │    Keycloak     │
                                    │   (OAuth2/JWT)  │
                                    │   :8080         │
                                    └────────┬────────┘
                                             │ JWT validation
                                             ▼
┌──────────┐    HTTP/REST    ┌───────────────────────────┐
│  Client  │ ───────────────►│      API Gateway          │
│  (curl)  │                 │      :8088                │
└──────────┘                 │  - JWT Resource Server    │
                             │  - Routes to lb://MS-*    │
                             └─────────────┬─────────────┘
                                           │
                    ┌──────────────────────┼──────────────────────┐
                    │                      │                      │
                    ▼                      ▼                      ▼
          ┌─────────────────┐   ┌─────────────────┐   ┌─────────────────┐
          │ ms-movimientos  │   │  ms-intereses   │   │   ms-estados    │
          │ (Kafka Producer)│   │  (CSV Reader)   │   │  (CSV Reader)   │
          └────────┬────────┘   └─────────────────┘   └─────────────────┘
                   │                      ▲                      ▲
                   │ Kafka                │ WebClient            │ WebClient
                   │ movimientos.v1       │ (Resilience4j)       │ (Resilience4j)
                   ▼                      │                      │
          ┌─────────────────┐             │                      │
          │  ms-reportes    │─────────────┴──────────────────────┘
          │ (Kafka Consumer)│
          │ (Read Model)    │
          └─────────────────┘

                             ┌─────────────────┐
                             │  Eureka Server  │
                             │     :8761       │
                             │ (Service Disc.) │
                             └─────────────────┘
```

---

## Estructura del Proyecto

```
├── pom.xml                          # POM padre multi-módulo
├── docker-compose.yml               # Orquestación de contenedores
├── README.md                        # Este archivo
├── data/                            # Datos CSV (copiar desde fin_legacy_data)
│   └── semana_1/
│       ├── movimientos_financieros_diarios.csv
│       ├── intereses_trimestrales.csv
│       └── estados_financieros_anuales.csv
├── infra/
│   └── keycloak/
│       └── realm-export.json        # Configuración del realm Keycloak
├── eureka-server/                   # Service Discovery
├── api-gateway/                     # API Gateway con seguridad JWT
├── ms-movimientos/                  # Microservicio de movimientos + Kafka producer
├── ms-intereses/                    # Microservicio de intereses trimestrales
├── ms-estados/                      # Microservicio de estados financieros
└── ms-reportes/                     # Microservicio de reportes + Kafka consumer + Resilience4j
```

---

## Requisitos Previos

- **Docker** y **Docker Compose** (v2.x recomendado)
- **Git** (para clonar el repositorio de datos)
- (Opcional) **Java 17** y **Maven 3.9+** para desarrollo local

---

## Obtener los Datos CSV

Los datos legacy provienen del repositorio [fin_legacy_data](https://github.com/KariVillagran/fin_legacy_data).

```bash
# Clonar el repositorio de datos
git clone https://github.com/KariVillagran/fin_legacy_data.git

# Copiar la carpeta data al proyecto
cp -r fin_legacy_data/data ./
```

Verifica que exista la estructura:
```
data/
└── semana_1/
    ├── movimientos_financieros_diarios.csv
    ├── intereses_trimestrales.csv
    └── estados_financieros_anuales.csv
```

---

## Levantar Todo el Sistema

```bash
# Construir y levantar todos los servicios
docker-compose up --build

# O en segundo plano
docker-compose up --build -d
```

### Servicios y Puertos

| Servicio         | Puerto Host | Descripción                          |
|------------------|-------------|--------------------------------------|
| Keycloak         | 8080        | Servidor OAuth2/OpenID Connect       |
| Eureka Server    | 8761        | Service Discovery Dashboard          |
| API Gateway      | 8088        | Punto de entrada unificado           |
| Kafka            | (interno)   | Broker de mensajería                 |
| Zookeeper        | (interno)   | Coordinador de Kafka                 |
| ms-movimientos   | (interno)   | Microservicio de movimientos         |
| ms-intereses     | (interno)   | Microservicio de intereses           |
| ms-estados       | (interno)   | Microservicio de estados             |
| ms-reportes      | (interno)   | Microservicio de reportes            |

---

## Obtener Token de Acceso

### Client Credentials (para pruebas automatizadas)

```bash
# Obtener token usando client_credentials
export TOKEN=$(curl -s -X POST "http://localhost:8080/realms/finanzas-abc/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=client_credentials" \
  -d "client_id=finanzas-client" \
  -d "client_secret=finanzas-secret" | jq -r '.access_token')

# Verificar que se obtuvo el token
echo $TOKEN
```

### Password Grant (usuario demo)

```bash
export TOKEN=$(curl -s -X POST "http://localhost:8080/realms/finanzas-abc/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password" \
  -d "client_id=finanzas-client" \
  -d "client_secret=finanzas-secret" \
  -d "username=demo" \
  -d "password=demo" | jq -r '.access_token')
```

---

## Ejemplos de Uso (curl)

### 1. Consultar Movimientos Financieros

```bash
# Listar movimientos (paginado)
curl -s -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8088/api/movimientos?page=0&size=5" | jq

# Filtrar por tipo
curl -s -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8088/api/movimientos?tipo=credito" | jq

# Ver anomalías (montos negativos o cero)
curl -s -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8088/api/movimientos/anomalies" | jq
```

### 2. Crear un Movimiento (publica evento a Kafka)

```bash
curl -s -X POST -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"id": 100, "fecha": "2024-03-01", "monto": 5000, "tipo": "credito"}' \
  "http://localhost:8088/api/movimientos" | jq
```

### 3. Consultar Intereses Trimestrales

```bash
curl -s -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8088/api/intereses?page=0&size=10" | jq

# Ver anomalías (saldo cero, edad fuera de rango)
curl -s -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8088/api/intereses/anomalies" | jq
```

### 4. Consultar Estados Financieros Anuales

```bash
curl -s -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8088/api/estados?page=0&size=10" | jq

# Filtrar por cuenta
curl -s -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8088/api/estados?cuentaId=101" | jq
```

### 5. Consultar Reportes (consume eventos de Kafka)

```bash
# Resumen de movimientos procesados
curl -s -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8088/api/reportes/resumen" | jq

# Resumen enriquecido (llama a ms-intereses y ms-estados con Resilience4j)
curl -s -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8088/api/reportes/resumen?enriquecer=true" | jq

# Últimos movimientos recibidos por Kafka
curl -s -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8088/api/reportes/ultimos?limit=5" | jq
```

---

## Verificar Health de Servicios

```bash
# Eureka Server
curl -s http://localhost:8761/actuator/health | jq

# API Gateway
curl -s http://localhost:8088/actuator/health | jq
```

---

## Ver Logs

```bash
# Todos los servicios
docker-compose logs -f

# Servicio específico
docker-compose logs -f ms-movimientos
docker-compose logs -f ms-reportes
docker-compose logs -f api-gateway

# Ver eventos Kafka procesados
docker-compose logs -f ms-reportes | grep "Recibido evento"

# Ver activación de CircuitBreaker/Retry
docker-compose logs -f ms-reportes | grep -E "(Fallback|resilience4j)"
```

---

## Ejemplo de Salida Esperada

### GET /api/movimientos
```json
[
  {
    "id": 1,
    "fecha": "2024-01-01",
    "monto": 1000,
    "tipo": "debito",
    "anomalous": false
  },
  {
    "id": 2,
    "fecha": "2024-01-02",
    "monto": 1500,
    "tipo": "credito",
    "anomalous": false
  }
]
```

### GET /api/reportes/resumen
```json
{
  "totalMovimientos": 10,
  "conteoPorTipo": {
    "debito": 5,
    "credito": 5
  },
  "sumaPorTipo": {
    "debito": 5700,
    "credito": 12500
  }
}
```

---

## Troubleshooting

### Keycloak tarda en iniciar
Keycloak puede tardar 1-2 minutos en estar listo. Si obtienes errores de conexión, espera y reintenta:

```bash
# Verificar estado de Keycloak
docker-compose logs keycloak | tail -20

# Reintentar obtener token después de esperar
sleep 60 && export TOKEN=$(curl -s -X POST ...)
```

### Recrear contenedores
```bash
# Detener y eliminar contenedores
docker-compose down

# Eliminar volúmenes (resetea Keycloak y datos)
docker-compose down -v

# Reconstruir desde cero
docker-compose up --build --force-recreate
```

### Verificar que los CSV están montados
```bash
docker-compose exec ms-movimientos ls -la /data/semana_1/
```

### Ver registros de Eureka
Accede a http://localhost:8761 para ver los servicios registrados.

---

## Tecnologías Utilizadas

| Tecnología              | Versión     | Propósito                           |
|-------------------------|-------------|-------------------------------------|
| Java                    | 17          | Lenguaje de programación            |
| Spring Boot             | 3.3.2       | Framework base                      |
| Spring Cloud            | 2023.0.3    | Microservicios cloud-native         |
| Spring Cloud Gateway    | -           | API Gateway                         |
| Spring Cloud Netflix    | -           | Eureka Service Discovery            |
| Spring Security OAuth2  | -           | Seguridad JWT Resource Server       |
| Spring Kafka            | -           | Mensajería asíncrona                |
| Resilience4j            | 2.3.0       | Circuit Breaker, Retry              |
| Keycloak                | 23.0        | Identity Provider OAuth2/OIDC       |
| Apache Kafka            | 3.6         | Message Broker                      |
| PostgreSQL              | 15          | Base de datos para Keycloak         |
| Docker                  | -           | Contenerización                     |
| OpenCSV                 | 5.9         | Parsing de archivos CSV             |

---

## Autor

Proyecto desarrollado para la asignatura **Backend 3** - DUOC UC

---

## Licencia

Proyecto académico - Uso educativo
