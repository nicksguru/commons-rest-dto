# DtoRulesDelegator

`guru.nicks.commons.rest.rule.DtoRulesDelegator` — module `commons-rest-dto`.

Abstract delegator for `DtoRules`: forwards every call to the instance returned by `getDtoRules()`. Extend it to decorate an existing rules bean (logging, caching, extra checks) without re-implementing mapping or access logic.

## Overview

- Implement one method: `getDtoRules()` — the delegate.
- Every inherited method is overridden to forward to the delegate: `getIfExistsAndAccessible`, `ifExistsAndAccessible`, `getDtoIfExistsAndAccessible`, `toDto`, `getDtoMapper`.
- Override only the methods you want to change; the rest keep delegating.
- Generics: `<T>`, `<ID>`, `<DTO>` — same meaning as in `DtoRules`.

## Quick Start

```java
import guru.nicks.commons.rest.rule.DtoRules;
import guru.nicks.commons.rest.rule.DtoRulesDelegator;

import java.util.UUID;

public class AuditedOrderRules extends DtoRulesDelegator<Order, UUID, OrderDto> {

    private final DtoRules<Order, UUID, OrderDto> delegate;

    public AuditedOrderRules(DtoRules<Order, UUID, OrderDto> delegate) {
        this.delegate = delegate;
    }

    @Override
    protected DtoRules<Order, UUID, OrderDto> getDtoRules() {
        return delegate;
    }

    @Override
    protected OrderDto toDto(Order source) {
        // extra behavior here (e.g. audit logging), then delegate:
        return super.toDto(source);
    }
}
```

`Order`, `OrderDto` stand for your application types.

## Examples

### Selective override

```java
import java.util.UUID;
import java.util.function.Function;

public class AuditedOrderRules extends DtoRulesDelegator<Order, UUID, OrderDto> {

    // ... as in Quick Start ...

    @Override
    protected <R> R ifExistsAndAccessible(UUID id, Function<? super Order, R> mapper) {
        // e.g. an extra tenant check before delegating
        return super.ifExistsAndAccessible(id, mapper);
    }
}
```

## Notes

- The delegate must be a concrete `DtoRules` (it implements `ifExistsAndAccessible` and `getDtoMapper`); the delegator itself adds none of that logic.
- `super.method(...)` calls are safe: they land in the delegator's forwarding implementations, which route to `getDtoRules()`.
- Keep `getDtoRules()` side-effect free — it is invoked on every delegated operation.

## See Also

- [DtoRules](DtoRules.md) — the delegated contract
- [AccessRules](AccessRules.md) — the root base class
- [Module README](../../../../../../README.md)
