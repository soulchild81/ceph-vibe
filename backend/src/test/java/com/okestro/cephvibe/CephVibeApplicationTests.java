package com.okestro.cephvibe;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "ceph.dashboard.base-url=https://127.0.0.1:8443",
        "ceph.dashboard.username=demo",
        "ceph.dashboard.password=demo",
        "ceph.dashboard.insecure-ssl=true",
        "ceph.dashboard.api-version=1.3"
})
class CephVibeApplicationTests {

    @Test
    @DisplayName("애플리케이션 컨텍스트가 기동된다")
    void contextLoads() {
    }
}
