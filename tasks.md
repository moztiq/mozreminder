# MozReminder 작업 체크리스트

---

## Phase 1 — Backend 기본 CRUD

- [x] 1-1. `Reminder` Entity 생성 (`id`, `title`, `isCompleted`)
- [x] 1-2. `ReminderRepository` 생성 (JpaRepository 상속)
- [x] 1-3. `ReminderController` — `POST /api/reminders` 생성 API
- [x] 1-4. `ReminderController` — `GET /api/reminders` 전체 조회 API
- [x] 1-5. `ReminderController` — `PUT /api/reminders/{id}` 수정 API
- [x] 1-6. `ReminderController` — `PATCH /api/reminders/{id}/toggle` 완료 토글 API
- [x] 1-7. `ReminderController` — `DELETE /api/reminders/{id}` 삭제 API
- [x] 1-8. `WebConfig` — CORS 설정 (`localhost:3000` 허용)
- [x] 1-9. `./gradlew build` 통과 확인

---

## Phase 2 — Frontend 최소 연동

- [x] 2-1. `frontend/` Next.js 프로젝트 생성 (App Router, TypeScript, Tailwind)
- [x] 2-2. `lib/api.ts` — Backend API 호출 유틸 (fetch wrapper)
- [x] 2-3. `components/ReminderItem.tsx` — 리마인더 항목 컴포넌트
- [x] 2-4. `app/page.tsx` — 리마인더 목록 표시
- [x] 2-5. `app/page.tsx` — 제목 입력 → 리마인더 추가
- [x] 2-6. `app/page.tsx` — 체크박스 → 완료 토글
- [x] 2-7. `app/page.tsx` — 삭제 버튼
- [x] 2-8. Backend + Frontend 연동 동작 확인

---

## Phase 3 — Reminder 필드 확장

### Backend
- [x] 3-1. `Priority` Enum 생성 (`NONE`, `LOW`, `MEDIUM`, `HIGH`)
- [x] 3-2. `Reminder` Entity 필드 추가 (`memo`, `dueDate`, `priority`, `completedAt`, `createdAt`, `updatedAt`)
- [x] 3-3. JPA Auditing 설정 (`@EnableJpaAuditing`, `@CreatedDate`, `@LastModifiedDate`)
- [x] 3-4. `ReminderRequest` DTO 생성
- [x] 3-5. `ReminderResponse` DTO 생성
- [x] 3-6. `ReminderService` 도입 (Controller → Service 비즈니스 로직 분리)
- [x] 3-7. `GET /api/reminders/today` — 오늘 마감 리마인더 API
- [x] 3-8. `GET /api/reminders/scheduled` — 예정된 리마인더 API
- [x] 3-9. `GET /api/reminders?completed=true` — 완료 필터 API

### Frontend
- [x] 3-10. `AddReminder.tsx` — 메모, 날짜, 우선순위 입력 폼
- [x] 3-11. `ReminderItem.tsx` — 메모 미리보기, 마감일, 우선순위 표시
- [x] 3-12. `ReminderItem.tsx` — 인라인 편집 기능

---

## Phase 4 — 리스트(ReminderList) 기능

### Backend
- [x] 4-1. `ReminderList` Entity 생성 (`id`, `name`, `color`, `isDefault`, `createdAt`, `updatedAt`)
- [x] 4-2. `Reminder` ↔ `ReminderList` 연관관계 설정 (`@ManyToOne`)
- [x] 4-3. `ReminderListRepository` 생성
- [x] 4-4. `ReminderListService` 생성
- [x] 4-5. `ReminderListController` — `GET /api/lists` (리마인더 카운트 포함)
- [x] 4-6. `ReminderListController` — `POST /api/lists`
- [x] 4-7. `ReminderListController` — `PUT /api/lists/{id}`
- [x] 4-8. `ReminderListController` — `DELETE /api/lists/{id}` (기본 리스트 삭제 방지)
- [x] 4-9. `ReminderController` — `?listId=` 필터 추가
- [x] 4-10. `data.sql` — 기본 리스트 "미리 알림" 초기 데이터
- [x] 4-11. `ReminderListRequest` / `ReminderListResponse` DTO

### Frontend
- [x] 4-12. `Sidebar.tsx` — 리스트 목록 표시
- [x] 4-13. 리스트 선택 → 해당 리스트 리마인더만 표시
- [x] 4-14. `ListForm.tsx` — 리스트 추가/편집 (이름 입력)
- [x] 4-15. `ColorPicker.tsx` — 색상 팔레트 (11색)
- [x] 4-16. 2-column 레이아웃 (사이드바 280px + 메인)

---

## Phase 5 — 스마트 리스트

### Backend
- [ ] 5-1. `ReminderRepository` — 오늘 마감 쿼리 메서드
- [ ] 5-2. `ReminderRepository` — 예정 리마인더 쿼리 메서드 (날짜순 정렬)
- [ ] 5-3. `ReminderRepository` — 전체/완료 필터 쿼리 메서드
- [ ] 5-4. 스마트 리스트 카운트 API (`GET /api/reminders/counts`)

### Frontend
- [ ] 5-5. `SmartListCard.tsx` — 스마트 리스트 카드 컴포넌트
- [ ] 5-6. `SmartListGrid.tsx` — 2x2 카드 그리드 배치
- [ ] 5-7. 카드 클릭 → 필터된 리마인더 목록 표시
- [ ] 5-8. 카드에 실시간 카운트 표시

---

## Phase 6 — Apple Reminders UI/UX

- [ ] 6-1. `tailwind.config.ts` — Apple 색상 팔레트 등록 (#F2F2F7, #007AFF, #1C1C1E 등)
- [ ] 6-2. `globals.css` — 시스템 폰트 스택, 기본 배경색
- [ ] 6-3. 사이드바 — 반투명 배경 + `backdrop-blur`, 280px 고정
- [ ] 6-4. 스마트 리스트 카드 — 둥근 흰색 카드, 원형 아이콘, 카운트
- [ ] 6-5. 리마인더 항목 — 원형 체크 버튼 (리스트 색상 테두리, 26px)
- [ ] 6-6. 리마인더 항목 — 제목 17px + 메모/날짜 14px 2행 구조
- [ ] 6-7. 리마인더 항목 — 우선순위 느낌표 (!, !!, !!!)
- [ ] 6-8. 리마인더 항목 — 구분선 (좌측 58px 여백, 0.5px)
- [ ] 6-9. 인라인 추가 — `+ 새로운 미리 알림` 하단 고정 + 옵션 바
- [ ] 6-10. 빈 상태 — 중앙 아이콘 + "미리 알림 없음" 텍스트
- [ ] 6-11. 리스트 헤더 — 리스트명 bold 34px, 리스트 색상

---

## Phase 7 — 애니메이션 & 반응형

### 애니메이션
- [ ] 7-1. 완료 토글 — 원형 → 체크마크 채움 (300ms ease-out)
- [ ] 7-2. 완료 항목 — fade-out + 높이 축소 (500ms, 300ms delay)
- [ ] 7-3. 리스트 전환 — 메인 영역 fade + 슬라이드 (200ms)
- [ ] 7-4. 새 리마인더 추가 — expand 애니메이션 (250ms)
- [ ] 7-5. 호버 — 배경색 전환 (150ms)

### 반응형
- [ ] 7-6. 데스크톱 (>=1024px) — 사이드바 + 메인 나란히
- [ ] 7-7. 태블릿 (768–1023px) — 사이드바 축소 (아이콘만)
- [ ] 7-8. 모바일 (<768px) — 사이드바 숨김 + 햄버거 메뉴
- [ ] 7-9. `MobileNav.tsx` — 모바일 네비게이션 컴포넌트
