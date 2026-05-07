---
description: Stage, commit, and push current branch to GitHub (supports optional commit message argument)
---

현재 저장소의 변경사항을 GitHub로 푸시한다.

사용법:
- `/gitpush`
- `/gitpush fix: 호스트 API 오류 수정`

작업 절차:
1. `git status`로 변경 파일과 브랜치 상태를 확인한다.
2. 커밋할 변경이 없으면 사용자에게 "푸시할 변경사항 없음"을 알리고 종료한다.
3. 슬래시 커맨드 뒤에 전달된 텍스트(예: `/gitpush feat: add dashboard tab`)가 있으면 **그 전체 문자열을 커밋 메시지로 사용**한다.
4. 인자가 없으면 변경사항을 보고 기본 커밋 메시지를 만든다.
5. 커밋 메시지는 제목 1줄 + 필요시 본문 1~2문장으로 작성한다.
6. `git add -A` 후 커밋한다.
7. 현재 브랜치를 `origin`으로 푸시한다.
   - 업스트림이 없으면 `git push -u origin HEAD`
   - 업스트림이 있으면 `git push`
8. 완료 후 커밋 해시, 브랜치명, 푸시 결과를 짧게 보고한다.

주의:
- `--force`, `--no-verify`는 사용하지 않는다.
- `.env`, 자격증명 파일 등 민감정보가 포함되면 커밋 전에 경고한다.
