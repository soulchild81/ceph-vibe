# Ceph Vibe 협업 역할 (4인 팀)

참조: `/Users/okestro/Documents/doc/Ceph_vibe.md` 과제 범위에 맞춘 역할 분담 초안입니다.

## 팀장

- 범위·일정·리스크 관리, Ceph 클러스터·네트워크 접근(방화벽, Dashboard URL) 확보
- 백엔드–프론트 API 계약(`/api/v1/ceph/*`)과 배포 환경(프록시, TLS, 시크릿) 조율
- 스테이징 Ceph Dashboard 계정·권한과 운영 보안(비밀은 저장소에 두지 않음) 검토

## 백엔드

- Spring Boot(`ceph-vibe/backend`): Ceph Dashboard REST 연동, JWT 로그인·프록시, 예외·Swagger
- `ceph.dashboard.*` 설정 및 `CEPH_DASHBOARD_*` 환경 변수 문서화
- Ceph API 버전(`Accept: application/vnd.ceph.api.v…`)과 실제 클러스터 버전 호환 확인

## 프론트엔드

- Vite React(`ceph-vibe/frontend`): `/api` 프록시, overview 호출, 로딩·에러·재시도
- 백엔드 스키마 변경 시 타입·UI 동기화, 성능(불필요한 폴링 지양)

## UI

- Ceph Dashboard·제공 UI 참고한 정보 구조(클러스터·헬스·풀·OSD·MON)와 다크 톤·카드 레이아웃
- 접근성(대비, 포커스, 에러 메시지 가독성), 반응형 그리드

## 공통

- 팀 논의·채팅 요약은 `docs/chatlogs/`에 날짜별로 남길 수 있다(형식은 `docs/chatlogs/README.md` 참고). 민감·내부만 공유할 내용은 `docs/chatlogs/local/`에 두면 Git에 올라가지 않는다.
- 이 저장소에는 계정·비밀번호·토큰을 커밋하지 않는다.
- 로컬 실행 시 JDK 25와 `JAVA_HOME` 정렬, Gradle은 wrapper(`gradle-9.5.0`) 사용을 권장한다.
