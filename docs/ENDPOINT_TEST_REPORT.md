# 엔드포인트 테스트 리포트

**실행 일시:** 2026-05-07  
**프로젝트 경로:** `/Users/okestro/Documents/dev/my_test/ceph-vibe/backend`  
**기동 명령:** `JAVA_HOME`(OpenJDK 25) 설정 후 `./gradlew bootRun`  
**백엔드 베이스 URL:** `http://127.0.0.1:8080`  
**Ceph Dashboard 업스트림 (설정 반영):** `https://192.168.0.12:8443` (`application.yml` 의 `ceph.dashboard.base-url`)

## 1. 설정 변경 사항

| 항목 | 내용 |
|------|------|
| `ceph.dashboard.base-url` | `https://192.168.0.12:8443` 로 고정 (클러스터 mgr 노드 IP 반영) |
| `ceph.dashboard.api-version` | **`1.3`** — Accept `application/vnd.ceph.api.v1.3+json` (ceph-service-api·Dashboard 호환) |
| 업스트림 경로 | 호스트 **`/api/host`**, OSD(페이징 포함) **`/api/osd`** — `ceph-service-api` 와 동일 |
| 예외 처리 | `ResourceAccessException`(네트워크·연결 실패) → HTTP **502**, 메시지에 업스트림 연결 확인 안내 |

포트 **8443** 은 Dashboard TLS 기본값이다. 클러스터에서 `ceph mgr services` 로 실제 `dashboard` URL을 확인해, 다르면 `base-url` 전체를 바꾸면 된다.

## 2. 업스트림 직접 확인 (테스트 실행 환경)

실행 환경에서 Ceph 노드로 직접 접속 시도:

```text
curl -k https://192.168.0.12:8443/
→ 연결 실패 (Could not connect)
```

이 실행 환경은 사용자 LAN의 `192.168.0.12` 에 라우팅되지 않았을 수 있다. **동일한 PC에서 브라우저나 `curl` 로 Dashboard 가 열리는지** 먼저 확인하는 것이 좋다.

## 3. 요약

| 구분 | 결과 |
|------|------|
| 애플리케이션 기동 | 성공 (Tomcat 8080, Spring Boot 3.5.6, Java 25.0.2) |
| 헬스·문서·Swagger UI | 정상 응답 (HTTP 200) |
| Ceph 프록시 API (`/api/v1/ceph/*`) | **연결 불가** 시 HTTP **502** + 안내 메시지 (이번 실행에서는 업스트림 미연결) |

## 4. 테스트 결과 상세

| # | 메서드 | 경로 | HTTP | 응답 요약 |
|---|--------|------|------|-----------|
| 1 | GET | `/actuator/health` | **200** | `{"status":"UP"}` |
| 2 | GET | `/v3/api-docs` | **200** | OpenAPI JSON (`Ceph Vibe API`) |
| 3 | GET | `/swagger-ui/index.html` | **200** | Swagger UI |
| 4 | GET | `/api/v1/ceph/cluster` | **502** | `Ceph Dashboard에 연결할 수 없습니다. ceph.dashboard.base-url·네트워크·방화벽을 확인하세요.` |
| 5 | GET | `/api/v1/ceph/overview` | **502** | 동일 |

(동일 502는 `https://192.168.0.12:8443` 으로의 TCP 연결이 이 환경에서 이루어지지 않을 때의 결과다.)

## 5. 클러스터에 정상 붙었을 때 기대 동작

1. `192.168.0.12:8443` (또는 실제 Dashboard URL)에 PC에서 HTTPS 접속 가능  
2. `CEPH_DASHBOARD_USERNAME` / `CEPH_DASHBOARD_PASSWORD` 를 Dashboard 계정에 맞게 설정  
3. `GET /api/v1/ceph/overview` 등이 **HTTP 200** 및 Ceph JSON 본문 반환  

인증만 틀리면 업스트림이 **401** 을 주고, 백엔드는 `RestClientResponseException` 으로 **502** + 응답 본문 일부를 돌려줄 수 있다.

## 6. 권장 점검 (사용자 PC / 클러스터 측)

- 방화벽에서 **8443**(또는 사용 중인 Dashboard 포트) 인바운드 허용  
- Ceph에서 `ceph dashboard create-self-signed-cert` 등으로 TLS 구성 여부와 **포트** 확인  
- 사설 인증서: `ceph.dashboard.insecure-ssl: true` 유지 (기본값)

---

**테스트 도구:** `curl`  
**단위 테스트:** `./gradlew test` 통과 (`GlobalExceptionHandler` 변경 포함)
