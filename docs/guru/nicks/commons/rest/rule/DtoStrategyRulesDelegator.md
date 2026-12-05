# DtoStrategyRulesDelegator

`guru.nicks.commons.rest.rule.DtoStrategyRulesDelegator` — module `commons-rest-dto`.

Abstract delegator for `DtoStrategyRules`: forwards every call to the instance returned by `getDtoStrategyRules()`. Extend it to decorate an existing strategy-aware rules bean without re-implementing mapping or access logic.

## Overview

- Implement one method: `getDtoStrategyRules()` — the delegate.
- Every inherited method is overridden to forward to the delegate: `getIfExistsAndAccessible`, `ifExistsAndAccessible`, `getDtoIfExistsAndAccessible` (both overloads), `toDto` (both overloads), `getDtoMapper`, `getDefaultMappingStrategy`.
- Override only the methods you want to change; the rest keep delegating.
- Generics: `<T>`, `<ID>`, `<S>`, `<DTO>` — same meaning as in `DtoStrategyRules`.

## Quick Start

```java
import guru.nicks.commons.rest.rule.DtoStrategyRules;
import guru.nicks.commons.rest.rule.DtoStrategyRulesDelegator;

import java.util.UUID;

public class AuditedCustomerRules
        extends DtoStrategyRulesDelegator<Customer, UUID, CustomerStrategy, CustomerDto> {

    private final DtoStrategyRules<Customer, UUID, CustomerStrategy, CustomerDto> delegate;

    public AuditedCustomerRules(DtoStrategyRules<Customer, UUID, CustomerStrategy, CustomerDto> delegate) {
        this.delegate = delegate;
    }

    @Override
    protected DtoStrategyRules<Customer, UUID, CustomerStrategy, CustomerDto> getDtoStrategyRules() {
        return delegate;
    }

    @Override
    protected CustomerDto toDto(Customer source, CustomerStrategy mappingStrategy) {
        // extra behavior here (e.g. audit logging), then delegate:
        return super.toDto(source, mappingStrategy);
    }
}
```

## Examples

### Selective override

```java
import java.util.UUID;
import java.util.function.Function;

public class AuditedCustomerRules
        extends DtoStrategyRulesDelegator<Customer, UUID, CustomerStrategy, CustomerDto> {

    // ... as in Quick Start ...

    @Override
    protected <R> R ifExistsAndAccessible(UUID id, Function<? super Customer, R> mapper) {
        // e.g. an extra tenant check before delegating
        return super.ifExistsAndAccessible(id, mapper);
    }
}
```

## Notes

- The delegate must be a concrete `DtoStrategyRules` (it implements `ifExistsAndAccessible`, `getDtoMapper`, and `getDefaultMappingStrategy`); the delegator adds none of that logic.
- `super.method(...)` calls are safe: they land in the delegator's forwarding implementations, which route to `getDtoStrategyRules()`.

## See Also

- [DtoStrategyRules](DtoStrategyRules.md) — the delegated contract
- [AccessRules](AccessRules.md) — the root base class
- [Module README](../../../../../../README.md)
