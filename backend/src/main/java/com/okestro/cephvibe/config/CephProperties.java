package com.okestro.cephvibe.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Ceph Dashboard (ceph-mgr) REST 연동 설정.
 * 자격 증명은 환경 변수로 주입하는 것을 권장한다.
 */
@Validated
@ConfigurationProperties(prefix = "ceph.dashboard")
public record CephProperties(
        @NotBlank String baseUrl,
        String username,
        String password,
        boolean insecureSsl,
        String apiVersion
) {

    public CephProperties {
        if (apiVersion == null || apiVersion.isBlank()) {
            apiVersion = "1.3";
        }
        baseUrl = trimTrailingSlash(baseUrl);
    }

    private static String trimTrailingSlash(String url) {
        if (url == null || url.isEmpty()) {
            return url;
        }
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public String cephAcceptHeader() {
        return cephAcceptHeader(apiVersion);
    }

    /**
     * Dashboard 엔드포인트마다 요구하는 {@code Accept} API 버전이 다를 수 있다 (예: cluster 0.1, osd 1.1, host 1.3).
     */
    public String cephAcceptHeader(String version) {
        return "application/vnd.ceph.api.v%s+json".formatted(version);
    }

    public boolean hasCredentials() {
        return username != null && !username.isBlank()
                && password != null && !password.isBlank();
    }
}
