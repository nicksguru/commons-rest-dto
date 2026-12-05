# OAuth2AccessTokenDto

`guru.nicks.commons.rest.dto.OAuth2AccessTokenDto` — module `commons-rest-dto`.

OAuth2 access token response as specified in RFC 6750 (per the source Javadoc). Return it from token-issuing endpoints so clients receive the standard `token_type` / `expires_in` / `access_token` JSON fields.

## Overview

- Fields: `tokenType` (`String`), `expiresInSeconds` (`Long`), `accessToken` (`String`).
- `@JsonProperty` maps the Java names to the snake_case names required by RFC 6750.
- Lombok `@Builder(toBuilder = true)`; implements `Serializable`.

## Quick Start

```java
import guru.nicks.commons.rest.dto.OAuth2AccessTokenDto;

OAuth2AccessTokenDto token = OAuth2AccessTokenDto.builder()
        .tokenType("Bearer")
        .expiresInSeconds(3600L)
        .accessToken("eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...")
        .build();
```

JSON shape (note the snake_case keys):

```json
{
  "token_type": "Bearer",
  "expires_in": 3600,
  "access_token": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

## Examples

### Deserialize an OAuth2 server response

The JSON keys map back to the `tokenType()`, `expiresInSeconds()`, and `accessToken()` accessors:

```java
import com.fasterxml.jackson.databind.ObjectMapper;
import guru.nicks.commons.rest.dto.OAuth2AccessTokenDto;

String json = """
        {"token_type": "Bearer", "expires_in": 3600, "access_token": "abc.def.ghi"}
        """;

OAuth2AccessTokenDto token = new ObjectMapper().readValue(json, OAuth2AccessTokenDto.class);
// token.tokenType() -> "Bearer", token.expiresInSeconds() -> 3600L, token.accessToken() -> "abc.def.ghi"
```

## Notes

- Accessors keep camelCase names (`tokenType()`, `expiresInSeconds()`, `accessToken()`); only the JSON keys are snake_case.
- `expiresInSeconds` is a boxed `Long` — it stays `null` if not set in the builder.

## See Also

- [Module README](../../../../../../README.md)
