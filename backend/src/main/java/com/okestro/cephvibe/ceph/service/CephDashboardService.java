package com.okestro.cephvibe.ceph.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.okestro.cephvibe.ceph.client.CephDashboardGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

@Service
@RequiredArgsConstructor
public class CephDashboardService {

    /** 엔드포인트별 Dashboard 가 요구하는 {@code Accept} API 버전 — 클러스터/버전에 따라 다를 수 있음. */
    private static final String VER_CLUSTER = "0.1";
    private static final String VER_HEALTH_POOL_MON = "1.0";
    private static final String VER_OSD = "1.1";
    private static final String VER_HOST = "1.3";
    private static final String VER_RBD_TAB = "1.3";

    private final CephDashboardGateway gateway;
    private final ObjectMapper objectMapper;

    public JsonNode clusterSummary() {
        return gateway.getJson("/api/cluster", VER_CLUSTER);
    }

    public JsonNode healthMinimal() {
        return gateway.getJson("/api/health/minimal", VER_HEALTH_POOL_MON);
    }

    public JsonNode pools() {
        return gateway.getJson("/api/pool", VER_HEALTH_POOL_MON);
    }

    public JsonNode osds() {
        return gateway.getJson("/api/osd", VER_OSD);
    }

    public JsonNode monitors() {
        return gateway.getJson("/api/monitor", VER_HEALTH_POOL_MON);
    }

    public JsonNode overview() {
        ObjectNode root = objectMapper.createObjectNode();
        root.set("cluster", clusterSummary());
        root.set("healthMinimal", healthMinimal());
        root.set("pools", pools());
        root.set("osds", osds());
        root.set("monitors", monitors());
        return root;
    }

    /**
     * 호스트 목록(페이징) — ceph-service-api와 동일 {@code GET /api/host}
     */
    public JsonNode clusterHosts(MultiValueMap<String, String> queryParams) {
        return gateway.getJson("/api/host", sanitizeQuery(queryParams), VER_HOST);
    }

    /**
     * OSD 목록(페이징) — ceph-service-api와 동일 {@code GET /api/osd} (쿼리로 offset/limit 등)
     */
    public JsonNode clusterOsd(MultiValueMap<String, String> queryParams) {
        return gateway.getJson("/api/osd", sanitizeQuery(queryParams), VER_OSD);
    }

    /**
     * 로드맵 «페이지네이션 적용» — {@code GET /api/rbd/image/tab/image}
     */
    public JsonNode rbdImages(MultiValueMap<String, String> queryParams) {
        return gateway.getJson("/api/rbd/image/tab/image", sanitizeQuery(queryParams), VER_RBD_TAB);
    }

    private static MultiValueMap<String, String> sanitizeQuery(MultiValueMap<String, String> queryParams) {
        if (queryParams == null || queryParams.isEmpty()) {
            return new LinkedMultiValueMap<>();
        }
        return queryParams;
    }
}
