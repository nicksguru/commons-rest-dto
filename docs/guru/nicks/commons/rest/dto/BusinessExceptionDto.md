# BusinessExceptionDto

`guru.nicks.commons.rest.dto.BusinessExceptionDto` — module `commons-rest-dto`.

Standard JSON body for application business errors, returned by REST error handlers. Use it as the uniform error shape: error code, locale-tailored message, request path, per-field errors, timestamp, trace ID, and custom details.

## Overview

- Fields: `errorCode`, `message`, `path`, `fieldErrors` (`List<FieldErrorDto>`), `timestamp` (`Instant`), `traceId`, `details` (`Map<String, Object>`).
- Compact constructor fills `timestamp` with `Instant.now()` when it is not provided.
- `@JsonInclude(JsonInclude.Include.NON_EMPTY)` — `null`/empty fields are omitted from JSON.
- Lombok `@Builder(toBuilder = true)`; implements `Serializable`.
- Annotated with OpenAPI `@Schema` for generated API docs.

## Quick Start

```java
import guru.nicks.commons.rest.dto.BusinessExceptionDto;

BusinessExceptionDto error = BusinessExceptionDto.builder()
        .errorCode("ORDER_NOT_FOUND")
        .message("Order not found")
        .path("/api/v1/orders/42")
        .traceId("7bbdd16b4afee4e354ddb2d10c989db7")
        .build();
// timestamp defaults to Instant.now() - no need to set it
```

Serialized JSON (`NON_EMPTY` drops absent fields):

```json
{
  "errorCode": "ORDER_NOT_FOUND",
  "message": "Order not found",
  "path": "/api/v1/orders/42",
  "timestamp": "2025-01-31T00:00:00Z",
  "traceId": "7bbdd16b4afee4e354ddb2d10c989db7"
}
```

## Examples

### With per-field validation errors

```java
import guru.nicks.commons.rest.dto.BusinessExceptionDto;
import guru.nicks.commons.rest.dto.FieldErrorDto;

import java.util.List;

BusinessExceptionDto error = BusinessExceptionDto.builder()
        .errorCode("VALIDATION_FAILED")
        .message("Request is invalid")
        .fieldErrors(List.of(FieldErrorDto.builder()
                .fieldName("username")
                .errorCode("NotBlank")
                .errorMessage("Username must not be blank")
                .build()))
        .build();
```

### Custom details (e.g. response headers)

Per the `@Schema` docs, `details` holds "error details, such as custom HTTP response headers".

```java
import guru.nicks.commons.rest.dto.BusinessExceptionDto;

import java.util.Map;

BusinessExceptionDto error = BusinessExceptionDto.builder()
        .errorCode("RATE_LIMITED")
        .message("Too many requests")
        .details(Map.of("X-RateLimit-Remaining", 0))
        .build();
```

## Notes

- `timestamp` is auto-filled only when `null` — pass an explicit `Instant` to freeze it (e.g. in tests).
- Because of `@JsonInclude(JsonInclude.Include.NON_EMPTY)`, an empty `fieldErrors` list or empty `details` map is omitted just like a `null` one.
- All components are nullable — build only what the client needs.

## See Also

- [FieldErrorDto](FieldErrorDto.md) — one request-field error, nested via `fieldErrors`
- [AuditDetailsDto](AuditDetailsDto.md) — audit block sharing the `traceId` concept
- [Module README](../../../../../../README.md)
