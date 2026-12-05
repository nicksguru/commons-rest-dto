# [Nicks.Guru](https://nicks.guru) Commons REST DTO

![Latest version](https://img.shields.io/maven-central/v/guru.nicks.commons/rest-dto?filter=!25.*&label=Latest%20version:&cacheSeconds=10800)
:rocket:
![Release date](https://img.shields.io/maven-central/last-update/guru.nicks.commons/rest-dto?label=&color=orange&cacheSeconds=10800)

General-purpose DTOs for use in REST controllers.

## Versioning

The version format is inspired by [Scalver](https://scalver.org) and looks like `M.yymmdd.N` (in UTC timezone), where:

* `M`  - major version, same as in [SemVer](https://semver.org): starts from 0, increments in case of backwards
  incompatibility
* `yy` - year minus 2000: 25 for 2025, 100 for 2100
* `mm` - month (zero-padded): 01 = Jan, 02 = Feb, 12 = Dec
* `dd` - day of month (zero-padded): 01 to 31
* `N`  - incremental build number, starts from 0 every day

## Usage

See full version history on
[Maven Central](https://central.sonatype.com/namespace/guru.nicks.commons), use as follows:

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>guru.nicks.commons</groupId>
            <artifactId>bom</artifactId>
            <!-- 400.* for Sprint Boot 4; 300.* for Spring Boot 3 -->
            <version>400.261119.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <dependency>
        <groupId>guru.nicks.commons</groupId>
        <artifactId>rest-dto</artifactId>
    </dependency>
</dependencies>
```

## Documentation

To browse the API documentation, click [here](https://nicks.guru/commons/commons-rest-dto/apidocs).

### Usage Examples

Copy-paste-ready boilerplate for the classes of this module, one page per class (docs mirror the package
structure, so `guru.nicks.commons.rest.dto.PageDto` lives at `docs/guru/nicks/commons/rest/dto/PageDto.md`).

#### `guru.nicks.commons.rest.dto` — DTOs for REST controllers

| Class                                                                            | Purpose                                                                                      |
|----------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------|
| [AuditDetailsDto](docs/guru/nicks/commons/rest/dto/AuditDetailsDto.md)           | Audit trail block: `createdBy` / `lastModifiedBy`, each with a user ID and trace ID          |
| [BusinessExceptionDto](docs/guru/nicks/commons/rest/dto/BusinessExceptionDto.md) | Standard JSON error payload: code, message, path, field errors, timestamp, trace ID, details |
| [FieldErrorDto](docs/guru/nicks/commons/rest/dto/FieldErrorDto.md)               | Single request-field validation error (field name, error code, message, arguments)           |
| [GeoDistanceDto](docs/guru/nicks/commons/rest/dto/GeoDistanceDto.md)             | Distance in meters from a base point; parses MongoDB `$geoNear` result documents             |
| [GeoNearDto](docs/guru/nicks/commons/rest/dto/GeoNearDto.md)                     | Pairs a found object with its distance from the search point (`$geoNear` wrapper)            |
| [GeoPointDto](docs/guru/nicks/commons/rest/dto/GeoPointDto.md)                   | Point on a sphere (`lat`/`lon`), maps Spring Data `Point`                                    |
| [OAuth2AccessTokenDto](docs/guru/nicks/commons/rest/dto/OAuth2AccessTokenDto.md) | OAuth2 access token response per RFC 6750 (`token_type`, `expires_in`, `access_token`)       |
| [PageDto](docs/guru/nicks/commons/rest/dto/PageDto.md)                           | Paginated payload (`data` + `metadata`), `Streamable` over data, maps Spring Data `Page`     |

#### `guru.nicks.commons.rest.rule` — access-control and DTO-mapping base classes

| Class                                                                                               | Purpose                                                                                        |
|-----------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------|
| [AccessRules](docs/guru/nicks/commons/rest/rule/AccessRules.md)                                     | Fetch an object by ID only if it exists and the current user has access ('Not Found' for both) |
| [DtoRules](docs/guru/nicks/commons/rest/rule/DtoRules.md)                                           | `AccessRules` + source-to-DTO mapping via a `Function` mapper                                  |
| [DtoRulesDelegator](docs/guru/nicks/commons/rest/rule/DtoRulesDelegator.md)                         | Forwards all `DtoRules` calls to a delegate instance for decorating                            |
| [DtoStrategyRules](docs/guru/nicks/commons/rest/rule/DtoStrategyRules.md)                           | `AccessRules` + strategy-aware mapping via a `BiFunction` mapper                               |
| [DtoStrategyRulesDelegator](docs/guru/nicks/commons/rest/rule/DtoStrategyRulesDelegator.md)         | Forwards all `DtoStrategyRules` calls to a delegate instance                                   |
| [PageDtoRules](docs/guru/nicks/commons/rest/rule/PageDtoRules.md)                                   | `DtoRules` + `Page` to `PageDto` mapping                                                       |
| [PageDtoRulesDelegator](docs/guru/nicks/commons/rest/rule/PageDtoRulesDelegator.md)                 | Forwards all `PageDtoRules` calls to a delegate instance                                       |
| [PageDtoStrategyRules](docs/guru/nicks/commons/rest/rule/PageDtoStrategyRules.md)                   | `DtoStrategyRules` + strategy-aware `Page` to `PageDto` mapping                                |
| [PageDtoStrategyRulesDelegator](docs/guru/nicks/commons/rest/rule/PageDtoStrategyRulesDelegator.md) | Forwards all `PageDtoStrategyRules` calls to a delegate instance                               |

## AI Tip

Grab a 10% discount on **GLM Coding Plan**.

🚀 Full support for 10+ top coding tools such as Claude Code, Cursor, Cline, Kilo Code, Roo Code.
**[Subscribe now](https://z.ai/subscribe?ic=FQFBJRY7RM)** and take advantage of the limited-time offer.

![score](assets/glm47-score.png)

## Disclaimer

THIS CODE IS PROVIDED "AS IS" WITHOUT WARRANTY OF ANY KIND, EITHER EXPRESSED OR IMPLIED, INCLUDING BUT NOT LIMITED
TO THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE. USE AT YOUR OWN RISK.

Copyright © 2025-2026 [nicks.guru](https://nicks.guru). All rights reserved.
