# AuditDetailsDto

`guru.nicks.commons.rest.dto.AuditDetailsDto` — module `commons-rest-dto`.

Immutable audit block telling who created an entity and who last modified it, each identified by a user ID plus the trace ID of the request. Embed it in your own DTOs when an API response must expose an audit trail.

## Overview

- Two nested `DetailsDto` blocks: `createdBy` and `lastModifiedBy`.
- Each block carries `userId` and `traceId` strings, so an audit entry can be correlated with distributed traces.
- Java `record` with Lombok `@Builder(toBuilder = true)`.
- Implements `Serializable` — per the source Javadoc, this is required for caching.

## Quick Start

```java
import guru.nicks.commons.rest.dto.AuditDetailsDto;

AuditDetailsDto audit = AuditDetailsDto.builder()
        .createdBy(AuditDetailsDto.DetailsDto.builder()
                .userId("42")
                .traceId("7bbdd16b4afee4e354ddb2d10c989db7")
                .build())
        .lastModifiedBy(AuditDetailsDto.DetailsDto.builder()
                .userId("43")
                .traceId("7bbdd16b4afee4e354ddb2d10c989db7")
                .build())
        .build();

String creatorUserId = audit.createdBy().userId(); // "42"
```

JSON shape:

```json
{
  "createdBy": {"userId": "42", "traceId": "7bbdd16b4afee4e354ddb2d10c989db7"},
  "lastModifiedBy": {"userId": "43", "traceId": "7bbdd16b4afee4e354ddb2d10c989db7"}
}
```

## Examples

### Copy and modify with toBuilder()

```java
import guru.nicks.commons.rest.dto.AuditDetailsDto;

AuditDetailsDto updated = audit.toBuilder()
        .lastModifiedBy(AuditDetailsDto.DetailsDto.builder()
                .userId("44")
                .build())
        .build();
```

## Notes

- The source Javadoc states the record "must be `Serializable` for caching" — keep `implements Serializable` when replicating the pattern.
- There is no validation or compact constructor: every field can be `null` when skipped in the builder.
- `DetailsDto` is nested — reference it as `AuditDetailsDto.DetailsDto`.

## See Also

- [BusinessExceptionDto](BusinessExceptionDto.md) — error payload that carries the same `traceId` concept
- [Module README](../../../../../../README.md)
