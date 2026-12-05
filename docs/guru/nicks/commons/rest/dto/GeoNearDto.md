# GeoNearDto

`guru.nicks.commons.rest.dto.GeoNearDto` — module `commons-rest-dto`.

Generic wrapper pairing a found object with its distance from the search point — per the source Javadoc, the Java-side shape of a MongoDB `$geoNear` query that returns both documents and distances.

## Overview

- Fields: `object` (type parameter `T` — the found object) and `distance` (`GeoDistanceDto`).
- Lombok `@Builder(toBuilder = true)`; implements `Serializable`.

## Quick Start

```java
import guru.nicks.commons.rest.dto.GeoDistanceDto;
import guru.nicks.commons.rest.dto.GeoNearDto;
import guru.nicks.commons.rest.dto.GeoPointDto;

GeoNearDto<String> near = GeoNearDto.<String>builder()
        .object("Brandenburg Gate")
        .distance(GeoDistanceDto.builder()
                .meters(250.0)
                .from(GeoPointDto.builder()
                        .lat(52.516286)
                        .lon(13.377699)
                        .build())
                .build())
        .build();
```

JSON shape:

```json
{
  "object": "Brandenburg Gate",
  "distance": {"meters": 250.0, "from": {"lat": 52.516286, "lon": 13.377699}}
}
```

## Examples

### Typing with your own DTO

`T` is your payload type — a JPA/Mongo entity, another DTO, anything JSON-friendly:

```java
import guru.nicks.commons.rest.dto.GeoDistanceDto;
import guru.nicks.commons.rest.dto.GeoNearDto;

GeoNearDto<CityDto> hit = GeoNearDto.<CityDto>builder()
        .object(cityDto)     // your DTO in hand
        .distance(distance)  // GeoDistanceDto from the query
        .build();
```

## Notes

- No validation or compact constructor: both components stay `null` when skipped in the builder.
- Serialization of `object` is delegated to Jackson, so `T` should be JSON-friendly.

## See Also

- [GeoDistanceDto](GeoDistanceDto.md) — the distance component
- [GeoPointDto](GeoPointDto.md) — the base point inside the distance
- [Module README](../../../../../../README.md)
