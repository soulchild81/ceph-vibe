# Ceph Vibe

[Ceph](https://docs.ceph.com/en/latest/install/) 및 [Ceph Dashboard](https://docs.ceph.com/en/latest/mgr/dashboard/) REST API를 Spring Boot 백엔드에서 호출하고, React UI에서 요약 정보를 보여 줍니다.

## 요구 사항

- JDK 25 (`JAVA_HOME` 권장)
- Node.js 20+ (프론트 개발 시)

## 백엔드

```bash
cd backend
export JAVA_HOME="$(brew --prefix openjdk)/libexec/openjdk.jdk/Contents/Home"   # 예시
export CEPH_DASHBOARD_BASE_URL="https://192.168.0.12:8443"   # 기본값과 같으면 생략 가능
export CEPH_DASHBOARD_USERNAME="your-user"
export CEPH_DASHBOARD_PASSWORD="your-password"
./gradlew bootRun
```

- API: `http://127.0.0.1:8080/api/v1/ceph/overview` 등  
- 페이지네이션 목록(ceph-service-api와 동일 업스트림 경로):  
  백엔드 `GET /api/v1/ceph/cluster/hosts` → Dashboard **`/api/host`**,  
  `GET /api/v1/ceph/cluster/osd` → **`/api/osd`**,  
  `GET /api/v1/ceph/rbd/images` → **`/api/rbd/image/tab/image`**  
  (쿼리 `offset`, `limit`, `search`, 반복 `sort` 전달). Accept 버전은 **`ceph.dashboard.api-version: "1.3"`** (기본값).
- Swagger UI: `http://127.0.0.1:8080/swagger-ui/index.html`
- 설정: `backend/src/main/resources/application.yml` — 기본 업스트림은 **`https://192.168.0.12:8443`** (Ceph Dashboard 기본 TLS 포트). 포트가 다르면 URL만 수정하면 된다.

## 프론트엔드

```bash
cd frontend
npm install
npm run dev
```

개발 서버는 `/api`를 `http://127.0.0.1:8080`으로 프록시합니다 (`vite.config.ts`).

## 문서

- 팀 역할: `docs/TEAM.md`
