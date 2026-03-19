# Pricing Service

## Índice

- [Objetivo](#objetivo)
- [Tecnologías usadas](#tecnologías-usadas)
- [Arquitectura](#arquitectura)
- [Endpoint](#endpoint)
- [Swagger / OpenAPI](#swagger--openapi)
- [Regla de negocio principal](#regla-de-negocio-principal)
- [Decisión de diseño: desempate determinista](#decisión-de-diseño-desempate-determinista)
- [Persistencia](#persistencia)
- [Validación y errores](#validación-y-errores)
- [Testing](#testing)
- [Casos de integración cubiertos](#casos-de-integración-cubiertos)
- [Decisiones principales](#decisiones-principales)
- [Cómo ejecutar la aplicación](#cómo-ejecutar-la-aplicación)
- [Cómo ejecutar tests](#cómo-ejecutar-tests)
- [Code Coverage](#code-coverage)

---

## Objetivo

Servicio Spring Boot para resolver la **tarifa aplicable** de un producto en función de:

- `applicationDate`
- `productId`
- `brandId`

El objetivo es devolver **un único resultado** con la tarifa que corresponde aplicar en ese instante.

La respuesta incluye:

- `productId`
- `brandId`
- `rateId`
- `startDate`
- `endDate`
- `price`:
  - `amount`
  - `currency`

---

## Tecnologías usadas

- Java 21
- Spring Boot 3
- Spring Web
- Spring Data JPA
- H2 in-memory database
- OpenAPI contract-first
- Swagger UI integrado
- MapStruct
- JUnit 5
- Mockito
- MockMvc

---

## Arquitectura

La solución sigue una **Arquitectura Hexagonal**, separando responsabilidades entre dominio, aplicación e infraestructura.

### Módulos

- `pricing-api`  
  Contiene el contrato OpenAPI y los DTOs generados.

- `pricing-domain`  
  Contiene el modelo de dominio, excepciones y puertos.

- `pricing-application`  
  Contiene los casos de uso.

- `pricing-infrastructure`  
  Contiene adapters de entrada y salida, persistencia JPA, mappers y configuración técnica.

- `pricing-boot`  
  Módulo de arranque de la aplicación.

---

## Endpoint

### GET `/prices`

Parámetros requeridos:

- `applicationDate`
- `productId`
- `brandId`

### Ejemplo

```http
GET /prices?applicationDate=2020-06-14T10:00:00Z&productId=35455&brandId=1
```

```json
{
  "productId": 35455,
  "brandId": 1,
  "rateId": 1,
  "startDate": "2020-06-14T00:00:00Z",
  "endDate": "2020-12-31T23:59:59Z",
  "price": {
    "amount": 35.50,
    "currency": "EUR"
  }
}
```

---

## Swagger / OpenAPI

El servicio incluye **Swagger UI** integrado para explorar y probar la API de forma interactiva.

### Acceso

Una vez levantada la aplicación:

```text
http://localhost:8080/swagger-ui.html
```

o:

```text
http://localhost:8080/swagger-ui/index.html
```

### Características

- Visualización del contrato OpenAPI
- Ejecución de endpoints en tiempo real
- Validación automática de parámetros
- Ideal para testing manual y demos

---

## Regla de negocio principal

Una tarifa es aplicable cuando:

- el `productId` coincide
- el `brandId` coincide
- la `applicationDate` está dentro del rango `[startDate, endDate]`

Si existe más de una tarifa aplicable al mismo tiempo, debe devolverse la de **mayor prioridad**.

---

## Decisión de diseño: desempate determinista

El enunciado indica que, si varias tarifas coinciden, debe aplicarse la de mayor prioridad. Sin embargo, no especifica qué hacer si dos tarifas válidas tienen la **misma prioridad**.

Para garantizar un comportamiento **determinista y consistente**, la solución aplica un criterio adicional de desempate:

1. `priority` (mayor valor primero)
2. `startDate` (más reciente primero)

Es decir, ante empate de prioridad, se selecciona la tarifa con la **fecha de inicio más reciente**.

Este enfoque:

- evita depender del orden de la base de datos
- garantiza resultados reproducibles
- permite resolver la selección en **O(n)** mediante un único recorrido (sin necesidad de ordenar la colección)

> La selección se implementa mediante una operación `max` basada en un comparador sobre el conjunto de candidatos.

Es decir, ante empate de prioridad, se elige la tarifa con la **fecha de inicio más reciente**.

### Motivo de esta decisión

- garantiza comportamiento determinista
- evita depender del orden de la base de datos
- tiene sentido de negocio (la tarifa más reciente prevalece)

---

## Persistencia

La aplicación utiliza H2 en memoria y carga automáticamente los datos de ejemplo al arrancar.

La consulta a base de datos filtra por:

- producto
- cadena
- rango de fechas

La selección final de la tarifa se resuelve en código para mantener la lógica de negocio fuera de la infraestructura.

---

## Validación y errores

La API contempla los siguientes casos:

- `400 Bad Request`
  - parámetros obligatorios ausentes
  - formato inválido de fecha
  - errores de validación

- `404 Not Found`
  - no existe tarifa aplicable

- `500 Internal Server Error`
  - errores inesperados

La gestión se realiza mediante `ControllerAdvice`.

---

## Testing

### Unit tests

Casos de uso y adapters aislados con Mockito.

### Repository tests

Validación de queries JPA contra H2.

### Integration tests

Validación end-to-end:

- endpoint REST
- validación
- caso de uso
- persistencia
- base de datos

---

## Casos de integración cubiertos

- petición a las 10:00 del día 14
- petición a las 16:00 del día 14
- petición a las 21:00 del día 14
- petición a las 10:00 del día 15
- petición a las 21:00 del día 16

Para:

- `productId = 35455`
- `brandId = 1`

---

## Decisiones principales

### Arquitectura hexagonal
Separación clara entre dominio y tecnología.

### Contract-first
El API se define antes de implementarlo.

### Selección en código
La lógica de negocio no depende de la base de datos.

### Desempate determinista
Se evita comportamiento no predecible.

### H2 en memoria
Facilita ejecución y testing sin dependencias externas.

---

## Cómo ejecutar la aplicación

### Ejecución estándar

```bash
mvn clean install
mvn -pl pricing-boot spring-boot:run
```

---

### Ejecución en puerto personalizado

La aplicación permite configurar el puerto mediante variable de entorno:

```yaml
server:
  port: ${SERVER_PORT:8080}
```

#### PowerShell (Windows)

```powershell
$env:SERVER_PORT=8082
mvn -pl pricing-boot spring-boot:run
```

#### Linux / macOS

```bash
SERVER_PORT=8082 mvn -pl pricing-boot spring-boot:run
```

---

### Ejecución multi-nodo (demo)

Permite levantar varias instancias del servicio en distintos puertos:

```powershell
$env:SERVER_PORT=8081; mvn -pl pricing-boot spring-boot:run
$env:SERVER_PORT=8082; mvn -pl pricing-boot spring-boot:run
$env:SERVER_PORT=8083; mvn -pl pricing-boot spring-boot:run
```

Esto es útil para:

- pruebas de resiliencia
- simulación de múltiples nodos
- demos de arquitectura distribuida

---

## Cómo ejecutar tests

```bash
mvn test
```

---

## Code Coverage

La cobertura se mide con JaCoCo.

Se centra en:

- `pricing-application`
- `pricing-infrastructure`

El módulo `pricing-boot` se excluye al no contener lógica de negocio.

Los tests de integración validan el sistema completo, pero la cobertura se atribuye a los módulos donde reside la lógica.

Para generar el informe:

```bash
mvn clean verify
```

Reporte:

```text
pricing-jacoco/target/site/jacoco-aggregate/index.html
```