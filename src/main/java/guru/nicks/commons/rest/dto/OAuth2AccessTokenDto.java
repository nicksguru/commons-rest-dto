package guru.nicks.commons.rest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nonnull;
import lombok.Builder;

import java.io.Serializable;

/**
 * OAuth2 access token, as specified in
 * <a href="https://datatracker.ietf.org/doc/html/rfc6750#page-10">RFC 6750</a>.
 */
@Schema(description = "OAuth2 access token, as specified in https://datatracker.ietf.org/doc/html/rfc6750#page-10")
@Builder(toBuilder = true)
public record OAuth2AccessTokenDto(

        @JsonProperty("token_type")
        String tokenType,

        @JsonProperty("expires_in")
        Long expiresInSeconds,

        @JsonProperty("access_token")
        String accessToken) implements Serializable {

    /**
     * Masks the access token: a record's generated {@code toString()} would otherwise expose it whenever this object
     * lands in a log message or an exception message.
     */
    @Nonnull
    @Override
    public String toString() {
        return "OAuth2AccessTokenDto[tokenType=" + tokenType
                + ", expiresInSeconds=" + expiresInSeconds
                + ", accessToken=***]";
    }

}
