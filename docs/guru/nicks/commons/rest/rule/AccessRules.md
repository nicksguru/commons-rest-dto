# AccessRules

`guru.nicks.commons.rest.rule.AccessRules` — module `commons-rest-dto`.

Abstract base class for "fetch an object by ID only if it exists and the current user may see it". Implement `ifExistsAndAccessible(ID, Function)` once (repository lookup plus access check) and reuse it for every read path of the entity.

## Overview

- `ifExistsAndAccessible(ID id, Function<? super T, R> mapper)` — abstract: find the object, check access, apply the mapper.
- `getIfExistsAndAccessible(ID id)` — ready-made shortcut returning the object itself (`Function.identity()`).
- Security contract: a **missing object and an inaccessible object must raise the same 'Not Found' exception** (per the Javadoc), so callers cannot probe whether somebody else's object exists.
- Generics: `<T>` object type, `<ID>` object ID type.
- All methods are `protected` so that rule internals don't leak into controllers.

## Quick Start

```java
import guru.nicks.commons.rest.rule.AccessRules;

import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.function.Function;

public class OrderRules extends AccessRules<Order, UUID> {

    private final OrderRepository orderRepository; // your Spring Data repository

    public OrderRules(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    protected <R> R ifExistsAndAccessible(UUID id, Function<? super Order, R> mapper) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Order not found: " + id));
        // check the current user (Spring Security context) here;
        // on access denial throw the SAME 'Not Found' exception as above
        return mapper.apply(order);
    }
}
```

`Order` and `OrderRepository` stand for your entity and repository types.

## Examples

### Build a read method on top

```java
import java.util.UUID;

public class OrderRules extends AccessRules<Order, UUID> {

    // ... constructor + ifExistsAndAccessible(...) as above ...

    public Order getCurrentOrder(UUID id) {
        return getIfExistsAndAccessible(id);
    }
}
```

### Map inside the fetch

The mapper runs on the loaded object — handy for projections or derived values:

```java
import java.util.UUID;

public class OrderRules extends AccessRules<Order, UUID> {

    // ... constructor + ifExistsAndAccessible(...) as above ...

    public String getOrderNumber(UUID id) {
        return ifExistsAndAccessible(id, Order::getNumber); // your entity's getter
    }
}
```

## Notes

- **Same 'Not Found' for missing and inaccessible:** the Javadoc is explicit — this prevents unauthorized users from learning that somebody else's object exists. Never turn an access denial into a 403 in `ifExistsAndAccessible`.
- **Transactions:** in a JPA context, make sure a transaction wraps `ifExistsAndAccessible` so the lookup + mapper run atomically (per the Javadoc).
- The base class holds no state; the subclass decides how to look objects up and who may see them.

## See Also

- [DtoRules](DtoRules.md) — adds source-to-DTO mapping on top
- [DtoStrategyRules](DtoStrategyRules.md) — mapping with a strategy parameter
- [Module README](../../../../../../README.md)
