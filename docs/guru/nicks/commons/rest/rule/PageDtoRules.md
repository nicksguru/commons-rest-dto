# PageDtoRules

`guru.nicks.commons.rest.rule.PageDtoRules` — module `commons-rest-dto`.

Abstract base class extending `DtoRules` with `Page` to `PageDto` mapping. Implement `getPageDtoMapper()` (typically a one-liner wrapping `PageDto.of(page, this::toDto)`) and expose `toPageDto(page)` to the rest of your layer.

## Overview

- `getPageDtoMapper()` — abstract: `Function<Page<T>, PageDto<DTO>>`.
- `toPageDto(Page<T> page)` — maps via `getPageDtoMapper().apply(page)`.
- Inherits single-item mapping (`toDto`, `getDtoIfExistsAndAccessible`) and the access contract from `DtoRules` / `AccessRules`.
- Generics: `<T>` managed type, `<ID>` ID type, `<DTO>` DTO type.
- All methods are `protected` to avoid exposing them in controllers inadvertently (per the Javadoc).

## Quick Start

```java
import guru.nicks.commons.rest.dto.PageDto;
import guru.nicks.commons.rest.rule.PageDtoRules;
import org.springframework.data.domain.Page;

import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.function.Function;

public class OrderRules extends PageDtoRules<Order, UUID, OrderDto> {

    private final OrderRepository orderRepository;

    public OrderRules(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    protected <R> R ifExistsAndAccessible(UUID id, Function<? super Order, R> mapper) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Order not found: " + id));
        // access check: throw the SAME 'Not Found' exception on denial
        return mapper.apply(order);
    }

    @Override
    protected Function<Order, OrderDto> getDtoMapper() {
        return order -> OrderDto.builder()
                .id(order.getId())
                .total(order.getTotal())
                .build();
    }

    @Override
    protected Function<Page<Order>, PageDto<OrderDto>> getPageDtoMapper() {
        return page -> PageDto.of(page, this::toDto);
    }
}
```

## Examples

### Serve a page from a repository

```java
import guru.nicks.commons.rest.dto.PageDto;
import org.springframework.data.domain.Pageable;

public class OrderRules extends PageDtoRules<Order, UUID, OrderDto> {

    // ... as in Quick Start ...

    public PageDto<OrderDto> getOrderPage(Pageable pageable) {
        return toPageDto(orderRepository.findAll(pageable));
    }
}
```

## Notes

- `PageDto.of` handles `null` pages and zero-size pages by producing an empty page DTO: all counters zero, `firstPage = lastPage = true`.
- `getPageDtoMapper()` is invoked per mapping call; the `page -> PageDto.of(page, this::toDto)` idiom reuses this class's `toDto` for each item.

## See Also

- [PageDto](../dto/PageDto.md) — the produced payload type
- [DtoRules](DtoRules.md) — the parent (single-item mapping)
- [PageDtoRulesDelegator](PageDtoRulesDelegator.md) — wraps another instance
- [Module README](../../../../../../README.md)
- Cucumber tests: [PageDtoRules.feature](../../../../../../src/test/resources/cucumber/PageDtoRules.feature)
