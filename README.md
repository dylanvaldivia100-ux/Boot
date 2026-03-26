# Bank Microservices — Parte II

## Arquitectura

```
                    ┌──────────────┐
                    │  API Gateway │  :8080
                    │Spring Cloud  │
                    └──────┬───────┘
                           │ Routes + Circuit Breaker (Resilience4j, timeout 2s)
           ┌───────────────┼───────────────┬───────────────┐
           ▼               ▼               ▼               ▼
    ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────────┐
    │  Customer   │ │   Account   │ │   Credit    │ │  Credit Card    │
    │  Service   │ │   Service   │ │   Service   │ │   Service      │
    │   :8081    │ │   :8082    │ │   :8083    │ │    :8084       │
    └──────┬──────┘ └──────┬──────┘ └──────┬──────┘ └────────┬────────┘
           │               │               │                  │
    ┌──────▼──────┐  ┌──────▼──────┐  ┌──────▼──────┐  ┌──────▼──────┐
    │ customer_db │  │ account_db  │  │  credit_db  │  │credit_card  │
    │  (MongoDB)  │  │  (MongoDB)  │  │  (MongoDB)  │  │  _db (Mongo)│
    └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘

    ┌──────────────────┐     ┌───────────────────┐
    │  Config Server   │     │   Eureka Server   │
    │     :8888        │     │      :8761        │
    └──────────────────┘     └───────────────────┘
```

## Nuevas Funcionalidades (Parte II)

| Feature | Detalle |
|---|---|
| **Eureka** | Registro de servicios en http://localhost:8761 |
| **API Gateway** | Punto de entrada único en :8080 con enrutamiento dinámico |
| **Circuit Breaker** | Resilience4j en todos los servicios, timeout 2s |
| **Perfiles VIP** | Cliente personal con saldo promedio diario mínimo + tarjeta de crédito requerida |
| **Perfiles PYME** | Cliente empresarial con cuenta corriente sin comisión + tarjeta de crédito requerida |
| **Comisión por transacción** | Gratuito hasta el límite; comisión configurable por exceso |
| **Monto mínimo apertura** | Configurable por cuenta (puede ser 0) |
| **Transferencias** | Entre cuentas propias y a terceros del mismo banco |
| **Reporte por producto** | Depósitos, retiros, comisiones en intervalo de fechas |
| **Últimos 10 movimientos** | Endpoint para débito (/transactions/last10) y crédito (/card/last10) |
| **JaCoCo** | Reporte de cobertura en target/site/jacoco/index.html |
| **Checkstyle** | Validación de estilo en fase validate |
| **Docker** | Cada servicio con su Dockerfile; docker-compose.yml en raíz |

## Endpoints nuevos (Parte II)

### Account Service (:8082)
| Método | URL | Descripción |
|---|---|---|
| POST | /api/v1/transfers | Transferencia (propia o a tercero) |
| GET | /api/v1/transfers/account/{id} | Historial de transferencias |
| GET | /api/v1/transactions/account/{id}/last10 | Últimos 10 movimientos débito |
| GET | /api/v1/reports/product/{accountId}?start=&end= | Reporte por producto |
| GET | /api/v1/reports/debit/{accountId}/last10 | Últimos 10 movimientos |

### Credit Card Service (:8084)
| Método | URL | Descripción |
|---|---|---|
| GET | /api/v1/credit-card-transactions/card/{id}/last10 | Últimos 10 movimientos tarjeta |

### Customer Service (:8081)
| Método | URL | Descripción |
|---|---|---|
| GET | /api/v1/customers/profile/{profile} | Filtrar por perfil (STANDARD/VIP/PYME) |

## Arranque

### Docker Compose (recomendado)
```bash
# Compilar todos los servicios
mvn clean package -DskipTests

# Levantar todo el stack
docker-compose up -d

# Ver logs
docker-compose logs -f
```

### Manual (orden obligatorio)
1. MongoDB
2. `eureka-server` :8761
3. `config-server` :8888
4. `customer-service` :8081
5. `credit-card-service` :8084
6. `account-service` :8082
7. `credit-service` :8083
8. `api-gateway` :8080

## Tests y Cobertura
```bash
cd <microservicio>
mvn test                    # Ejecutar tests
mvn jacoco:report           # Generar reporte JaCoCo
# Ver en: target/site/jacoco/index.html

mvn checkstyle:check        # Verificar estilo
```

## Dashboards
- Eureka: http://localhost:8761
- API Gateway Actuator: http://localhost:8080/actuator/gateway/routes
- Swagger customer-service: http://localhost:8081/swagger-ui.html
- Swagger account-service: http://localhost:8082/swagger-ui.html
