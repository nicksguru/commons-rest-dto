# PageDtoRulesDelegator

`guru.nicks.commons.rest.rule.PageDtoRulesDelegator` — module `commons-rest-dto`.

Abstract delegator for `PageDtoRules`: forwards every call to the instance returned by `getPageDtoRules()`. Extend it to decorate an existing page-mapping rules bean (logging, caching, extra checks) without re-implementing anything.

## Overview

- Implement one method: `getPageDtoRules()` — the delegate.
- Every inherited method is overridden to forward to the delegate: `getIfExistsAndAccessible`, `ifExistsAndAccessible`, `getDtoIfExistsAndAccessible`, `toDto`, `getDtoMapper`, `getPageDtoMapper`, `toPageDto`.
- Override only the methods you want to change; the rest keep delegating.
- Generics: `<T>`, `<ID>`, `<DTO>` — same meaning as in `PageDtoRules`.

## Quick Start

```java
import guru.nicks.commons.rest.rule.PageDtoRules;
import guru.nicks.commons.rest.rule.PageDtoRulesDelegator;
import org.springframework.data.domain.Page;

import java.util.UUID;

public class AuditedOrderRules extends PageDtoRulesDelegator<Order, UUID, OrderDto> {

    private final PageDtoRules<Order, UUID, OrderDto> delegate;

    public AuditedOrderRules(PageDtoRules<Order, UUID, OrderDto> delegate) {
        this.delegate = delegate;
    }

    @Override
    protected PageDtoRules<Order, UUID, OrderDto> getPageDtoRules() {
        return delegate;
    }

    @Override
    protected PageDto<OrderDto> toPageDto(Page<Order> page) {
        // extra behavior here (e.g. audit logging), then delegate:
        return super.toPageDto(page);
    }
}
```

## Examples

### Selective override

```java
import java.util.UUID;
import java.util.function.Function;

public class AuditedOrderRules extends PageDtoRulesDelegator<Order, UUID, OrderDto> {

    // ... as in Quick Start ...

    @Override
    protected <R> R ifExistsAndAccessible(UUID id, Function<? super Order, R> mapper) {
        // e.g. an extra tenant check before delegating
        return super.ifExistsAndAccessible(id, mapper);
    }
}
```

## Notes

- The delegate must be a concrete `PageDtoRules` (implementing `ifExistsAndAccessible`, `getDtoMapper`, and `getPageDtoMapper`); the delegator adds none of that logic.
- `super.method(...)` calls are safe: they land in the delegator's forwarding implementations, which route to `getPageDtoRules()`.

## See Also

- [PageDtoRules](PageDtoRules.md) — the delegated contract
- [PageDto](../dto/PageDto.md) — the paginated payload type
- [Module README](../../../../../../README.md)
- Cucumber tests: [PageDtoRules.feature](../../../../../../src/test/resources/cucumber/PageDtoRules.feature)
