package com.okestro.cephvibe.ceph.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.okestro.cephvibe.ceph.service.CephDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping(path = "/api/v1/ceph", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "ceph", description = "Ceph Dashboard REST 프록시")
public class CephApiController {

    private final CephDashboardService cephDashboardService;

    @GetMapping("/overview")
    @Operation(summary = "클러스터 요약", description = "cluster, health, pools, osds, monitors 한 번에 조회")
    public JsonNode overview() {
        return cephDashboardService.overview();
    }

    @GetMapping("/cluster")
    @Operation(summary = "클러스터")
    public JsonNode cluster() {
        return cephDashboardService.clusterSummary();
    }

    @GetMapping("/health/minimal")
    @Operation(summary = "최소 헬스체크")
    public JsonNode healthMinimal() {
        return cephDashboardService.healthMinimal();
    }

    @GetMapping("/pools")
    @Operation(summary = "풀 목록")
    public JsonNode pools() {
        return cephDashboardService.pools();
    }

    @GetMapping("/osds")
    @Operation(summary = "OSD 목록")
    public JsonNode osds() {
        return cephDashboardService.osds();
    }

    @GetMapping("/monitors")
    @Operation(summary = "MON 목록")
    public JsonNode monitors() {
        return cephDashboardService.monitors();
    }

    @GetMapping("/cluster/hosts")
    @Operation(
            summary = "호스트 목록 (페이지네이션)",
            description = "Ceph Dashboard GET /api/host 프록시 — offset, limit, search, sort 파라미터 전달 (ceph-service-api 동일)"
    )
    public JsonNode clusterHosts(HttpServletRequest request) {
        return cephDashboardService.clusterHosts(toMultiValueMap(request.getParameterMap()));
    }

    @GetMapping("/cluster/osd")
    @Operation(
            summary = "OSD 목록 (페이지네이션)",
            description = "Ceph Dashboard GET /api/osd 프록시 — 쿼리(offset, limit 등) 전달 (ceph-service-api 동일)"
    )
    public JsonNode clusterOsd(HttpServletRequest request) {
        return cephDashboardService.clusterOsd(toMultiValueMap(request.getParameterMap()));
    }

    @GetMapping("/rbd/images")
    @Operation(
            summary = "RBD 이미지 목록 (페이지네이션)",
            description = "Ceph Dashboard GET /api/rbd/image/tab/image 프록시"
    )
    public JsonNode rbdImages(HttpServletRequest request) {
        return cephDashboardService.rbdImages(toMultiValueMap(request.getParameterMap()));
    }

    private static MultiValueMap<String, String> toMultiValueMap(Map<String, String[]> parameterMap) {
        LinkedMultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        parameterMap.forEach((key, values) -> {
            for (String value : values) {
                map.add(key, value);
            }
        });
        return map;
    }
}
