# PageDto

`guru.nicks.commons.rest.dto.PageDto` — module `commons-rest-dto`.

Paginated REST payload: a `data` list plus a `metadata` block (offset, first/last flags, item counts). It wraps Spring Data's `org.springframework.data.domain.Page` for JSON responses and is itself a `Streamable<T>` over `data`, so plain Java iteration works without unwrapping.

## Overview

- Fields: `metadata` (`MetadataDto`) and `data` (`List<T>`).
- `PageDto.of(Page, Function)` maps a source `Page` (e.g. of JPA entities) item by item into a `PageDto`.
- Implements `Streamable<T>`: `iterator()`, `forEach(...)`, and `stream()` are bound to `data()` (null-safe).
- Empty page handling: `of(null, mapper)` or a zero-size page yields empty `data` and zeroed metadata with `firstPage = lastPage = true`.
- Lombok `@Builder(toBuilder = true)`; implements `Serializable`.
- `@JsonIgnoreProperties("empty")` hides the pseudo-property inherited from `Streamable`.

## Quick Start

```java
import guru.nicks.commons.rest.dto.PageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

Page<String> source = new PageImpl<>(List.of("alpha", "beta"), PageRequest.of(0, 10), 2);

PageDto<String> page = PageDto.of(source, String::toUpperCase);
// page.metadata().offset() == 0, page.data() == [ALPHA, BETA]
```

JSON shape:

```json
{
  "metadata": {
    "offset": 0,
    "firstPage": true,
    "lastPage": true,
    "pageItems": 2,
    "totalItems": 2,
    "totalPages": 1
  },
  "data": ["ALPHA", "BETA"]
}
```

## Examples

### Build manually (without a source Page)

```java
import guru.nicks.commons.rest.dto.PageDto;

import java.util.List;

PageDto<String> page = PageDto.<String>builder()
        .metadata(PageDto.MetadataDto.builder()
                .offset(0)
                .firstPage(true)
                .lastPage(true)
                .pageItems(2)
                .totalItems(2L)
                .totalPages(1)
                .build())
        .data(List.of("alpha", "beta"))
        .build();
```

### Iterate the payload without unwrapping

`PageDto` is a `Streamable<T>` over `data()` — `iterator()`, `forEach(...)`, and `stream()` read the payload directly:

```java
import guru.nicks.commons.rest.dto.PageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.function.Function;

Page<String> source = new PageImpl<>(List.of("alpha", "beta"), PageRequest.of(0, 10), 2);
PageDto<String> page = PageDto.of(source, Function.identity());

List<String> lowerCased = page.stream()
        .map(String::toLowerCase)
        .toList();
// -> [alpha, beta]
```

## Notes

- `MetadataDto.offset` is the page offset starting from 0 (per `@Schema`: "Page offset (not number), starts from 0"); `PageDto.of` fills it from `Page.getNumber()`.
- In `PageDto.of`, `pageItems` comes from `Page.getNumberOfElements()`, `totalItems` from `Page.getTotalElements()` (a `long`, exposed as `Long`), `totalPages` from `Page.getTotalPages()`.
- `@JsonIgnoreProperties("empty")` is required because `Streamable.isEmpty()` would otherwise leak an `"empty"` field into the JSON.
- `PageDto.of(null, mapper)` and a page with `getSize() == 0` produce: empty `data`, `offset = 0`, `firstPage = true`, `lastPage = true`, `pageItems = 0`, `totalItems = 0`, `totalPages = 0`.
- `MetadataDto` fields are wrapper types (`Integer`, `Boolean`, `Long`) — they can be `null` when building the DTO manually.

## See Also

- [PageDtoRules](../rule/PageDtoRules.md) — base class exposing `toPageDto(Page)` for your rules layer
- [PageDtoStrategyRules](../rule/PageDtoStrategyRules.md) — the same, strategy-aware
- [Module README](../../../../../../README.md)
