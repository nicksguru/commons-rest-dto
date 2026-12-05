# GeoDistanceDto

`guru.nicks.commons.rest.dto.GeoDistanceDto` — module `commons-rest-dto`.

Distance in meters from a base point on a sphere. Use it as the result of geospatial queries, or build it directly from a MongoDB `$geoNear` output document with `ofMongoGeoNearDocument(Map)`.

## Overview

- Fields: `meters` (`double`, non-negative) and `from` (`GeoPointDto` — the base point).
- `ofMongoGeoNearDocument(Map<String, ?>)` parses `{meters: 1.00, from: {coordinates: [lon, lat]}}`; a plain `Map` parameter type avoids a MongoDB dependency.
- Lombok `@Builder(toBuilder = true)`; implements `Serializable`.

## Quick Start

```java
import guru.nicks.commons.rest.dto.GeoDistanceDto;
import guru.nicks.commons.rest.dto.GeoPointDto;

GeoDistanceDto distance = GeoDistanceDto.builder()
        .meters(1234.5)
        .from(GeoPointDto.builder()
                .lat(52.5200066)
                .lon(13.404954)
                .build())
        .build();
```

JSON shape:

```json
{
  "meters": 1234.5,
  "from": {"lat": 52.5200066, "lon": 13.404954}
}
```

## Examples

### From a MongoDB $geoNear document

MongoDB reports `coordinates` as `[lon, lat]` — the factory swaps them into the DTO's `lat`/`lon` fields.

```java
import guru.nicks.commons.rest.dto.GeoDistanceDto;

import java.util.List;
import java.util.Map;

Map<String, ?> doc = Map.of(
        "meters", 1234.5,
        "from", Map.of("coordinates", List.of(13.404954, 52.5200066)));

GeoDistanceDto distance = GeoDistanceDto.ofMongoGeoNearDocument(doc);
// distance.meters() == 1234.5
// distance.from().lat() == 52.5200066, distance.from().lon() == 13.404954
```

## Notes

- `ofMongoGeoNearDocument` validates: `meters` must be non-negative (`Validate.isTrue`), `from` and `coordinates` must be present (`requireNonNull`), and `coordinates` must consist of exactly 2 values — otherwise `IllegalArgumentException` / `NullPointerException` is thrown.
- Because the parameter is `Map<String, ?>`, a MongoDB `Document` (a `Map` subclass) can be passed as-is.

## See Also

- [GeoPointDto](GeoPointDto.md) — the base point type
- [GeoNearDto](GeoNearDto.md) — pairs a found object with its `GeoDistanceDto`
- [Module README](../../../../../../README.md)
