# DtoRules

`guru.nicks.commons.rest.rule.DtoRules` — module `commons-rest-dto`.

Abstract base class that pairs access control (inherits `AccessRules`) with source-to-DTO mapping. Implement `ifExistsAndAccessible(...)` and `getDtoMapper()` and you get one-liners such as `getDtoIfExistsAndAccessible(id)` for your REST layer.

## Overview

- `getDtoMapper()` — abstract: return the `Function<T, DTO>` used for mapping.
- `toDto(T source)` — maps via `getDtoMapper().apply(source)`.
- `getDtoIfExistsAndAccessible(ID id)` — fetches via `ifExistsAndAccessible(id, this::toDto)`, i.e. loads and maps in one call.
- Inherits the `AccessRules` contract: missing and inaccessible objects raise the same 'Not Found' exception.
- Generics: `<T>` managed type, `<ID>` ID type, `<DTO>` DTO type.
- All methods are `protected` to avoid exposing them in controllers inadvertently (per the Javadoc).

## Quick Start

```java
import guru.nicks.commons.rest.rule.DtoRules;

import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.function.Function;

public class OrderRules extends DtoRules<Order, UUID, OrderDto> {

    private final OrderRepository orderRepository;

    public OrderRules(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    protected Function<Order, OrderDto> getDtoMapper() {
        return order -> OrderDto.builder()
                .id(order.getId())
                .total(order.getTotal())
                .build();
    }

    @Override
    protected <R> R ifExistsAndAccessible(UUID id, Function<? super Order, R> mapper) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Order not found: " + id));
        // access check: throw the SAME 'Not Found' exception on denial
        return mapper.apply(order);
    }
}
```

`Order`, `OrderRepository`, and `OrderDto` stand for your application types.

## Examples

### Fetch-and-map by ID

```java
import java.util.UUID;

public class OrderRules extends DtoRules<Order, UUID, OrderDto> {

    // ... as in Quick Start ...

    public OrderDto getOrder(UUID id) {
        return getDtoIfExistsAndAccessible(id);
    }
}
```

### Map an object already in hand

```java
import guru.nicks.commons.rest.rule.DtoRules;

public class OrderRules extends DtoRules<Order, UUID, OrderDto> {

    // ... as in Quick Start ...

    public OrderDto toOrderDto(Order order) {
        return toDto(order);
    }
}
```

## Notes

- `getDtoMapper()` is invoked on every mapping call — return a fresh/composed mapper each time if it depends on request context.
- `toDto` keeps a local variable before returning, noted in the source as a debugging convenience.
- For pagination, extend [PageDtoRules](PageDtoRules.md) instead — it adds `Page` to `PageDto` mapping on top of this class.

## See Also

- [AccessRules](AccessRules.md) — the access-control parent
- [PageDtoRules](PageDtoRules.md) — adds page mapping
- [DtoRulesDelegator](DtoRulesDelegator.md) — wraps another `DtoRules` instance
- [PageDto](../dto/PageDto.md) — the paginated payload used by `PageDtoRules`
- [Module README](../../../../../../README.md)
