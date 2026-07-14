# Asistente Tributario Predictivo (SIMULADO) — Prueba de Concepto

> **Proyecto académico** — Curso de **Arquitectura Empresarial, SOA y Microservicios**.
> Prueba de concepto para la app *Emprender SUNAT*: **“Implementación de un Asistente Tributario Predictivo con IA”**.

---

## ⚠️ Advertencia importante (léela primero)

Este proyecto es una **simulación académica**. **NO** utiliza APIs reales de SUNAT, **NO** accede a
sistemas privados de SUNAT y **NO** implementa cálculos tributarios oficiales.

- Todas las reglas, mensajes, scores y recomendaciones están **claramente identificados como simulados**
  y existen únicamente con fines demostrativos.
- El "motor de riesgo" (`SimulatedTaxRiskEngine`) es un conjunto de **heurísticas deterministas**, no
  Machine Learning real.
- **Ninguna** salida de este sistema tiene validez tributaria ni legal.

---

## 1. Objetivo

Demostrar una arquitectura de **2 microservicios independientes** que se comunican realmente por
**REST/JSON**, aplicando buenas prácticas de Spring Boot: capas limpias, validaciones, persistencia
independiente, manejo profesional de errores, documentación OpenAPI y pruebas.

## 2. Arquitectura

```mermaid
flowchart LR
    Client[Postman / App Emprender SUNAT]
    Analysis[Tax Analysis Service :8081]
    Advisory[Tax Advisory Service :8082]
    AnalysisDB[(tax_analysis_db :5433)]
    AdvisoryDB[(tax_advisory_db :5434)]

    Client -->|POST análisis| Analysis
    Client -->|POST advisory| Advisory
    Advisory -->|GET análisis REST/JSON| Analysis
    Analysis --> AnalysisDB
    Advisory --> AdvisoryDB
```

> 📊 **Diagrama de secuencia** del flujo completo (camino feliz + errores 404/503):
> [`docs/diagrama-secuencia.md`](docs/diagrama-secuencia.md).

### Flujo principal

1. El cliente crea un **análisis** en `tax-analysis-service` (:8081) → obtiene `riskScore`, `riskLevel`,
   `explanation` y los problemas detectados (`detectedIssues`).
2. El cliente pide una **asesoría** a `tax-advisory-service` (:8082) enviando solo el `analysisId`.
3. `tax-advisory-service` **consulta por REST** a `tax-analysis-service` para obtener el análisis.
4. Con ese resultado genera una **alerta** (severidad) y **recomendaciones**, y las guarda en su
   propia base de datos.

## 3. Responsabilidad de cada microservicio

| | **tax-analysis-service** (:8081) | **tax-advisory-service** (:8082) |
|---|---|---|
| Rol | Analiza datos tributarios simulados y calcula el riesgo | Genera alertas y recomendaciones preventivas |
| Entidades | `TaxAnalysis`, `DetectedIssue` | `TaxAlert`, `Recommendation` |
| Base de datos | `tax_analysis_db` (:5433) | `tax_advisory_db` (:5434) |
| Comunicación | — | Llama por REST al :8081 mediante `RestClient` |
| Paquete base | `pe.edu.utp.sunat.analysis` | `pe.edu.utp.sunat.advisory` |

## 4. Tecnologías

- **Java 21**, **Spring Boot 3.3.5**, **Maven**
- Spring Web, Spring Validation, Spring Data JPA
- **PostgreSQL** (una base de datos por microservicio)
- **`RestClient`** de Spring para la comunicación entre servicios
- Spring Boot Actuator (`health`, `info`)
- **springdoc-openapi** (Swagger UI)
- **Docker Compose** (solo para las dos bases PostgreSQL)
- JUnit 5 + AssertJ + Mockito
- Sin Lombok (código Java explícito). DTOs con `record`, `BigDecimal` para dinero, `UUID` como id público.

## 5. Estructura del proyecto

```
sunat-tax-assistant-poc/
├── docker-compose.yml          # 2 PostgreSQL independientes
├── README.md
├── tax-analysis-service/       # :8081
│   ├── pom.xml
│   └── src/main/java/pe/edu/utp/sunat/analysis/
│       ├── controller/  service/  domain/  repository/
│       ├── dto/  exception/  config/
└── tax-advisory-service/       # :8082
    ├── pom.xml
    └── src/main/java/pe/edu/utp/sunat/advisory/
        ├── controller/  service/  domain/  repository/
        ├── dto/  client/  exception/  config/
```

---

## 6. Requisitos previos

- **JDK 21** (`java -version` → 21.x)
- **Docker** y **Docker Compose** (para las bases de datos)
- **IntelliJ IDEA** (recomendado) o Maven. Cada servicio incluye **Maven Wrapper** (`mvnw` / `mvnw.cmd`),
  por lo que no es obligatorio tener Maven instalado.

---

## 7. Cómo ejecutar (paso a paso)

### PASO 1 — Levantar las bases de datos PostgreSQL

Desde la raíz `sunat-tax-assistant-poc/`:

```bash
docker compose up -d
```

Esto crea dos contenedores:

| Contenedor | Base | Puerto host | Usuario / contraseña (locales) |
|---|---|---|---|
| `tax_analysis_db` | `tax_analysis_db` | **5433** | `analysis_user` / `analysis_local_pwd` |
| `tax_advisory_db` | `tax_advisory_db` | **5434** | `advisory_user` / `advisory_local_pwd` |

> Las credenciales por defecto son **locales y demostrativas**. Puedes sobreescribirlas con variables de
> entorno o un archivo `.env` (ver `docker-compose.yml`).

### PASO 2 — Ejecutar `tax-analysis-service` (:8081)

En IntelliJ: abre `tax-analysis-service` como proyecto Maven y ejecuta `TaxAnalysisApplication`.

O por consola:

```bash
cd tax-analysis-service
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

### PASO 3 — Ejecutar `tax-advisory-service` (:8082)

```bash
cd tax-advisory-service
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

> La URL del servicio de análisis se toma de `application.yml`
> (`services.tax-analysis.base-url: http://localhost:8081`), **no está hardcodeada** en el código.

### PASO 4 — Verificar Actuator (health)

```
GET http://localhost:8081/actuator/health   ->  {"status":"UP"}
GET http://localhost:8082/actuator/health   ->  {"status":"UP"}
```

### PASO 5 — Swagger UI

```
http://localhost:8081/swagger-ui.html
http://localhost:8082/swagger-ui.html
```

### Colección de Postman (opcional)

En la carpeta `postman/` encontrarás:

- `SUNAT-Tax-Assistant-POC.postman_collection.json` — todas las peticiones (health, análisis,
  advisory, PATCH y casos de error 400/404/503), con **tests** y **encadenamiento automático**:
  al crear un análisis se guarda `{{analysisId}}` y al generar una asesoría se guarda `{{advisoryId}}`.
- `Local.postman_environment.json` — variables para entorno local (`base_analysis`, `base_advisory`, `ruc`).

**Uso:** en Postman → *Import* ambos archivos, selecciona el environment *"SUNAT Tax POC - Local"* y
ejecuta las carpetas en orden (0 → 1 → 2 → 3). Para ver el **503**, detén el `tax-analysis-service`
antes de correr la petición *"503 - Advisory con analysis caido"*.

### Cliente HTTP de IntelliJ (opcional, sin Postman)

En la carpeta `http/` encontrarás:

- `requests.http` — las mismas peticiones, ejecutables con el **HTTP Client** integrado de IntelliJ
  (clic en el ▶ verde junto a cada petición). Incluye tests y guarda `analysisId`/`advisoryId`
  automáticamente en variables globales.
- `http-client.env.json` — entorno `local` con las URLs y el RUC.

**Uso:** abre `http/requests.http`, selecciona el entorno *"local"* (esquina superior derecha) y ejecuta
las peticiones en orden. Para ver el **503**, detén el `tax-analysis-service` antes de la petición *3.4*.

---

## 8. Flujo completo de demostración (para el profesor)

### PASO 5 — Crear un análisis

```
POST http://localhost:8081/api/v1/tax-analyses
Content-Type: application/json
```

```json
{
  "ruc": "20123456789",
  "taxPeriod": "2026-06",
  "monthlySales": 18000.00,
  "monthlyPurchases": 9000.00,
  "declaredIgv": 450.00,
  "issuedInvoices": 85,
  "receivedInvoices": 42
}
```

**Respuesta (201 Created)** — con estos datos el motor simulado clasifica el riesgo como **HIGH**:

```json
{
  "analysisId": "8f3a...-uuid",
  "ruc": "20123456789",
  "taxPeriod": "2026-06",
  "riskScore": 75,
  "riskLevel": "HIGH",
  "status": "COMPLETED",
  "detectedIssues": [
    {
      "code": "SIM-IGV-001",
      "description": "En la lógica simulada de esta prueba de concepto se identificó un IGV declarado notablemente inferior al valor esperado de referencia frente a las ventas registradas.",
      "impact": "HIGH"
    },
    {
      "code": "SIM-MARGIN-002",
      "description": "En la lógica simulada de esta prueba de concepto las ventas son considerablemente mayores que las compras del periodo analizado.",
      "impact": "MEDIUM"
    },
    {
      "code": "SIM-DOC-003",
      "description": "En la lógica simulada de esta prueba de concepto se identificó un número alto de comprobantes emitidos frente a un IGV declarado reducido por comprobante.",
      "impact": "MEDIUM"
    }
  ],
  "explanation": "El nivel de riesgo ALTO fue determinado por indicadores simulados que requieren revisión. Score simulado: 75/100. ...",
  "createdAt": "2026-06-01T10:00:00Z"
}
```

### PASO 6 — Copiar el `analysisId` de la respuesta anterior.

### PASO 7 — Generar la asesoría (esto llama por REST al :8081)

```
POST http://localhost:8082/api/v1/advisories
Content-Type: application/json
```

```json
{
  "analysisId": "8f3a...-uuid"
}
```

**Respuesta (201 Created)**:

```json
{
  "advisoryId": "b1c2...-uuid",
  "analysisId": "8f3a...-uuid",
  "ruc": "20123456789",
  "severity": "CRITICAL",
  "title": "Revisión preventiva recomendada",
  "message": "La lógica simulada de la prueba de concepto identificó un nivel de riesgo alto que requiere revisión antes de continuar. (score simulado: 75/100). ...",
  "recommendations": [
    { "priority": 1, "description": "Revisar los comprobantes registrados para el periodo analizado." },
    { "priority": 2, "description": "Verificar la coherencia entre ventas, compras e IGV declarado." },
    { "priority": 3, "description": "Validar los datos ingresados antes de presentar una declaración." }
  ],
  "status": "PENDING_REVIEW",
  "createdAt": "2026-06-01T10:05:00Z"
}
```

### PASO 8 — Demostración clave

La asesoría fue generada **a partir de una llamada REST real** del `tax-advisory-service` al
`tax-analysis-service`. Para evidenciarlo:

- Detén el `tax-analysis-service` y vuelve a hacer el `POST /api/v1/advisories`: la respuesta será
  **503** con código `ANALYSIS_SERVICE_UNAVAILABLE` (ver más abajo).
- Usa un `analysisId` inexistente: la respuesta será **404** `ANALYSIS_NOT_FOUND`.

---

## 9. Endpoints

### tax-analysis-service (:8081)

| Método | Ruta | Descripción | Éxito |
|---|---|---|---|
| POST | `/api/v1/tax-analyses` | Crea un análisis | 201 |
| GET | `/api/v1/tax-analyses/{analysisId}` | Obtiene un análisis por UUID | 200 |
| GET | `/api/v1/tax-analyses/taxpayer/{ruc}` | Análisis de un RUC (paginado) | 200 |
| GET | `/api/v1/tax-analyses` | Todos los análisis (paginado) | 200 |

### tax-advisory-service (:8082)

| Método | Ruta | Descripción | Éxito |
|---|---|---|---|
| POST | `/api/v1/advisories` | Genera una asesoría (llama al :8081) | 201 |
| GET | `/api/v1/advisories/{advisoryId}` | Obtiene una asesoría por UUID | 200 |
| GET | `/api/v1/advisories/taxpayer/{ruc}` | Asesorías de un RUC (paginado) | 200 |
| GET | `/api/v1/advisories` | Todas las asesorías (paginado) | 200 |
| PATCH | `/api/v1/advisories/{advisoryId}/status` | Cambia el estado (validado) | 200 |

**Ejemplo de PATCH:**

```
PATCH http://localhost:8082/api/v1/advisories/{advisoryId}/status
```
```json
{ "status": "REVIEWED" }
```

---

## 10. Errores esperados (respuestas consistentes)

Ambos servicios usan `@RestControllerAdvice` y **nunca exponen stack traces**.

**Validación (400):**

```json
{
  "timestamp": "2026-07-12T22:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "code": "VALIDATION_ERROR",
  "message": "La solicitud contiene datos inválidos.",
  "details": [
    { "field": "ruc", "message": "El RUC debe contener exactamente 11 dígitos." }
  ],
  "path": "/api/v1/tax-analyses"
}
```

**Servicio de análisis no disponible (503) — devuelto por el advisory:**

```json
{
  "timestamp": "2026-07-12T22:00:00Z",
  "status": 503,
  "error": "Service Unavailable",
  "code": "ANALYSIS_SERVICE_UNAVAILABLE",
  "message": "El servicio de análisis tributario no se encuentra disponible temporalmente.",
  "path": "/api/v1/advisories"
}
```

Otros: **404** (`RESOURCE_NOT_FOUND`, `ANALYSIS_NOT_FOUND`), **500** (`INTERNAL_ERROR`).

---

## 11. Motor de riesgo simulado

`SimulatedTaxRiskEngine` evalúa **varios indicadores independientes** (no un único `if`) y suma un
`riskScore` acotado a **0–100**:

| Código | Indicador simulado |
|---|---|
| `SIM-IGV-001` | IGV declarado muy bajo respecto al valor esperado de referencia frente a las ventas |
| `SIM-MARGIN-002` | Ventas considerablemente mayores que las compras |
| `SIM-DOC-003` | Alto número de comprobantes emitidos con IGV declarado reducido |
| `SIM-DOC-004` | Compras registradas sin comprobantes recibidos |

Clasificación: **0–39 = LOW**, **40–69 = MEDIUM**, **70–100 = HIGH**.

---

## 12. Decisiones de diseño (para sustentar)

- **Base de datos independiente por microservicio:** cada servicio es dueño de sus datos. El advisory
  **nunca** accede a `tax_analysis_db`; obtiene la información **solo por REST**. Esto refuerza el
  **bajo acoplamiento** y la autonomía de cada servicio (principios de microservicios/SOA).
- **Bajo acoplamiento:** los servicios no comparten entidades JPA ni esquema. El advisory mapea la
  respuesta remota a un DTO propio (`TaxAnalysisView`) tolerante a cambios (`@JsonIgnoreProperties`).
- **Comunicación REST/JSON:** vía `RestClient`, con URL y timeouts **externalizados** en `application.yml`.
- **DTOs separados de entidades:** los controladores nunca exponen entidades JPA directamente.
- **Inyección por constructor** en todos los componentes (sin `@Autowired` en campos).
- **Persistencia:** `ddl-auto=update` es aceptable para esta POC. **En producción** deberían usarse
  migraciones con **Flyway** o **Liquibase** (no se incluyen aquí por no ser necesarias para la POC).

---

## 13. Ejecutar las pruebas

```bash
cd tax-analysis-service && ./mvnw test
cd tax-advisory-service && ./mvnw test
```

Cobertura de casos principales:

- **analysis:** riesgo LOW / MEDIUM / HIGH, tope del score y validación de entrada.
- **advisory:** alerta INFO / WARNING / CRITICAL y comportamiento cuando el `tax-analysis-service`
  no responde (propaga 503, no persiste nada).

---

## 14. Detener todo

```bash
docker compose down          # detiene las bases (conserva los datos)
docker compose down -v       # detiene y elimina también los volúmenes
```
"# microservicios-tax-sunat" 
