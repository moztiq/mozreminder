# MozReminder PRD — Apple Reminder Web Clone

## 1. 개요

Apple Reminder 앱의 핵심 기능을 웹으로 구현한다.
개인용 할 일 관리 웹 애플리케이션으로, 리마인더 생성/관리/완료 처리와 리스트 기반 분류를 제공한다.

## 2. 기술 스택

| 레이어 | 기술 | 비고 |
|--------|------|------|
| Backend | Spring Boot 4.0.1, Java 25 | REST API 서버 |
| ORM | Spring Data JPA | Entity/Repository |
| DB | H2 (in-memory) | 개발용, 추후 교체 가능 |
| Frontend | Next.js (latest) | App Router, React 19 |
| 스타일 | Tailwind CSS | Apple-like 미니멀 UI |
| 통신 | REST API (JSON) | Backend ↔ Frontend |

## 3. 핵심 기능 (MVP Scope)

### 3.1 리마인더 (Reminder)

| 기능 | 설명 |
|------|------|
| 생성 | 제목 필수, 메모/마감일/우선순위 선택 |
| 조회 | 리스트별 조회, 전체 조회 |
| 수정 | 제목, 메모, 마감일, 우선순위 인라인 편집 |
| 완료/미완료 토글 | 체크박스로 완료 상태 전환 |
| 삭제 | 리마인더 삭제 |
| 우선순위 | 없음 / 낮음 / 보통 / 높음 (4단계) |
| 마감일 | 날짜 선택 (시간은 MVP에서 제외) |

### 3.2 리스트 (ReminderList)

| 기능 | 설명 |
|------|------|
| 생성 | 이름, 색상(테마컬러) 지정 |
| 수정 | 이름, 색상 변경 |
| 삭제 | 리스트 삭제 시 소속 리마인더도 삭제 |
| 기본 리스트 | "미리 알림" 기본 리스트 1개 (삭제 불가) |

### 3.3 스마트 리스트 (읽기 전용, 필터 기반)

| 이름 | 필터 조건 |
|------|-----------|
| 오늘 | 마감일이 오늘인 미완료 리마인더 |
| 예정 | 마감일이 있는 미완료 리마인더 (날짜순) |
| 전체 | 모든 미완료 리마인더 |
| 완료됨 | 완료된 리마인더 |

## 4. 데이터 모델

### ReminderList
```
id          : Long (PK, auto)
name        : String (not null)
color       : String (hex, default "#007AFF")
isDefault   : Boolean (default false)
createdAt   : LocalDateTime
updatedAt   : LocalDateTime
```

### Reminder
```
id          : Long (PK, auto)
title       : String (not null)
memo        : String (nullable)
dueDate     : LocalDate (nullable)
priority    : Enum [NONE, LOW, MEDIUM, HIGH]
isCompleted : Boolean (default false)
completedAt : LocalDateTime (nullable)
listId      : Long (FK → ReminderList)
createdAt   : LocalDateTime
updatedAt   : LocalDateTime
```

## 5. API 설계

### 리스트 API
```
GET    /api/lists              — 전체 리스트 조회
POST   /api/lists              — 리스트 생성
PUT    /api/lists/{id}         — 리스트 수정
DELETE /api/lists/{id}         — 리스트 삭제
```

### 리마인더 API
```
GET    /api/reminders              — 전체 리마인더 조회 (?listId=&completed=)
GET    /api/reminders/today        — 오늘 마감 리마인더
GET    /api/reminders/scheduled    — 예정된 리마인더
POST   /api/reminders              — 리마인더 생성
PUT    /api/reminders/{id}         — 리마인더 수정
PATCH  /api/reminders/{id}/toggle  — 완료 상태 토글
DELETE /api/reminders/{id}         — 리마인더 삭제
```

## 6. UI/UX 디자인 — Apple Reminders 클론

### 6.1 디자인 원칙
- Apple Reminders macOS/iOS 앱의 룩앤필을 최대한 충실히 재현
- SF Pro 폰트 대신 시스템 폰트 스택 (`-apple-system, BlinkMacSystemFont, "Segoe UI"`) 사용
- Apple의 시그니처 요소: 반투명 사이드바, 부드러운 그림자, 큰 라운드 코너, 미니멀한 여백

### 6.2 색상 시스템 (Apple 기본 팔레트)
```
배경:        #F2F2F7 (연한 그레이, iOS system grouped background)
사이드바 배경: rgba(242,242,247,0.8) + backdrop-blur (반투명 효과)
카드 배경:    #FFFFFF
텍스트 1차:   #1C1C1E
텍스트 2차:   #8E8E93 (systemGray)
구분선:       #C6C6C8 (systemGray4)
액센트 블루:  #007AFF (systemBlue)
```

리스트 색상 프리셋 (Apple 기본):
```
빨강 #FF3B30 | 주황 #FF9500 | 노랑 #FFCC00 | 초록 #34C759
하늘 #5AC8FA | 파랑 #007AFF | 남색 #5856D6 | 보라 #AF52DE
핑크 #FF2D55 | 갈색 #A2845E | 회색 #8E8E93
```

### 6.3 레이아웃 구조

```
┌──────────────────────────────────────────────────────────────────┐
│  (전체 배경: #F2F2F7)                                             │
│                                                                  │
│  ┌─ 사이드바 (280px) ─────┐  ┌─ 메인 영역 ────────────────────┐  │
│  │  (반투명 배경 + blur)    │  │                                │  │
│  │                         │  │  리스트명 (bold, 34px, 리스트색) │  │
│  │  ┌─ 스마트 리스트 그리드 ─┐ │  │  ────────────────────────────  │  │
│  │  │ ┌──────┐ ┌──────┐  │ │  │                                │  │
│  │  │ │🔵 오늘│ │📅 예정│  │ │  │  ○  리마인더 제목               │  │
│  │  │ │   3  │ │   5  │  │ │  │     메모 텍스트  ·  내일         │  │
│  │  │ ├──────┤ ├──────┤  │ │  │  ────────────────────────────  │  │
│  │  │ │📋 전체│ │✓ 완료 │  │ │  │  ○  리마인더 제목          !!!  │  │
│  │  │ │  12  │ │   8  │  │ │  │  ────────────────────────────  │  │
│  │  │ └──────┘ └──────┘  │ │  │  ●  완료된 리마인더 ~~취소선~~   │  │
│  │  └────────────────────┘ │  │  ────────────────────────────  │  │
│  │                         │  │                                │  │
│  │  내 목록                 │  │                                │  │
│  │  ──────────────────     │  │                                │  │
│  │  🔴  쇼핑 목록      3   │  │                                │  │
│  │  🔵  업무          7   │  │                                │  │
│  │  🟢  개인          2   │  │  ┌────────────────────────────┐│  │
│  │                         │  │  │ + 새로운 미리 알림          ││  │
│  │  ┌───────────────────┐  │  │  └────────────────────────────┘│  │
│  │  │  + 목록 추가       │  │  │                                │  │
│  │  └───────────────────┘  │  └────────────────────────────────┘  │
│  └─────────────────────────┘                                     │
└──────────────────────────────────────────────────────────────────┘
```

### 6.4 스마트 리스트 카드 (2x2 그리드)

Apple Reminders의 상단 스마트 리스트를 카드 형태 그리드로 배치:
- 각 카드: 라운드 사각형 (border-radius: 12px), 흰색 배경, 미세한 그림자
- 좌상단: 아이콘 (원형 배경 + SF Symbol 스타일)
- 우상단: 카운트 (bold, 28px)
- 하단: 라벨 (14px, gray)

| 카드 | 아이콘 배경 | 아이콘 |
|------|-----------|--------|
| 오늘 | #007AFF | 달력 (오늘 날짜 표시) |
| 예정 | #FF3B30 | 캘린더 |
| 전체 | #1C1C1E | 서류함 |
| 완료됨 | #8E8E93 | 체크마크 |

### 6.5 리마인더 항목 디자인

각 리마인더 행 구조:
```
┌─────────────────────────────────────────────────────┐
│  ○   리마인더 제목                        !!!  │
│      메모 한 줄 미리보기  ·  7월 20일               │
└─────────────────────────────────────────────────────┘
```

- **완료 원형 버튼**: 빈 원형 (26px), 리스트 테마 색상 테두리. 호버 시 살짝 채워짐
- **완료 시**: 원이 리스트 색상으로 채워지며 체크마크 표시, 제목에 취소선 + 회색 처리, 0.5초 후 fade-out 애니메이션으로 목록에서 사라짐
- **제목**: 17px, regular weight, #1C1C1E
- **부가 정보 행**: 14px, #8E8E93, 메모 미리보기 · 마감일 (가운뎃점으로 구분)
- **우선순위 표시**: 제목 우측에 느낌표 (리스트 색상) — LOW: `!`, MEDIUM: `!!`, HIGH: `!!!`
- **행 구분선**: 좌측 여백 58px부터 시작하는 얇은 선 (#C6C6C8, 0.5px)

### 6.6 인라인 추가/편집

**새 리마인더 추가** (하단 고정):
- `+ 새로운 미리 알림` 텍스트 (액센트 블루), 클릭 시 인라인 입력 필드 활성화
- 입력 필드 활성 시 아래에 옵션 바 표시:
  ```
  ┌─────────────────────────────────────────────────┐
  │  ○   [제목 입력...]                              │
  │      [메모 입력...]                              │
  │  📅 날짜  ⚑ 우선순위                             │
  └─────────────────────────────────────────────────┘
  ```
- 날짜 선택: 네이티브 date picker 또는 Apple 스타일 캘린더 팝오버
- 우선순위 선택: 드롭다운 (없음/낮음/보통/높음)
- Enter로 저장, Escape로 취소

**리마인더 편집**:
- 리마인더 클릭 시 인라인으로 편집 모드 전환 (Apple처럼 별도 모달/페이지 없이)
- 편집 중 외부 클릭 또는 Enter로 저장

### 6.7 사이드바 리스트 항목

```
┌─────────────────────────────┐
│  ● 리스트 이름          12  │ ← 색상 원형 (12px) + 이름 + 카운트
└─────────────────────────────┘
```

- 선택된 리스트: 배경 하이라이트 (#007AFF/10%, border-radius: 8px)
- 호버: 살짝 밝은 배경
- 리스트 추가 버튼: 하단 고정, `+ 목록 추가` (accent blue)
- 리스트 추가/편집 시: 이름 입력 + 색상 팔레트 (11색 원형 버튼 가로 배열)

### 6.8 애니메이션 & 인터랙션

| 인터랙션 | 애니메이션 | 타이밍 |
|----------|-----------|--------|
| 완료 토글 | 원형 → 체크마크 채움 (scale + opacity) | 300ms ease-out |
| 완료 항목 사라짐 | fade-out + 높이 축소 | 500ms, 300ms delay |
| 리스트 전환 | 메인 영역 fade + 슬라이드 | 200ms ease |
| 새 리마인더 추가 | 높이 0 → expand | 250ms ease-out |
| 리마인더 삭제 | 좌로 swipe 또는 fade-out + collapse | 300ms |
| 호버 효과 | 배경색 전환 | 150ms ease |
| 사이드바 카드 호버 | 미세한 scale(1.02) + 그림자 강화 | 200ms ease |

### 6.9 반응형 브레이크포인트

| 화면 | 너비 | 동작 |
|------|------|------|
| 데스크톱 | >= 1024px | 사이드바 + 메인 영역 나란히 표시 |
| 태블릿 | 768–1023px | 사이드바 축소 (아이콘만), 메인 영역 확장 |
| 모바일 | < 768px | 사이드바 숨김, 햄버거 메뉴로 토글. 전체 화면 리스트 → 리마인더 네비게이션 |

### 6.10 빈 상태 (Empty State)

리마인더가 없는 리스트 선택 시:
- 중앙에 큰 아이콘 (연한 회색, 리스트 타입에 맞는 아이콘)
- 아래에 `미리 알림 없음` 텍스트 (20px, #8E8E93)
- Apple Reminders와 동일한 여백감

## 7. 프로젝트 구조

```
claude-reminder/
├── src/main/java/moz/ai/reminder/    # Spring Boot Backend
│   ├── domain/
│   │   ├── Reminder.java              # Entity
│   │   └── ReminderList.java          # Entity
│   ├── repository/
│   │   ├── ReminderRepository.java
│   │   └── ReminderListRepository.java
│   ├── service/
│   │   ├── ReminderService.java
│   │   └── ReminderListService.java
│   ├── controller/
│   │   ├── ReminderController.java
│   │   └── ReminderListController.java
│   └── dto/
│       ├── ReminderRequest.java
│       ├── ReminderResponse.java
│       ├── ReminderListRequest.java
│       └── ReminderListResponse.java
│
├── frontend/                          # Next.js Frontend
│   ├── app/
│   │   ├── layout.tsx
│   │   └── page.tsx
│   ├── components/
│   │   ├── Sidebar.tsx
│   │   ├── ReminderList.tsx
│   │   ├── ReminderItem.tsx
│   │   └── AddReminder.tsx
│   └── lib/
│       └── api.ts                     # API 호출 유틸
│
├── build.gradle.kts
└── application.yml
```

## 8. MVP 제외 항목 (향후 고려)

- 사용자 인증/로그인
- 리마인더 시간 알림 (푸시/이메일)
- 하위 작업 (subtask)
- 태그/플래그
- 반복 리마인더
- 드래그 앤 드롭 정렬
- 리스트 간 리마인더 이동
- 검색
- 다크 모드

## 9. 개발 순서

1. **Phase 1 — Backend API**: Entity, Repository, Service, Controller, CORS 설정
2. **Phase 2 — Frontend 기본**: Next.js 프로젝트 셋업, API 연동, 리스트/리마인더 CRUD UI
3. **Phase 3 — UI 완성**: Apple-like 디자인, 애니메이션, 반응형 레이아웃
