# PageDtoStrategyRules

`guru.nicks.commons.rest.rule.PageDtoStrategyRules` — module `commons-rest-dto`.

Abstract base class extending `DtoStrategyRules` with strategy-aware `Page` to `PageDto` mapping. Use it when each page of entities must be mapped through a mapping strategy — e.g. one that decides which lazy-loaded JPA properties to load per request.

## Overview

- `getPageDtoMapper()` — abstract: `BiFunction<Page<T>, S, PageDto<DTO>>` (page + strategy to page DTO).
- `toPageDto(Page<T> page, S mappingStrategy)` — maps via `getPageDtoMapper().apply(page, mappingStrategy)`.
- Inherits strategy-aware single-item mapping (`toDto(source, strategy)`, `getDtoIfExistsAndAccessible(...)`) from `DtoStrategyRules`, and the access contract from `AccessRules`.
- Generics: `<T>` source type, `<ID>` ID type, `<S>` mapping strategy type, `<DTO>` DTO type.
- All methods are `protected` to avoid exposing them in controllers inadvertently (per the Javadoc).

## Quick Start

```java
import guru.nicks.commons.rest.dto.PageDto;
import guru.nicks.commons.rest.rule.PageDtoStrategyRules;
import org.springframework.data.domain.Page;

import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Function;

public class OrderRules extends PageDtoStrategyRules<Order, UUID, OrderView, OrderDto> {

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
    protected BiFunction<Order, OrderView, OrderDto> getDtoMapper() {
        return (order, view) -> OrderDto.builder()
                .id(order.getId())
                .total(order.getTotal())
                .build();
    }

    @Override
    protected OrderView getDefaultMappingStrategy() {
        return OrderView.SUMMARY;
    }

    @Override
    protected BiFunction<Page<Order>, OrderView, PageDto<OrderDto>> getPageDtoMapper() {
        return (page, view) -> PageDto.of(page, order -> toDto(order, view));
    }
}
```

`OrderView` is your own strategy type (an enum is enough).

## Examples

### Serve a strategy-mapped page

```java
import guru.nicks.commons.rest.dto.PageDto;
import org.springframework.data.domain.Pageable;

public class OrderRules extends PageDtoStrategyRules<Order, UUID, OrderView, OrderDto> {

    // ... as in Quick Start ...

    public PageDto<OrderDto> getOrderPage(Pageable pageable, OrderView view) {
        return toPageDto(orderRepository.findAll(pageable), view);
    }
}
```

## Notes

- The strategy "affects e.g. which lazy-loaded JPA properties to map and thus load from DB" (per the Javadoc) — resolve the strategy before the transaction ends so lazy loading stays inside it.
- The `getPageDtoMapper()` idiom above passes the strategy into every item mapping via `toDto(order, view)`.

## See Also

- [DtoStrategyRules](DtoStrategyRules.md) — the parent (single-item strategy mapping)
- [PageDto](../dto/PageDto.md) — the produced payload type
- [PageDtoStrategyRulesDelegator](PageDtoStrategyRulesDelegator.md) — wraps another instance
- [Module README](../../../../../../README.md)
- Cucumber tests: [PageDtoStrategyRules.feature](../../../../../../src/test/resources/cucumber/PageDtoStrategyRules.feature)
