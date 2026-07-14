# Diagrama de secuencia — Flujo completo (SIMULADO)

> Prueba de concepto académica. Reglas y datos **simulados**, sin validez tributaria oficial.
> Los diagramas usan Mermaid; se renderizan en GitHub, IntelliJ (plugin Mermaid) y VS Code.
>
> 🖼️ **Versión en imagen (PNG)** — listas para pegar en el informe o diapositivas:
> [`img/flujo-completo.png`](img/flujo-completo.png) y [`img/rutas-error.png`](img/rutas-error.png).
> Los fuentes `.mmd` están junto a los PNG por si quieres regenerarlos.

## 1. Flujo completo de extremo a extremo (camino feliz)

Crear análisis (:8081) → generar asesoría (:8082), que **consulta por REST** al servicio de análisis.

```mermaid
sequenceDiagram
    autonumber
    actor Cliente as Cliente (Postman / IntelliJ / App)
    participant AnaAPI as tax-analysis-service :8081
    participant Engine as SimulatedTaxRiskEngine
    participant AnaDB as tax_analysis_db
    participant AdvAPI as tax-advisory-service :8082
    participant Client as TaxAnalysisClient (RestClient)
    participant Factory as AdvisoryFactory
    participant AdvDB as tax_advisory_db

    Note over Cliente,AnaDB: PASO A — Crear el análisis tributario simulado

    Cliente->>AnaAPI: POST /api/v1/tax-analyses<br/>{ ruc, taxPeriod, ventas, compras, igv, comprobantes }
    activate AnaAPI
    AnaAPI->>AnaAPI: Bean Validation (RUC 11 dígitos, periodo, no negativos)
    AnaAPI->>Engine: evaluate(ventas, compras, igv, emitidos, recibidos)
    activate Engine
    Engine->>Engine: Evalúa indicadores simulados<br/>(SIM-IGV-001, SIM-MARGIN-002, SIM-DOC-003/004)
    Engine-->>AnaAPI: RiskAssessment { score 0-100, riskLevel, issues, explicación }
    deactivate Engine
    AnaAPI->>AnaDB: INSERT TaxAnalysis + DetectedIssue
    AnaDB-->>AnaAPI: OK (publicId UUID)
    AnaAPI-->>Cliente: 201 Created<br/>{ analysisId, riskScore, riskLevel, detectedIssues, explanation }
    deactivate AnaAPI

    Note over Cliente,AdvDB: PASO B — Generar la asesoría (llamada REST real entre microservicios)

    Cliente->>AdvAPI: POST /api/v1/advisories<br/>{ analysisId }
    activate AdvAPI
    AdvAPI->>AdvAPI: Bean Validation (analysisId no nulo)
    AdvAPI->>Client: fetchAnalysis(analysisId)
    activate Client
    Client->>AnaAPI: GET /api/v1/tax-analyses/{analysisId}<br/>(HTTP REST/JSON, timeouts configurados)
    activate AnaAPI
    AnaAPI->>AnaDB: SELECT por publicId
    AnaDB-->>AnaAPI: TaxAnalysis
    AnaAPI-->>Client: 200 OK { analysisId, riskScore, riskLevel, ... }
    deactivate AnaAPI
    Client-->>AdvAPI: TaxAnalysisView
    deactivate Client
    AdvAPI->>Factory: buildAlert(analysisView)
    activate Factory
    Factory->>Factory: Mapea riskLevel → severity<br/>(HIGH→CRITICAL, MEDIUM→WARNING, LOW→INFO)<br/>+ genera recomendaciones
    Factory-->>AdvAPI: TaxAlert + Recommendations
    deactivate Factory
    AdvAPI->>AdvDB: INSERT TaxAlert + Recommendation
    AdvDB-->>AdvAPI: OK (publicId UUID)
    AdvAPI-->>Cliente: 201 Created<br/>{ advisoryId, severity, title, message, recommendations, status }
    deactivate AdvAPI
```

## 2. Rutas de error en la comunicación entre microservicios

Qué ocurre en `POST /api/v1/advisories` según el estado del servicio de análisis.

```mermaid
sequenceDiagram
    autonumber
    actor Cliente
    participant AdvAPI as tax-advisory-service :8082
    participant Client as TaxAnalysisClient
    participant AnaAPI as tax-analysis-service :8081

    Cliente->>AdvAPI: POST /api/v1/advisories { analysisId }
    activate AdvAPI
    AdvAPI->>Client: fetchAnalysis(analysisId)
    activate Client
    Client->>AnaAPI: GET /api/v1/tax-analyses/{analysisId}

    alt 200 OK — el análisis existe
        AnaAPI-->>Client: 200 { análisis }
        Client-->>AdvAPI: TaxAnalysisView
        AdvAPI-->>Cliente: 201 Created { asesoría }
    else 404 — el análisis no existe
        AnaAPI-->>Client: 404 Not Found
        Client-->>AdvAPI: throw AnalysisNotFoundException
        AdvAPI-->>Cliente: 404 { code: "ANALYSIS_NOT_FOUND" }
    else Servicio caído / timeout / 5xx
        AnaAPI--x Client: sin respuesta (conexión rechazada o timeout)
        Client-->>AdvAPI: throw AnalysisServiceUnavailableException
        AdvAPI-->>Cliente: 503 { code: "ANALYSIS_SERVICE_UNAVAILABLE" }
    end
    deactivate Client
    deactivate AdvAPI
```

## 3. Notas de diseño reflejadas en el diagrama

- **Bajo acoplamiento:** el `tax-advisory-service` nunca toca `tax_analysis_db`; obtiene los datos
  **solo por REST** (paso B). Cada servicio es dueño de su base de datos.
- **URL externalizada:** el `TaxAnalysisClient` usa `RestClient` con la `base-url` y los timeouts
  definidos en `application.yml` (`services.tax-analysis.*`), no hardcodeados.
- **Manejo profesional de errores:** los fallos de comunicación se traducen a `404`/`503` con un
  cuerpo consistente (`ApiError`), sin exponer stack traces.
