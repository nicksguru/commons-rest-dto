# GeoPointDto

`guru.nicks.commons.rest.dto.GeoPointDto` — module `commons-rest-dto`.

A point on a sphere expressed as `lat`/`lon` doubles; per the source Javadoc it maps Spring Data's `org.springframework.data.geo.Point`. Use it wherever a REST payload needs coordinates.

## Overview

- Fields: `lat` (latitude) and `lon` (longitude), both primitive `double`.
- Lombok `@Builder(toBuilder = true)`; implements `Serializable`.
- Building block for `GeoDistanceDto` and `GeoNearDto`.

## Quick Start

```java
import guru.nicks.commons.rest.dto.GeoPointDto;

GeoPointDto berlin = GeoPointDto.builder()
        .lat(52.5200066)
        .lon(13.404954)
        .build();

double lat = berlin.lat();
```

JSON shape:

```json
{"lat": 52.5200066, "lon": 13.404954}
```

## Examples

### Copy with a shifted latitude (toBuilder)

```java
import guru.nicks.commons.rest.dto.GeoPointDto;

GeoPointDto shifted = berlin.toBuilder()
        .lat(52.5)
        .build();
```

## Notes

- Mind the axis order with external data: MongoDB GeoJSON stores `[lon, lat]`, while this DTO is `lat` first — `GeoDistanceDto.ofMongoGeoNearDocument(Map)` does the swap for you.
- `lat`/`lon` are primitives: they serialize as JSON numbers and are never `null` (0.0 when unset).

## See Also

- [GeoDistanceDto](GeoDistanceDto.md) — distance from a base `GeoPointDto`
- [GeoNearDto](GeoNearDto.md) — pairs a found object with its distance
- [Module README](../../../../../../README.md)
