# FieldErrorDto

`guru.nicks.commons.rest.dto.FieldErrorDto` — module `commons-rest-dto`.

Serializable DTO for a single request-field validation error (per the source Javadoc, a DTO for Spring's `org.springframework.validation.FieldError`). Nest these in `BusinessExceptionDto.fieldErrors` when a request fails validation.

## Overview

- Fields: `fieldName`, optional `errorCode` (e.g. `NotBlank`, `NotNull`), optional `errorMessage`, optional `arguments` (`List<Object>`).
- `@JsonInclude(JsonInclude.Include.NON_EMPTY)` — absent optional fields are omitted from JSON.
- Lombok `@Builder(toBuilder = true)`; implements `Serializable`.

## Quick Start

```java
import guru.nicks.commons.rest.dto.FieldErrorDto;

FieldErrorDto error = FieldErrorDto.builder()
        .fieldName("username")
        .errorCode("NotBlank")
        .errorMessage("Username must not be blank")
        .build();
```

JSON shape (empty optionals dropped by `NON_EMPTY`):

```json
{
  "fieldName": "username",
  "errorCode": "NotBlank",
  "errorMessage": "Username must not be blank"
}
```

## Examples

### Error with arguments

Per the `@Schema` docs, for `errorCode = "Size"` the arguments hold the max. and min. values in this order.

```java
import guru.nicks.commons.rest.dto.FieldErrorDto;

import java.util.List;

FieldErrorDto error = FieldErrorDto.builder()
        .fieldName("username")
        .errorCode("Size")
        .errorMessage("Username must be between 2 and 30 characters")
        .arguments(List.of(30, 2))
        .build();
```

## Notes

- Only `fieldName` is conceptually required; `errorCode`, `errorMessage`, and `arguments` are optional.
- `arguments` is `List<Object>` — values are serialized by Jackson as-is.

## See Also

- [BusinessExceptionDto](BusinessExceptionDto.md) — the error payload carrying a list of these
- [Module README](../../../../../../README.md)
