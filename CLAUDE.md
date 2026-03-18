# MozReminder 코딩 관례

## 프로젝트 개요
- Apple Reminders 웹 클론 (Backend: Spring Boot, Frontend: Next.js)
- 상세 스펙: `spec.md`, 개발 계획: `plan.md`, 작업 체크리스트: `tasks.md`

## 테스트 규칙

### 도메인 테스트 (`domain/`)
- **순수 단위 테스트** — JPA/Spring 컨텍스트 사용 금지

### Service 테스트 (`service/`)
- **`@SpringBootTest` + `@Transactional` 통합 테스트** — Mock 사용 금지
- 실제 DB(H2)와 연동하여 검증

### 공통
- **기능 추가/수정 시 반드시 테스트도 함께 작성**

## Service 규칙
- **인터페이스**: `service/ports/inp/` 패키지에 위치 (예: `service/ports/inp/ReminderListService`)
- **구현 클래스**: `service/` 패키지에 `Default` 접두사 (예: `service/DefaultReminderListService`)
