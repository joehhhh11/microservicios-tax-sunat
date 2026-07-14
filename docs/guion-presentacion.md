# Guion de presentación al profesor (paso a paso)

> Proyecto: **Asistente Tributario Predictivo (SIMULADO)** — Arquitectura Empresarial, SOA y Microservicios.
> Duración estimada: 10–15 min. Todo lo tributario es **simulado**, sin validez oficial.

---

## ⏱️ ANTES de empezar (5 min antes, sin el profesor mirando)

Deja todo listo para no perder tiempo en vivo:

1. **Docker Desktop abierto y en verde** (ícono de la ballena estable).
2. Levanta las bases de datos:
   ```powershell
   cd C:\Users\Joel\Desktop\microservicios\sunat-tax-assistant-poc
   docker compose up -d
   docker compose ps        # ambas deben decir "healthy"
   ```
3. Abre **IntelliJ** con los dos módulos (`tax-analysis-service` y `tax-advisory-service`).
4. Ten abiertas en el navegador (aún sin arrancar servicios):
   - `http://localhost:8081/swagger-ui.html`
   - `http://localhost:8082/swagger-ui.html`
5. Ten abierto el archivo `http/requests.http` en IntelliJ (o Postman importado).

> Si Docker no arranca en tu equipo, ver **Anexo A** (plan B sin Docker).

---

## PARTE 1 — Presentar el problema y el contexto (1 min)

**Qué decir:**
> "Este proyecto es una prueba de concepto de un *Asistente Tributario Predictivo* para la app
> Emprender SUNAT. Está compuesto por **dos microservicios independientes** que se comunican por
> REST. **Aclaro que todas las reglas y datos tributarios son simulados**, con fines académicos; no
> uso APIs reales de SUNAT ni afirmo validez tributaria."

**Qué mostrar:** el `README.md` (sección de advertencia y objetivo).

---

## PARTE 2 — Explicar la arquitectura (2 min)

**Qué mostrar:** el diagrama `docs/img/flujo-completo.png` y el diagrama de arquitectura del README.

**Qué decir (señalando el diagrama):**
> - **tax-analysis-service (:8081):** recibe datos tributarios, calcula un `riskScore` (0–100) y un
>   `riskLevel` (LOW/MEDIUM/HIGH) con un motor de reglas simulado, y lo guarda en su propia base
>   `tax_analysis_db`.
> - **tax-advisory-service (:8082):** recibe un `analysisId`, **consulta por REST** al primer servicio,
>   y con ese resultado genera una **alerta** y **recomendaciones**, que guarda en su base
>   `tax_advisory_db`.
> - **Punto clave de SOA/microservicios:** cada servicio tiene su **propia base de datos** y son
>   **independientes**; el segundo nunca accede a la base del primero, solo se comunican por **REST/JSON**.

---

## PARTE 3 — Mostrar la estructura del proyecto (1 min)

**Qué mostrar en IntelliJ:** el árbol de paquetes de un servicio.

**Qué decir:**
> "Uso arquitectura por capas: `controller` (API REST), `service` (lógica), `domain` (entidades JPA y
> enums), `repository` (acceso a datos), `dto` (records de entrada/salida), `exception` (manejo de
> errores) y `config`. En el advisory hay además un paquete `client` con el cliente REST. Los DTOs
> están separados de las entidades: **nunca expongo entidades JPA directamente**."

---

## PARTE 4 — Arrancar los servicios y verificar salud (1 min)

**Qué hacer:**
1. En IntelliJ ejecuta `TaxAnalysisApplication` (arranca en :8081).
2. Ejecuta `TaxAdvisoryApplication` (arranca en :8082).
3. En el navegador abre:
   - `http://localhost:8081/actuator/health` → `{"status":"UP"}`
   - `http://localhost:8082/actuator/health` → `{"status":"UP"}`

**Qué decir:**
> "Ambos servicios exponen **Spring Boot Actuator**; solo habilité `health` e `info` por seguridad.
> Confirmo que los dos están arriba."

---

## PARTE 5 — Mostrar la documentación Swagger (1 min)

**Qué hacer:** abre `http://localhost:8081/swagger-ui.html` y `http://localhost:8082/swagger-ui.html`.

**Qué decir:**
> "Cada servicio documenta su API con **OpenAPI/Swagger**. Aquí se ven todos los endpoints, sus
> parámetros y los códigos HTTP posibles (201, 200, 400, 404, 503, 500)."

---

## PARTE 6 — DEMO: crear un análisis (2 min) ⭐

**Qué hacer:** ejecuta en `http/requests.http` la petición **1.1 Crear analisis (riesgo HIGH)**
(o desde Swagger `POST /api/v1/tax-analyses`), con este body:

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

**Qué señalar en la respuesta (201):**
> - `riskScore: 75`, `riskLevel: "HIGH"`.
> - La lista `detectedIssues` con códigos `SIM-IGV-001`, `SIM-MARGIN-002`, `SIM-DOC-003`.
> - La `explanation` que aclara que es simulado.

**Qué decir (mostrando `SimulatedTaxRiskEngine.java`):**
> "El riesgo no sale de un solo `if`: el motor evalúa **varios indicadores simulados** —por ejemplo,
> IGV declarado muy bajo frente a las ventas, o ventas mucho mayores que las compras— y cada uno suma
> puntos. El total se acota a 0–100 y se clasifica en LOW/MEDIUM/HIGH. Los nombres y mensajes dejan
> claro que es una **simulación académica**."

> 📌 **Copia el `analysisId` de la respuesta** (si usas `.http`, se guarda solo en una variable).

---

## PARTE 7 — DEMO: generar la asesoría con comunicación REST real (2 min) ⭐⭐

**Qué hacer:** ejecuta la petición **2.1 Generar advisory** con el `analysisId` del paso anterior:

```json
{ "analysisId": "PEGAR_AQUI_EL_UUID" }
```

**Qué señalar en la respuesta (201):**
> - `severity: "CRITICAL"` (porque el análisis era HIGH).
> - La lista `recommendations` con prioridades.
> - `analysisId` es el mismo que devolvió el otro servicio.

**Qué decir (mostrando `TaxAnalysisClient.java`):**
> "Aquí está lo importante: el advisory **no lee la base del otro servicio**. Llama por **HTTP REST**
> al `tax-analysis-service` usando `RestClient`, con la URL y los timeouts configurados en
> `application.yml` (no hardcodeados). Con la respuesta construye la alerta y sus recomendaciones."

---

## PARTE 8 — DEMOSTRAR que la comunicación es REAL: forzar el 503 (2 min) ⭐⭐⭐

Esta es la prueba que convence al profesor de que **sí hay comunicación entre servicios**.

**Qué hacer:**
1. **Detén** el `tax-analysis-service` en IntelliJ (botón rojo ⏹ de esa app).
2. Vuelve a ejecutar la petición **2.1 / o la 3.4** `POST /api/v1/advisories` con el mismo `analysisId`.

**Qué señalar en la respuesta (503):**
```json
{
  "status": 503,
  "code": "ANALYSIS_SERVICE_UNAVAILABLE",
  "message": "El servicio de análisis tributario no se encuentra disponible temporalmente.",
  "path": "/api/v1/advisories"
}
```

**Qué decir:**
> "Al apagar el servicio de análisis, el advisory **ya no puede generar la asesoría** y responde un
> **503 profesional**, sin stack traces. Esto prueba que la asesoría depende de una **llamada REST real**
> al otro microservicio, no de datos locales."

3. **Vuelve a arrancar** el `tax-analysis-service` para el resto de la demo.

---

## PARTE 9 — Mostrar validaciones y manejo de errores (1 min)

**Qué hacer:** ejecuta la petición **3.1** (datos inválidos) `POST /api/v1/tax-analyses`:

```json
{ "ruc": "123", "taxPeriod": "2026-13", "monthlySales": -5, "monthlyPurchases": 9000,
  "declaredIgv": 450, "issuedInvoices": -1, "receivedInvoices": 42 }
```

**Qué señalar en la respuesta (400):** el `code: "VALIDATION_ERROR"` y la lista `details` con el
error por campo (RUC de 11 dígitos, periodo YYYY-MM, no negativos).

**Qué decir:**
> "Uso **Bean Validation**. Los errores se centralizan en un `@RestControllerAdvice` que devuelve un
> formato de error consistente en ambos servicios. También manejo 404 (recurso no encontrado) y 500."

---

## PARTE 10 — Demostrar la independencia de las bases de datos (1 min)

**Qué hacer (opcional, si hay tiempo):** en una terminal:
```powershell
docker exec -it tax_analysis_db psql -U analysis_user -d tax_analysis_db -c "\dt"
docker exec -it tax_advisory_db psql -U advisory_user -d tax_advisory_db -c "\dt"
```

**Qué decir:**
> "Son **dos bases de datos PostgreSQL separadas**, en puertos distintos (5433 y 5434). La base del
> análisis tiene las tablas `tax_analysis` y `detected_issue`; la del advisory tiene `tax_alert` y
> `recommendation`. Cada servicio solo conoce las credenciales de **su** base. Esto es **bajo
> acoplamiento**: puedo desplegar, escalar o cambiar cada servicio por separado."

---

## PARTE 11 — Mostrar las pruebas automatizadas (1 min)

**Qué hacer:** en IntelliJ, clic derecho sobre `src/test` → *Run Tests* (o `mvnw test`).

**Qué decir:**
> "Incluí pruebas con **JUnit 5**: en el análisis, casos de riesgo LOW/MEDIUM/HIGH y validación; en el
> advisory, la generación de alertas INFO/WARNING/CRITICAL y el caso en que el servicio de análisis
> **no responde**. Son 11 pruebas y todas pasan."

---

## CIERRE — Puntos clave para la defensa (30 s)

Resume marcando con los dedos:
> 1. **Dos microservicios independientes** Spring Boot (:8081 y :8082).
> 2. **Base de datos propia** por servicio.
> 3. **Comunicación REST/JSON real** entre ellos (demostrada con el 503).
> 4. **Validaciones, persistencia y manejo profesional de errores**.
> 5. **Swagger, Actuator y pruebas**.
> 6. Todo **claramente identificado como simulado**.

---

## ❓ Posibles preguntas del profesor (y respuestas)

- **¿Por qué dos bases de datos?**
  > "Para respetar el principio de que cada microservicio es dueño de sus datos (bajo acoplamiento).
  > Si compartieran base, estarían acoplados y no serían realmente independientes."

- **¿Cómo se comunican sin compartir base?**
  > "El advisory llama por HTTP REST al análisis (`RestClient`), obtiene un JSON y lo mapea a un DTO
  > propio. Nunca toca la base del otro."

- **¿Por qué no usaste Kafka / Eureka / Gateway?**
  > "No son necesarios para esta POC; el requerimiento pedía algo profesional pero sin
  > sobreingeniería. La comunicación síncrona por REST es suficiente para este caso."

- **¿Es IA real / Machine Learning?**
  > "No. Es un **motor de reglas determinista** claramente etiquetado como simulación académica. No
  > uso ML real ni datos oficiales de SUNAT."

- **¿Qué harías en producción?**
  > "Usaría migraciones con Flyway/Liquibase en vez de `ddl-auto=update`, y agregaría seguridad
  > (por ejemplo JWT) y observabilidad. Lo dejé documentado en el README."

---

## Anexo A — Plan B si Docker no arranca

Si Docker Desktop no inicia el día de la demo, puedes ejecutar los servicios con una base **H2 en
memoria** (solo para la demostración), pasando estos argumentos al ejecutar cada app:

```
--spring.datasource.url=jdbc:h2:mem:analysisdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1
--spring.datasource.driver-class-name=org.h2.Driver
--spring.datasource.username=sa
--spring.datasource.password=
--spring.jpa.hibernate.ddl-auto=create-drop
```

(En IntelliJ: *Run > Edit Configurations > Program arguments*.) El flujo REST funciona igual.
Aclara al profesor que la configuración real del proyecto es **PostgreSQL** y que H2 es solo un
respaldo para la demo.

> Nota: la Parte 10 (inspeccionar las bases con `psql`) no aplica en el plan B.
```
