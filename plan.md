# MozReminder 개발 계획

> spec.md 기반, 단순한 것부터 점진적으로 기능을 추가하는 방식으로 구성

---

## Phase 1 — Backend 기본 CRUD

**목표**: 리마인더 1개를 생성/조회/수정/삭제할 수 있는 최소 API

### 기술
- Spring Boot 4.0.1 + Spring Data JPA + H2 (in-memory)
- Lombok (`@Data`, `@Builder`, `@NoArgsConstructor`)
- `application.yml`에 H2/JPA 설정 (이미 완료)

### 작업 내용
1. `Reminder` Entity 생성 (리스트 연관 없이 단독)
   - `id`, `title`, `isCompleted` 필드만으로 시작
2. `ReminderRepository` (JpaRepository 상속)
3. `ReminderController` — REST API
   - `POST /api/reminders` — 생성
   - `GET /api/reminders` — 전체 조회
   - `PUT /api/reminders/{id}` — 수정
   - `PATCH /api/reminders/{id}/toggle` — 완료 토글
   - `DELETE /api/reminders/{id}` — 삭제
4. CORS 설정 (`WebMvcConfigurer`) — `http://localhost:3000` 허용
5. `./gradlew build` 통과 확인

### 산출물
```
src/main/java/moz/ai/reminder/
├── domain/Reminder.java
├── repository/ReminderRepository.java
├── controller/ReminderController.java
└── config/WebConfig.java
```

---

## Phase 2 — Frontend 최소 연동

**목표**: 리마인더 목록 표시 + 추가 + 완료 토글이 동작하는 최소 UI

### 기술
- Next.js (latest, App Router)
- TypeScript
- Tailwind CSS
- fetch API로 Backend 호출

### 작업 내용
1. `frontend/` 디렉토리에 Next.js 프로젝트 생성 (`npx create-next-app@latest`)
2. `lib/api.ts` — Backend API 호출 유틸
3. `app/page.tsx` — 단일 페이지
   - 리마인더 목록 표시
   - 제목 입력 → 추가
   - 체크박스 → 완료 토글
   - 삭제 버튼
4. 기본 Tailwind 스타일 (아직 Apple 디자인 아님, 동작 우선)

### 산출물
```
frontend/
├── app/layout.tsx, page.tsx
├── components/ReminderItem.tsx
└── lib/api.ts
```

---

## Phase 3 — Reminder 필드 확장

**목표**: 리마인더에 메모, 마감일, 우선순위 추가

### 기술
- JPA: `@Enumerated(EnumType.STRING)` (Priority)
- `LocalDate` (dueDate), `LocalDateTime` (completedAt, createdAt, updatedAt)
- JPA Auditing (`@CreatedDate`, `@LastModifiedDate`)

### 작업 내용

#### Backend
1. `Priority` Enum 생성 (`NONE`, `LOW`, `MEDIUM`, `HIGH`)
2. `Reminder` Entity에 필드 추가: `memo`, `dueDate`, `priority`, `completedAt`, `createdAt`, `updatedAt`
3. `ReminderRequest` / `ReminderResponse` DTO 분리
4. `ReminderService` 도입 (Controller에서 비즈니스 로직 분리)
5. 스마트 리스트용 조회 API 추가:
   - `GET /api/reminders/today`
   - `GET /api/reminders/scheduled`
   - `GET /api/reminders?completed=true`

#### Frontend
6. 리마인더 추가 폼 확장: 메모, 날짜, 우선순위 입력
7. 리마인더 항목에 부가 정보 표시 (메모 미리보기, 마감일, 우선순위 느낌표)
8. 인라인 편집 기능

### 산출물
```
Backend 추가/변경:
├── domain/Priority.java
├── dto/ReminderRequest.java
├── dto/ReminderResponse.java
└── service/ReminderService.java

Frontend 추가/변경:
├── components/AddReminder.tsx (확장)
└── components/ReminderItem.tsx (확장)
```

---

## Phase 4 — 리스트(ReminderList) 기능

**목표**: 리마인더를 리스트별로 분류

### 기술
- JPA: `@ManyToOne` / `@OneToMany` 연관관계
- Cascade (`CascadeType.ALL`, `orphanRemoval = true`)
- `data.sql` — 기본 리스트 초기 데이터

### 작업 내용

#### Backend
1. `ReminderList` Entity 생성 (`id`, `name`, `color`, `isDefault`, `createdAt`, `updatedAt`)
2. `Reminder` ↔ `ReminderList` 연관관계 설정 (`@ManyToOne`)
3. `ReminderListRepository`, `ReminderListService`, `ReminderListController`
   - `GET /api/lists` — 전체 리스트 조회 (리마인더 카운트 포함)
   - `POST /api/lists` — 리스트 생성
   - `PUT /api/lists/{id}` — 리스트 수정
   - `DELETE /api/lists/{id}` — 삭제 (기본 리스트 보호)
4. `ReminderController`에 `?listId=` 필터 추가
5. `data.sql`로 기본 리스트 "미리 알림" 자동 생성

#### Frontend
6. 사이드바 컴포넌트 (`Sidebar.tsx`) — 리스트 목록 표시
7. 리스트 선택 → 해당 리스트의 리마인더만 표시
8. 리스트 추가/편집 UI (이름 + 색상 팔레트)
9. 2-column 레이아웃 (사이드바 + 메인)

### 산출물
```
Backend 추가:
├── domain/ReminderList.java
├── repository/ReminderListRepository.java
├── service/ReminderListService.java
├── controller/ReminderListController.java
├── dto/ReminderListRequest.java
├── dto/ReminderListResponse.java
└── resources/data.sql

Frontend 추가:
├── components/Sidebar.tsx
├── components/ListForm.tsx
└── components/ColorPicker.tsx
```

---

## Phase 5 — 스마트 리스트

**목표**: 오늘 / 예정 / 전체 / 완료됨 필터 뷰

### 기술
- JPA: `@Query` 커스텀 쿼리 또는 Query Method naming
- Frontend: 클라이언트 라우팅 (URL 파라미터 또는 상태)

### 작업 내용

#### Backend
1. `ReminderRepository`에 쿼리 메서드 추가:
   - `findByDueDateAndIsCompleted(LocalDate.now(), false)` — 오늘
   - `findByDueDateIsNotNullAndIsCompletedOrderByDueDate(false)` — 예정
   - `findByIsCompleted(false)` — 전체
   - `findByIsCompleted(true)` — 완료됨
2. 각 스마트 리스트의 카운트 API (사이드바 카드 숫자용)

#### Frontend
3. 사이드바 상단에 스마트 리스트 2x2 카드 그리드
4. 카드 클릭 → 필터된 리마인더 목록 표시
5. 각 카드에 실시간 카운트 표시

### 산출물
```
Frontend 추가:
├── components/SmartListCard.tsx
└── components/SmartListGrid.tsx
```

---

## Phase 6 — Apple Reminders UI/UX

**목표**: Apple Reminders 앱과 최대한 유사한 비주얼 완성

### 기술
- Tailwind CSS: 커스텀 색상, backdrop-blur, transition
- CSS: `@keyframes`, `transition`, `backdrop-filter`
- 시스템 폰트 스택: `-apple-system, BlinkMacSystemFont, "Segoe UI"`

### 작업 내용
1. **색상 시스템 적용**: Apple 팔레트 (#F2F2F7 배경, #007AFF 액센트 등)
2. **사이드바**: 반투명 배경 + backdrop-blur, 280px 고정폭
3. **스마트 리스트 카드**: 둥근 흰색 카드, 아이콘 원형 배경, 카운트 표시
4. **리마인더 항목 재디자인**:
   - 원형 체크 버튼 (리스트 색상 테두리, 26px)
   - 제목 17px + 메모/날짜 14px 2행 구조
   - 우선순위 느낌표 (!, !!, !!!)
   - 구분선 (좌측 58px 여백)
5. **인라인 추가 영역**: `+ 새로운 미리 알림` 하단 고정, 옵션 바
6. **빈 상태**: 중앙 아이콘 + "미리 알림 없음" 텍스트
7. **리스트 헤더**: 리스트명 bold 34px, 리스트 색상

### 산출물
```
Frontend 변경:
├── tailwind.config.ts (커스텀 색상 추가)
├── app/globals.css (폰트, 기본 스타일)
└── components/* (전체 스타일 리팩토링)
```

---

## Phase 7 — 애니메이션 & 반응형

**목표**: 부드러운 인터랙션 + 모바일 대응

### 기술
- CSS transitions / `@keyframes`
- Tailwind: `transition-all`, `duration-*`, `ease-*`
- Media queries: `lg:` (1024px), `md:` (768px)

### 작업 내용

#### 애니메이션
1. 완료 토글: 원형 → 체크마크 채움 (300ms ease-out)
2. 완료 항목 fade-out + 높이 축소 (500ms, 300ms delay)
3. 리스트 전환: 메인 영역 fade + 슬라이드 (200ms)
4. 새 리마인더 추가: expand 애니메이션 (250ms)
5. 호버: 배경색 전환 (150ms)

#### 반응형
6. 데스크톱 (>=1024px): 사이드바 + 메인 나란히
7. 태블릿 (768–1023px): 사이드바 축소 (아이콘만)
8. 모바일 (<768px): 사이드바 숨김, 햄버거 메뉴 토글

### 산출물
```
Frontend 추가/변경:
├── components/MobileNav.tsx
└── components/* (애니메이션 추가)
```

---

## 실행 요약

| Phase | 핵심 | Backend | Frontend |
|-------|------|---------|----------|
| 1 | 최소 API | Reminder CRUD + CORS | — |
| 2 | 최소 UI | — | 목록 + 추가 + 토글 |
| 3 | 필드 확장 | memo, date, priority, DTO, Service | 폼/항목 확장 |
| 4 | 리스트 분류 | ReminderList Entity, 연관관계 | 사이드바, 2-column |
| 5 | 스마트 리스트 | 필터 쿼리, 카운트 | 카드 그리드, 필터 뷰 |
| 6 | Apple UI | — | 색상, 레이아웃, 디자인 |
| 7 | 인터랙션 | — | 애니메이션, 반응형 |

각 Phase 완료 시 `./gradlew build` + `npm run build` + 브라우저 동작 확인 후 다음 Phase 진행.
