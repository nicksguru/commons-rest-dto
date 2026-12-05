# DtoStrategyRules

`guru.nicks.commons.rest.rule.DtoStrategyRules` — module `commons-rest-dto`.

Abstract base class like `DtoRules`, but the source-to-DTO mapper takes an extra mapping strategy parameter. Use it when one entity has several DTO shapes — per the Javadoc, the strategy decides e.g. which lazy-loaded JPA properties to load from the DB and map.

## Overview

- `getDtoMapper()` — abstract `BiFunction<T, S, DTO>`: source + strategy to DTO.
- `getDefaultMappingStrategy()` — abstract: strategy used by the one-argument shortcuts.
- `toDto(T source, S mappingStrategy)` and `toDto(T source)` (routes through the default strategy).
- `getDtoIfExistsAndAccessible(ID id, S mappingStrategy)` and a one-argument overload using the default strategy.
- Inherits the `AccessRules` contract: missing and inaccessible objects raise the same 'Not Found' exception.
- Generics: `<T>` source type, `<ID>` ID type, `<S>` mapping strategy type, `<DTO>` DTO type.

## Quick Start

```java
import guru.nicks.commons.rest.rule.DtoStrategyRules;

import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Function;

public class CustomerRules extends DtoStrategyRules<Customer, UUID, CustomerStrategy, CustomerDto> {

    private final CustomerRepository customerRepository;

    public CustomerRules(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    protected BiFunction<Customer, CustomerStrategy, CustomerDto> getDtoMapper() {
        return (customer, strategy) -> CustomerDto.builder()
                .name(customer.getName())
                .email(strategy == CustomerStrategy.FULL ? customer.getEmail() : null)
                .build();
    }

    @Override
    protected CustomerStrategy getDefaultMappingStrategy() {
        return CustomerStrategy.SUMMARY;
    }

    @Override
    protected <R> R ifExistsAndAccessible(UUID id, Function<? super Customer, R> mapper) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Customer not found: " + id));
        // access check: throw the SAME 'Not Found' exception on denial
        return mapper.apply(customer);
    }
}
```

`Customer`, `CustomerRepository`, `CustomerDto` stand for your application types; `CustomerStrategy` is your own strategy type (an enum is enough).

## Examples

### Strategy-aware fetch

```java
import java.util.UUID;

public class CustomerRules extends DtoStrategyRules<Customer, UUID, CustomerStrategy, CustomerDto> {

    // ... as in Quick Start ...

    public CustomerDto getFullProfile(UUID id) {
        return getDtoIfExistsAndAccessible(id, CustomerStrategy.FULL);
    }

    public CustomerDto getSummary(UUID id) {
        return getDtoIfExistsAndAccessible(id); // uses SUMMARY (default strategy)
    }
}
```

### Map an object already in hand

```java
public class CustomerRules extends DtoStrategyRules<Customer, UUID, CustomerStrategy, CustomerDto> {

    // ... as in Quick Start ...

    public CustomerDto toCustomerDto(Customer customer, CustomerStrategy strategy) {
        return toDto(customer, strategy);
    }
}
```

## Notes

- The strategy "affects e.g. which lazy-loaded JPA properties to map and thus load from DB" (per the Javadoc) — with JPA, the strategy should be resolved before the transaction ends so lazy loading stays inside it.
- The one-argument `toDto(T)` and `getDtoIfExistsAndAccessible(ID)` route through `getDefaultMappingStrategy()`.

## See Also

- [AccessRules](AccessRules.md) — the access-control parent
- [PageDtoStrategyRules](PageDtoStrategyRules.md) — adds `Page` to `PageDto` mapping with a strategy
- [DtoStrategyRulesDelegator](DtoStrategyRulesDelegator.md) — wraps another instance
- [Module README](../../../../../../README.md)
