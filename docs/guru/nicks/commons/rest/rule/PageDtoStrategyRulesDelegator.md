# PageDtoStrategyRulesDelegator

`guru.nicks.commons.rest.rule.PageDtoStrategyRulesDelegator` — module `commons-rest-dto`.

Abstract delegator for `PageDtoStrategyRules`: forwards every call to the instance returned by `getPageDtoStrategyRules()`. Extend it to decorate an existing strategy-aware page-mapping rules bean without re-implementing anything.

## Overview

- Implement one method: `getPageDtoStrategyRules()` — the delegate.
- Every inherited method is overridden to forward to the delegate: `getIfExistsAndAccessible`, `ifExistsAndAccessible`, `getDtoIfExistsAndAccessible` (both overloads), `toDto` (both overloads), `getDtoMapper`, `getDefaultMappingStrategy`, `getPageDtoMapper`, `toPageDto`.
- Override only the methods you want to change; the rest keep delegating.
- Generics: `<T>`, `<ID>`, `<S>`, `<DTO>` — same meaning as in `PageDtoStrategyRules`.

## Quick Start

```java
import guru.nicks.commons.rest.rule.PageDtoStrategyRules;
import guru.nicks.commons.rest.rule.PageDtoStrategyRulesDelegator;
import org.springframework.data.domain.Page;

import java.util.UUID;

public class AuditedOrderRules
        extends PageDtoStrategyRulesDelegator<Order, UUID, OrderView, OrderDto> {

    private final PageDtoStrategyRules<Order, UUID, OrderView, OrderDto> delegate;

    public AuditedOrderRules(PageDtoStrategyRules<Order, UUID, OrderView, OrderDto> delegate) {
        this.delegate = delegate;
    }

    @Override
    protected PageDtoStrategyRules<Order, UUID, OrderView, OrderDto> getPageDtoStrategyRules() {
        return delegate;
    }

    @Override
    protected PageDto<OrderDto> toPageDto(Page<Order> page, OrderView mappingStrategy) {
        // extra behavior here (e.g. audit logging), then delegate:
        return super.toPageDto(page, mappingStrategy);
    }
}
```

## Examples

### Selective override

```java
import java.util.UUID;
import java.util.function.Function;

public class AuditedOrderRules
        extends PageDtoStrategyRulesDelegator<Order, UUID, OrderView, OrderDto> {

    // ... as in Quick Start ...

    @Override
    protected <R> R ifExistsAndAccessible(UUID id, Function<? super Order, R> mapper) {
        // e.g. an extra tenant check before delegating
        return super.ifExistsAndAccessible(id, mapper);
    }
}
```

## Notes

- The delegate must be a concrete `PageDtoStrategyRules` (implementing `ifExistsAndAccessible`, `getDtoMapper`, `getDefaultMappingStrategy`, and `getPageDtoMapper`); the delegator adds none of that logic.
- `super.method(...)` calls are safe: they land in the delegator's forwarding implementations, which route to `getPageDtoStrategyRules()`.

## See Also

- [PageDtoStrategyRules](PageDtoStrategyRules.md) — the delegated contract
- [PageDto](../dto/PageDto.md) — the paginated payload type
- [Module README](../../../../../../README.md)
- Cucumber tests: [PageDtoStrategyRules.feature](../../../../../../src/test/resources/cucumber/PageDtoStrategyRules.feature)
