package com.okestro.cephvibe.ceph.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.okestro.cephvibe.common.exception.CephDashboardException;
import com.okestro.cephvibe.config.CephProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

@Component
@RequiredArgsConstructor
public class CephDashboardGateway {

    /** POST {@code /api/auth} 는 대부분의 클러스터에서 Accept v1.0 을 요구한다. */
    private static final String AUTH_ACCEPT_API_VERSION = "1.0";

    private final RestClient cephRestClient;
    private final CephProperties cephProperties;

    private final AtomicReference<String> bearerToken = new AtomicReference<>();

    public JsonNode getJson(String cephApiPath, String acceptApiVersion) {
        return exchangeGet(cephApiPath, false, acceptApiVersion);
    }

    /**
     * 쿼리(offset, limit, search, sort 등)를 그대로 전달한다.
     */
    public JsonNode getJson(String cephApiPath, MultiValueMap<String, String> queryParams,
            String acceptApiVersion) {
        return exchangeGet(buildPathWithQuery(cephApiPath, queryParams), false, acceptApiVersion);
    }

    private static String buildPathWithQuery(String path, MultiValueMap<String, String> queryParams) {
        if (queryParams == null || queryParams.isEmpty()) {
            return path;
        }
        UriComponentsBuilder builder = UriComponentsBuilder.fromPath(path);
        queryParams.forEach((key, values) -> {
            for (String value : values) {
                builder.queryParam(key, value);
            }
        });
        URI uri = builder.build(true).toUri();
        String query = uri.getRawQuery();
        return query == null || query.isEmpty() ? uri.getPath() : uri.getPath() + "?" + query;
    }

    private JsonNode exchangeGet(String cephApiPath, boolean retriedAfterUnauthorized, String acceptApiVersion) {
        try {
            return cephRestClient.get()
                    .uri(cephApiPath)
                    .headers(headers -> {
                        headers.setAccept(List.of(MediaType.parseMediaType(
                                cephProperties.cephAcceptHeader(acceptApiVersion))));
                        if (cephProperties.hasCredentials()) {
                            headers.setBearerAuth(resolveToken());
                        }
                    })
                    .retrieve()
                    .body(JsonNode.class);
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 401
                    && cephProperties.hasCredentials()
                    && !retriedAfterUnauthorized) {
                bearerToken.set(null);
                return exchangeGet(cephApiPath, true, acceptApiVersion);
            }
            throw ex;
        }
    }

    private String resolveToken() {
        String cached = bearerToken.get();
        if (cached != null) {
            return cached;
        }
        synchronized (this) {
            if (bearerToken.get() != null) {
                return bearerToken.get();
            }
            String token = login();
            bearerToken.set(token);
            return token;
        }
    }

    private String login() {
        if (!cephProperties.hasCredentials()) {
            throw new CephDashboardException(
                    "Ceph Dashboard JWT 인증에 필요한 ceph.dashboard.username/password 가 비어 있습니다.");
        }

        JsonNode body = cephRestClient.post()
                .uri("/api/auth")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.parseMediaType(cephProperties.cephAcceptHeader(AUTH_ACCEPT_API_VERSION)))
                .body(Map.of(
                        "username", cephProperties.username(),
                        "password", cephProperties.password()))
                .retrieve()
                .body(JsonNode.class);

        String token = extractToken(body);
        if (token == null || token.isBlank()) {
            throw new CephDashboardException("Ceph 로그인 응답에서 토큰을 확인할 수 없습니다.");
        }
        return token;
    }

    private static String extractToken(JsonNode body) {
        if (body == null) {
            return null;
        }
        if (body.hasNonNull("token")) {
            return body.get("token").asText();
        }
        if (body.hasNonNull("access_token")) {
            return body.get("access_token").asText();
        }
        JsonNode nested = body.path("token");
        if (nested.isTextual()) {
            return nested.asText();
        }
        return null;
    }
}
