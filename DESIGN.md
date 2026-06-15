---
omd: 0.1
brand: 가계부 (Kakeibo)
bootstrapped_from: toss
bootstrapped_at: "2026-06-12"
---

# Design System Inspiration of Toss (토스)

> 가계부(Kakeibo) — 개인용 식비·생활비 자동 가계부 Android 앱(Jetpack Compose)의
> 디자인 기준. TDS(toss) 레퍼런스의 톤과 토큰을 보존한 변형본. px 값은 Compose에서 dp/sp로 1:1 매핑한다.

## 1. Visual Theme & Atmosphere

가계부는 결제 알림으로 저절로 기록되는 개인 금융 인터페이스다 -- calm, confident, and deceptively simple. 화면은 깨끗한 흰 캔버스(`#ffffff`) 위에 짙은 차콜 헤딩(`#191f28`), 그리고 모든 인터랙티브 요소를 담당하는 시그니처 블루(`#3182f6`)로 구성된다. 차갑고 관료적인 은행 블루가 아니라, "당신의 지출은 잘 기록되고 있고, 우리는 그걸 쉽게 보여준다"라고 말하는 밝고 낙관적인 cerulean이다.

타이포그래피는 조용한 주인공이다. 한글과 숫자·라틴 문자가 광학적으로 균형 잡히도록 시스템 기본 한글 폰트 스택(Pretendard 또는 Noto Sans KR 계열)을 쓰고, 금액·퍼센트·쉼표 같은 금융 기호의 가독성을 우선한다. 여러 굵기가 있어도 UI는 절제해서 400, 600, 700 세 가지만 쓴다. 금액 표시는 고정폭(tabular) 숫자를 쓴다 -- 맥락이 모드를 결정한다.

시각적으로 이 앱을 규정하는 것은 색의 일관성이다. 같은 단계의 색은 색상(hue)이 달라도 동일한 시각적 무게를 갖는다. blue-500, red-500, green-500이 같은 무게로 보이기 때문에 식비/생활비/기타의 시맨틱 컬러링이 수동 보정 없이 일관된다.

**Key Characteristics:**
- Toss Blue (`#3182f6`)를 유일한 인터랙티브 컬러로 -- bright, optimistic, trustworthy
- 한글-라틴 광학 균형과 tabular 숫자를 갖춘 폰트 스택
- 지각적 균일성을 갖춘 컬러 스케일
- 따뜻한 언더톤의 10단계 그레이 스케일 (grey50-grey900)
- 3단 토큰 구조: primitive → semantic → component
- 최소한의 섀도 시스템 -- 신뢰는 깊이가 아니라 명료함에서 온다
- 375px(dp) 기준 모바일 퍼스트

## 2. Color Palette & Roles

### Primary
- **Toss Blue** (`#3182f6`): `blue500`. 인터랙티브 컬러 -- CTA, 링크, 활성 상태, 선택 하이라이트. 탭 가능한 모든 요소의 기본.
- **Blue Hover** (`#2272eb`): `blue600`. blue500 요소의 pressed 상태.
- **Blue Light** (`#e8f3ff`): `blue50`. 안내성 배경, 옅은 블루 서피스.
- **Pure White** (`#ffffff`): `background`, `layeredBackground`. 페이지 배경, 카드 서피스.
- **Dark Charcoal** (`#191f28`): `grey900`. 헤딩, 가장 강한 텍스트. 옅은 블루 언더톤의 따뜻한 near-black.

### Brand (Logo/Marketing Only)
- **Brand Blue** (`#0064FF`): 브랜드/런처 아이콘 전용 -- UI blue500과 구분.
- **Brand Gray** (`#202632`): 보조 브랜드 컬러.

### Semantic
- **Error Red** (`#f04452`): `red500`. 오류 상태, 파괴적 액션(삭제), 승인취소 표시.
- **Success Green** (`#03b26c`): `green500`. 식비 카테고리 뱃지, 완료 확인.
- **Warning Orange** (`#fe9800`): `orange500`. 미분류(기타) 주의 표시, 확인 필요 상태.
- **Caution Yellow** (`#ffc342`): `yellow500`. 부드러운 경고, 하이라이트.
- **Info Teal** (`#18a5a5`): `teal500`. 생활비 카테고리 액센트, 보조 분류.
- **Premium Purple** (`#a234c7`): `purple500`. 예약 -- 현재 미사용.

### Neutral Scale
- **Grey 50** (`#f9fafb`): 가장 옅은 그레이, `greyBackground` 서피스.
- **Grey 100** (`#f2f4f6`): 보조 배경, 카드 필, 비활성 서피스.
- **Grey 200** (`#e5e8eb`): 기본 보더, 디바이더, 인풋 배경.
- **Grey 400** (`#b0b8c1`): 플레이스홀더, 비활성 아이콘.
- **Grey 500** (`#8b95a1`): 캡션, 보조 라벨 (수신 시각·출처 표기).
- **Grey 600** (`#6b7684`): 본문, 설명, 메타데이터.
- **Grey 700** (`#4e5968`): 강조 본문, 서브 헤딩.
- **Grey 800** (`#333d4b`): 강한 라벨, 내비게이션 텍스트.

### Surface & Borders
- **Border Default**: `#e5e8eb` (grey200). 카드 보더, 인풋 보더, 디바이더.
- **Border Strong**: `#d1d6db` (grey300). 강조 보더, 활성 인풋 아웃라인.
- **Background Float**: `#ffffff`. 플로팅 요소 -- 다이얼로그, 드롭다운.
- **Overlay Scrim**: `rgba(2,9,19,0.5)` ~ `rgba(2,9,19,0.91)`. 블루 틴트의 어두운 오버레이.

## 3. Typography Rules

### Font Family
- **Primary**: `Pretendard, "Noto Sans KR", "Apple SD Gothic Neo", Roboto, sans-serif` (Compose: 시스템 기본 + Pretendard 번들 권장)
- **Monospace**: `"Roboto Mono", monospace` (원문 보기 등 데이터 표시용)

### Hierarchy

| Role | Size | Weight | Line Height | Notes |
|------|------|--------|-------------|-------|
| Display Hero | 30sp | 700 | 1.33 | 월 합계 금액, 히어로 순간 |
| Display Large | 26sp | 700 | 1.38 | 섹션 헤더, 핵심 지표 |
| Heading Large | 22sp | 700 | 1.36 | 화면 타이틀, 다이얼로그 헤더 |
| Heading | 20sp | 600 | 1.40 | 카드 헤딩, 서브 섹션 |
| Subtitle | 16sp | 600 | 1.50 | 내비 타이틀, 리스트 헤더 |
| Body Large | 16sp | 400 | 1.50 | 설명문 |
| Body | 14sp | 400 | 1.57 | 기본 본문 (내역 행 텍스트) |
| Body Small | 13sp | 400 | 1.54 | 보조 정보 |
| Caption | 12sp | 400 | 1.50 | 수신 시각, 출처, fine print |
| Number Display | 30sp+ | 700 | tight | 금액 -- tabular nums |

### Principles
- **세 가지 굵기만**: 400(본문), 600(강조), 700(헤딩·금액). 다양성보다 절제.
- **이중 숫자 모드**: 디스플레이는 가변폭, 내역 리스트·합계는 고정폭(tabular). 맥락이 모드를 결정한다.
- **한글-라틴 광학 균형**: 한글과 숫자가 한 줄에 섞여도 수동 커닝 없이 조화롭게.
- **금융 기호 최적화**: 쉼표 구분자, %, 원화 단위가 작은 크기에서도 또렷하게.

## 4. Component Stylings

### Buttons

버튼은 **variant** × **color** × size 2축 컴포넌트. 기본 크기는 `xlarge`(아래 값). 크기 스케일은 마지막 문단 참조.

**Fill / Primary**
- Background: `#3182f6` · Text: `#ffffff` · Radius: 16 · Padding: 0 20 · Font: 17/600
- Pressed: dim 오버레이 · Disabled: 배경 불투명도 축소 · Loading: 라벨 대신 3-dot, 버튼 폭 유지
- Use: 라이트 서피스의 주 CTA (저장, 확인) — 높이 56

**Fill / Dark**
- Background: `#4e5968` · Text: `#ffffff` · Radius: 16 · Padding: 0 20 · Font: 17/600
- Use: 블루가 가벼워 보일 수 있는 강한 액션 (설정 CTA)

**Fill / Danger**
- Background: `#f04452` · Text: `#ffffff` · Radius: 16 · Padding: 0 20 · Font: 17/600
- Use: 파괴적 확인 (내역 삭제, 규칙 삭제)

**Fill / Light**
- Background: `#ffffff` · Text: `#1b64da` · Radius: 16 · Padding: 0 20 · Font: 17/600
- Use: 어두운/컬러 서피스 위 CTA

**Weak / Primary**
- Background: `rgba(100, 168, 255, 0.15)` · Text: `#2272eb` · Radius: 16 · Padding: 0 20 · Font: 17/600
- Use: 같은 화면에서 Fill / Primary와 짝지어지는 보조 액션

**Weak / Dark**
- Background: `rgba(2, 32, 71, 0.05)` · Text: `#4e5968` · Radius: 16 · Padding: 0 20 · Font: 17/600
- Use: 중립/취소형 보조 (취소, 닫기)

**Weak / Danger**
- Background: `rgba(251, 136, 144, 0.15)` · Text: `#e42939` · Radius: 16 · Padding: 0 20 · Font: 17/600
- Use: 미묘한 파괴적 액션 (삭제 대신 합계 제외)

**Weak / Light**
- Background: `rgba(255, 255, 255, 0.15)` · Text: `#ffffff` · Radius: 16 · Padding: 0 20 · Font: 17/600
- Use: 어두운/컬러 서피스 위 보조

Display modes — `inline`(자동 폭), `block`(전체 폭), `full`(부모 채움). Size scale (height · font · radius): `small` 32 · 13/600 · 8; `medium` 38 · 15/600 · 10; `large` 48 · 17/600 · 14; `xlarge`(기본) 56 · 17/600 · 16.

### Inputs

TextField는 4 variant: `box`(기본), `line`, `big`, `hero`. `hasError`가 오류 상태를 토글.

**Box (default)**
- Background: `rgba(0, 23, 51, 0.02)` · Text: `#333d4b` · Border: 1 solid `rgba(2, 32, 71, 0.05)`
- Radius: 14 · Padding: 14 16 · Font: 17/400 · Placeholder: `#b0b8c1` · Focus: border `#3182f6`
- Use: 표준 폼 인풋 (사용처 수정, 키워드 입력) — 가장 많이 쓰는 variant

**Line**
- Background: transparent · Border: 1 solid `#e5e8eb` (하단만) · Radius: 0 · Padding: 0 0 4 · Font: 17/400
- Use: 밀집 폼의 언더라인 인풋

**Big**
- Background: transparent · Border: 1 solid `#e5e8eb` (하단만) · Radius: 0 · Padding: 0 0 4 · Font: 22/600
- Use: 강조 단일행 인풋 (금액, 이름)

**Hero**
- Background: transparent · Border: 1 solid `#e5e8eb` (하단만) · Radius: 0 · Padding: 0 0 4 · Font: 30/600
- Use: 시선을 끄는 히어로 인풋 — 직접 입력의 금액 필드

**Error**
- Box variant 기반 · Border: 1 solid `#f04452` · Radius: 14 · Padding: 14 16 · Font: 17/400
- Use: `hasError` 상태 — `#f04452` 인라인 도움말과 짝

### Cards

**Standard**
- Background: `#ffffff` · Radius: 12 · Padding: 20 · Shadow: `0 2 8 rgba(0,0,0,0.08)`
- Use: 월 합계 카드, 내역 카드 — 주력 서피스

**Featured**
- Background: `#ffffff` · Radius: 16 · Padding: 24 · Shadow: `0 2 8 rgba(0,0,0,0.08)`
- Use: 홈 탭 상단 합계/하이라이트 카드

**Compact**
- Background: `#ffffff` · Border: 1 solid `#e5e8eb` · Radius: 8 · Padding: 12 · Shadow: none
- Use: 섀도 대신 1px 엣지를 쓰는 인라인 리스트 아이템 (규칙 행)

### Badges

뱃지는 **variant** × **color** × **size** 3축. Variants `fill | weak`. Sizes `xsmall | small | medium | large`.

**Fill / Blue (medium default)**
- Background: `#3182f6` · Text: `#ffffff` · Radius: 12 · Padding: 3 7 · Font: 13/700
- Use: 주요 상태/카테고리 강조

**Fill / Green**
- Background: `#22c55e` · Text: `#ffffff` · Radius: 12 · Padding: 3 7 · Font: 13/700
- Use: 성공/완료 상태

**Fill / Red**
- Background: `#ef4444` · Text: `#ffffff` · Radius: 12 · Padding: 3 7 · Font: 13/700
- Use: 부정/차단 상태 (승인취소)

**Fill / Yellow**
- Background: `#eab308` · Text: `#ffffff` · Radius: 12 · Padding: 3 7 · Font: 13/700
- Use: 주의/대기 (미분류 확인 필요)

**Weak / Blue**
- Background: `rgba(100, 168, 255, 0.15)` · Text: `#2272eb` · Radius: 12 · Padding: 3 7 · Font: 13/700
- Use: 옅은 안내성 뱃지

**Weak / Green**
- Background: `rgba(34, 197, 94, 0.15)` · Text: `#16a34a` · Radius: 12 · Padding: 3 7 · Font: 13/700
- Use: 식비 카테고리 뱃지

**Weak / Red**
- Background: `rgba(239, 68, 68, 0.15)` · Text: `#dc2626` · Radius: 12 · Padding: 3 7 · Font: 13/700
- Use: 옅은 부정 상태 (취소됨)

**Weak / Elephant**
- Background: `rgba(2, 32, 71, 0.05)` · Text: `#4e5968` · Radius: 12 · Padding: 3 7 · Font: 13/700
- Use: 중립 메타데이터 뱃지 (기타 카테고리, 출처 표기)

Size scale (height · font · radius · padding): `xsmall` 21 · 10/600 · 9 · 3 7; `small` 24 · 12/700 · 11 · 3 7; `medium` 26 · 13/700 · 12 · 3 7; `large` 29 · 14/700 · 13 · 4 8. 생활비 뱃지는 teal 매핑(`#18a5a5` weak)을 쓴다.

### Tabs

**Bottom Tab (Active)**
- Background: `#ffffff` · Text: `#191f28` · Border: 1 solid `#e5e8eb` (상단만)
- Active: `#3182f6` (아이콘·라벨) · Disabled: `#b0b8c1`(아이콘) + `#8b95a1`(라벨) · Font: 11/500
- Use: 하단 내비게이션 (내역 · 규칙 · 설정) — 고정 흰 배경, 섀도 없음

**Segmented**
- Background: `#f2f4f6` · Text: `#8b95a1` · Radius: 12 · Padding: 8 16
- Active: `#ffffff` 배경 + `#191f28` 텍스트 + `0 2 4 rgba(0,0,0,0.06)` 섀도 · Font: 14/600
- Use: 화면 내 구간 전환 (월/주 전환)

### Toasts

**Default**
- Background: `#191f28` · Text: `#ffffff` · Radius: 8 · Padding: 12 16 · Shadow: `0 4 12 rgba(0,0,0,0.12)` · Font: 14/500
- Use: 자동 사라지는 일시 알림 ("규칙이 추가되었어요"). 기록 저장 확인은 인라인 플래시로, 토스트 남발 금지.

### Dialogs

**Centered Modal**
- Background: `#ffffff` · Text: `#191f28` · Radius: 16 · Padding: 24 · Shadow: `0 4 12 rgba(0,0,0,0.12)`
- Use: 내역 편집, 확인 프롬프트

**Bottom Sheet**
- Background: `#ffffff` · Text: `#191f28` · Radius: 16 (상단 모서리만) · Padding: 24 20 · Shadow: `0 -4 12 rgba(0,0,0,0.08)`
- Use: 선택·피커·보조 폼의 하단 오버레이

### Toggles

**Default**
- Background: `#3182f6` (on) / `#d1d6db` (off) · Radius: 9999
- Thumb: `#ffffff` 18 원형, `0 1 2 rgba(0,0,0,0.1)` 섀도
- Use: 불리언 설정 — **합계 포함/제외 토글**이 이 앱의 대표 사용처

## 5. Layout Principles

### Spacing System
- Base unit: 8
- Common values: 4, 8, 12, 16, 20, 24, 32, 40, 48
- Horizontal padding: 20 (일반적인 16보다 약간 넓게)
- 금액 데이터 그리드: 내부 4 간격으로 더 촘촘하게

### Grid & Container
- Design baseline: 375dp 모바일 폭
- Content: 전체 폭 + 좌우 20 패딩
- 명시적 멀티 컬럼 그리드 없음 -- 싱글 컬럼, 모바일 퍼스트
- 내역 리스트: 전체 폭 행, 금액은 일관된 우측 정렬

### Whitespace Philosophy
- **Breathing room for money**: 금액 숫자는 주변 여백을 더 받는다. 30sp 합계에 32 마진이 공간감으로 안정감을 전달한다.
- **Progressive density**: 요약(합계 카드)은 여유롭게, 내역 리스트는 더 밀도 있게. 깊이 들어갈수록 정보 밀도가 높아진다.
- **Grouped by function**: 합계/리스트/액션은 24+ 간격으로 분리, 그룹 내 연관 데이터는 8-12 간격.

### Border Radius Scale
- Compact (4): 작은 뱃지, 인라인 요소
- Standard (8): 인풋, 작은 버튼, 컴팩트 카드
- Comfortable (12): 표준 카드, 다이얼로그 모서리
- Large (16): 피처드 카드, 바텀 시트 상단 모서리
- Pill (9999): 토글 스위치, 플로팅 칩

## 6. Depth & Elevation

| Level | Treatment | Use |
|-------|-----------|-----|
| Flat (Level 0) | No shadow | 페이지 배경, 인라인 요소 |
| Subtle (Level 1) | `0 1 3 rgba(0,0,0,0.06)` | 살짝 들림, 리스트 아이템 분리 |
| Standard (Level 2) | `0 2 8 rgba(0,0,0,0.08)` | 카드, 콘텐츠 패널 |
| Elevated (Level 3) | `0 4 12 rgba(0,0,0,0.12)` | 드롭다운, FAB |
| Modal (Level 4) | `0 8 24 rgba(0,0,0,0.16)` | 바텀 시트, 다이얼로그 |

**Shadow Philosophy**: 섀도는 최소·중립으로 유지한다. 가계부에서 시각적 노이즈는 신뢰를 깎는다 -- 엘리베이션은 극적인 깊이가 아니라 미묘한 불투명도 차이로 전달한다. 순수 검정의 낮은 불투명도가 금융 맥락에 맞는 임상적 정밀함을 만든다. 절제 자체가 브랜드 선언이다.

### Blur Effects
- 플로팅 패널은 가벼운 backdrop blur 허용
- 스크롤 시 상단 바에 옅은 blur (Compose에서는 surfaceColorAtElevation으로 대체 가능)

## 7. Do's and Don'ts

### Do
- 모든 인터랙티브 요소에 Toss Blue (`#3182f6`) 사용 -- 버튼, 토글, 선택
- 한글 폴백을 포함한 폰트 스택 적용
- 내역 금액·합계에 tabular(고정폭) 숫자 사용
- 금액·헤딩 700, 본문 400, 강조 600
- 대부분의 요소는 radius 8-16 사이 유지
- 식비는 green 계열(`#03b26c`), 생활비는 teal(`#18a5a5`), 취소·삭제는 red(`#f04452`)
- 안내성 배경에는 blue50 (`#e8f3ff`)

### Don't
- Brand Blue (`#0064FF`)와 UI Blue (`#3182f6`)를 혼동하지 말 것 -- 브랜드는 아이콘 전용
- 무거운 섀도 금지 -- 깊이가 아니라 배경색 레이어링으로
- 본문에 bold(700) 금지 -- 헤딩과 금액 전용
- 같은 데이터 맥락에서 가변폭·고정폭 숫자 혼용 금지
- 주요 액션에 따뜻한 액센트(오렌지, 핑크) 금지 -- 인터랙티브 색은 블루 하나
- 필/토글 외에 radius > 16 금지
- 금액 표시에 장식 요소 금지 -- 명료함이 곧 미학

## 8. Responsive Behavior

### Breakpoints
| Name | Width | Key Changes |
|------|-------|-------------|
| Mobile (Primary) | <480dp | 풀 디자인 충실도, 375dp 기준 |
| Tablet | 480-768dp | 카드 확장, 선택적 좌우 마진 |
| Desktop (참고) | >768dp | 중앙 컬럼, max-width ~480dp |

### Touch Targets
- 버튼: xlarge(~56), large(~48), medium(~40), small(~36)
- 리스트 아이템: 내역 행 최소 52 높이
- 토글·스위치: 최소 48×48 터치 영역

### Collapsing Strategy
- 큰 화면은 모바일 레이아웃을 중앙 컬럼으로 미러링
- 바텀 시트 → 큰 화면에서는 중앙 다이얼로그
- 하단 고정 CTA 바는 시스템 인셋(safe area) 준수
- 카드 캐러셀은 가로 스크롤

### Image Behavior
- 카드사/출처 아이콘: 24-40, 맥락 내 일관 크기
- 차트/그래프: 전체 폭, 반응형, 종횡비 유지

## 9. Agent Prompt Guide

### Quick Color Reference
- Primary CTA: Toss Blue (`#3182f6`)
- CTA Pressed: Blue 600 (`#2272eb`)
- Background: Pure White (`#ffffff`)
- Background Surface: Light Gray (`#f2f4f6`)
- Heading text: Dark Charcoal (`#191f28`)
- Body text: Medium Gray (`#6b7684`)
- Caption text: Gray (`#8b95a1`)
- Placeholder: Soft Gray (`#b0b8c1`)
- Border: Gray 200 (`#e5e8eb`)
- 식비/Positive: Green (`#03b26c`)
- 취소/Error: Red (`#f04452`)
- 미분류/Warning: Orange (`#fe9800`)
- 생활비/Info: Teal (`#18a5a5`)

### Example Component Prompts
- "월 합계 카드: 흰 배경, radius 12, 패딩 20. '6월 식비' 라벨 14sp/400 `#8b95a1`. 금액 30sp/700 `#191f28`, tabular 숫자. '원' 20sp/400. 섀도 0 2 8 rgba(0,0,0,0.08)."
- "저장 버튼: `#3182f6` 배경, 흰 텍스트 17sp/600, 높이 56, radius 16, 전체 폭. Pressed: dim 오버레이."
- "내역 행: 전체 폭, 좌우 패딩 20, 최소 높이 52. 좌: 사용처 (14sp/600 `#191f28`) + 카테고리 뱃지 + 시각·출처 (13sp/400 `#8b95a1`). 우: 금액 (14sp/600, 취소 시 `#f04452` 취소선) + 포함 토글."
- "카테고리 뱃지: weak variant, radius 12, 패딩 3 7, 13sp/700. 식비 = rgba(34,197,94,0.15) 배경 + `#16a34a` 텍스트."
- "하단 탭 바: 흰 배경, 상단 보더 1 `#e5e8eb`. 3탭 균등. Active: `#3182f6` 아이콘 + `#191f28` 라벨 11sp/500. Inactive: `#b0b8c1` 아이콘 + `#8b95a1` 라벨. 높이 56 + 시스템 인셋."

### Iteration Guide
1. 항상 한글 폴백 포함 폰트 스택 사용
2. 인터랙티브 색은 `#3182f6` (blue500) 하나 -- `#0064FF`(브랜드)는 절대 UI에 쓰지 않음
3. 금액: 700 weight, tabular 숫자, 리스트에서 우측 정렬
4. 그레이 스케일은 따뜻한 언더톤: grey900 `#191f28`, grey50 `#f9fafb`
5. Radius: 인풋 8(box는 14), 카드 12, 시트 16, 토글은 pill
6. 섀도는 단일 레이어, 순수 검정 불투명도, 색 틴트 없음
7. 모바일 퍼스트: 375dp 기준, 좌우 패딩 20

---

## 10. Voice & Tone

가계부는 마침 수탁자이기도 한 친구처럼 말한다: calm, unhurried, 전문용어 제로, 헤징 없는 긍정문. 합계는 단언하지 "대략" 무엇이 아니다. 한국어가 기본 보이스다. 문장은 마침표로 끝나고, 버튼은 끝나지 않는다. 금액이 보이는 화면에서 이모지 금지.

| Context | Tone |
|---|---|
| CTAs | 명령형 짧은 한국어 동사형 (`저장`, `확인`, `규칙 추가`) |
| Success toasts | 과거형 한 문장 (`규칙이 추가되었어요`). 이모지 없음. |
| Error messages | 구체적 + 비난 없음 + 실행 가능. `문제가 발생했습니다` 금지. |
| Onboarding/권한 안내 | 2인칭, 화면당 하나의 아이디어, 불릿 리스트 없음. |
| 금액 | 쉼표 구분 숫자 + 통화 단위. `1,240,000원`, 절대 `₩1.24M` 아님. |
| Empty states | *왜* 비었는지 한 줄로 설명하고 액션 하나 제시. `데이터가 없습니다` 금지. |
| 권한/고지 | 시스템 권한 설명은 정중한 `합니다` 체 — 캐주얼 보이스의 유일한 예외. |

**Forbidden phrases.** `불편을 드려 죄송합니다`, `Oops`, `죄송하지만`, `약 ~원`(금액 어림). 주요 화면에서 반올림 금액(`약 12만원`) 금지; 정확한 숫자만.

## 11. Brand Narrative

가계부(Kakeibo)는 2026년 6월 시작한 **개인 프로젝트**다. 출발점은 단순한 거부였다: 수동 입력 가계부의 번거로움. 기존 가계부 앱은 결제할 때마다 사용자가 금액과 사용처를 직접 타이핑하기를 요구했고, 그 마찰이 기록 자체를 포기하게 만들었다. 이 앱의 thesis는 한 문장이다 — **"결제 알림만으로 저절로 기록되는 가계부."** 카드사 문자, 카카오톡 알림톡, 페이 앱 푸시가 이미 도착하고 있으니, 기록은 사용자가 아니라 알림이 하면 된다.

기능 범위는 의도적으로 좁다: 자동 수집, 식비/생활비 분류, 포함/제외 한 번의 탭. 서버도 계정도 없다 — 데이터는 기기 안 Room DB에만 있다. 1인 사용자를 위한 1인 개발 앱이고, 그 제약이 곧 디자인 원칙이다: 모든 화면은 "이번 달 얼마 썼나"라는 단 하나의 질문에 봉사한다.

이 앱이 거부하는 것: 수동 입력의 마찰, 자산관리 슈퍼앱의 기능 비대, 광고와 프로모션 배너. calm하지만 낙관적이고, 기능은 자동이지만 통제권(포함/제외, 규칙 편집)은 항상 사용자에게 있다.

## 12. Principles

1. **Breathing room for money.** 금액은 일반 텍스트보다 ≥1.5× 여백을 받는다. 30sp 합계에 32 마진이 맞다; 같은 합계에 16 마진은 싸 보이고, 따라서 못 미더워 보인다.
2. **Progressive density.** 합계 카드는 여유롭게; 내역 리스트는 밀도 있게. 깊이 들어갈수록 픽셀당 정보가 많아진다 — 사용자는 이미 맥락에 들어왔고 사실을 원한다.
3. **One action per screen.** 한 화면에 주 버튼이 둘이면 그건 두 화면이다. 보조 액션은 허용; 주 액션 둘은 절대 불가.
4. **Blue is interaction, not decoration.** `#3182f6`은 탭할 수 있는 곳에만 나타난다. 장식하지 않는다.
5. **Restraint communicates trust.** 섀도는 단일 레이어, 순수 검정, 낮은 불투명도. 가계부에서 시각적 노이즈는 신뢰 비용이다.
6. **Korean and Latin are co-equal.** 한글과 숫자가 같은 줄에 동시에 렌더링된다고 가정한다.
7. **Numbers are typography.** 금액은 디스플레이 헤딩과 같은 정성으로 700 weight + tabular 숫자를 쓴다. 금액이 본문 굵기를 상속하는 일은 없다.
8. **자동이되, 통제권은 사용자에게.** 자동 분류·자동 기록은 기본값일 뿐이다. 포함/제외 토글과 규칙 편집은 항상 한 번의 탭 거리에 있다.

## 13. Personas

*아래 페르소나는 이 앱의 실제 사용 맥락(1인 사용)을 묘사한 것이다.*

**진선, 1인 가구, 개발자 (이 앱의 유일한 사용자이자 제작자).** 쿠팡·쿠팡이츠·배달앱 결제가 잦다. 가계부를 여러 번 시도했지만 수동 입력은 사흘을 못 갔다. 원하는 것은 하나: 월말에 앱을 열면 "이번 달 식비 얼마"가 이미 계산되어 있는 것. 결제 알림이 올 때 앱을 만질 생각이 없다 — 수집은 백그라운드의 일이다. 단, 쿠팡 결제가 식비가 아닐 때(생활용품, 선물) 한 번의 탭으로 빼거나 옮길 수 있어야 신뢰한다.

**월말의 진선 (같은 사람, 다른 모드).** 한 달에 한두 번, 합계를 확인하러 들어온다. 이때는 요약이 전부다: 식비/생활비/기타 세 줄과 합계 한 줄. 내역을 스크롤하는 건 숫자가 이상할 때뿐이다. 이상한 내역을 찾으면 원문(수신 문자)을 바로 확인하고 싶어 한다.

## 14. States

| State | Treatment |
|---|---|
| **Empty (first use)** | `grey700` 본문 한 단락으로 *왜* 비었는지 설명 (`아직 내역이 없어요 — 결제 알림이 오면 자동으로 기록돼요`), 권한 설정으로 가는 보조 버튼 하나 (blue50 배경, blue500 텍스트). 일러스트 금지. `데이터가 없습니다` 금지. |
| **Empty (filter cleared)** | `grey500` 캡션 한 줄 (`이 달에는 내역이 없어요`). 버튼 없음 — 월 이동은 사용자가 직접. |
| **Loading (first paint)** | 최종 레이아웃 구조와 일치하는 `#f2f4f6` 스켈레톤 블록. 금액은 해결될 때까지 `--`로 렌더 — 스켈레톤 블록으로 보이면 안 된다. |
| **Loading (refresh)** | blue500 풀다운 스피너. 오버레이 없음, 블로킹 없음. 기존 값 유지. |
| **Error (inline field)** | 인풋에 `#f04452` 2px 보더, 아래 red500 13sp 오류 텍스트. 실행 가능한 한 문장 (`금액을 다시 확인해주세요`). |
| **Error (toast)** | `#191f28` 배경, 흰 14sp/400 텍스트, 3초 자동 사라짐. 한 문장. 아이콘 없음. 하단 20 인셋. |
| **Error (screen-blocking)** | 예약 — 로컬 앱이라 사실상 발생하지 않음. 흰 화면, 중앙 한 줄 `grey900` 16sp/600, 아래 blue500 재시도 버튼. |
| **Success (inline flash)** | 갱신된 요소 뒤 `#e8f3ff` 배경 플래시, 300ms 페이드. 토글·규칙 추가 같은 일상 액션용. |
| **Success (수집 확인)** | 새 내역은 리스트 상단에 inline flash로 등장. 전용 화면·토스트 불필요 — 자동 수집은 조용해야 한다. |
| **Skeleton** | 최종 치수 그대로의 `#f2f4f6` 블록. 1.2s 시머. 컴포넌트 radius(8/12/16)로 라운딩. 금액에는 절대 사용 안 함 — `--` 표시. |
| **Disabled** | 버튼 불투명도 하락. 인풋 보더는 grey-out 하지 않고 `grey200` 유지 — 재활성화 시 지오메트리가 안정적. |
| **Loading inside pressed button** | 텍스트가 3-dot 애니메이션으로 교체. 버튼 폭 불변. 더블 제출 불가. |

## 15. Motion & Easing

**Durations** (이름으로, 생 밀리초가 아니라):

| Token | Value | Use |
|---|---|---|
| `motion-instant` | 0ms | 토글 플립, 체크박스 상태 변화 |
| `motion-fast` | 150ms | 포커스, 작은 reveal, 버튼 press 오버레이 |
| `motion-standard` | 250ms | 기본값 — 시트 열림, 카드 확장, 탭 전환 |
| `motion-slow` | 400ms | 강조 전환 — 월 전환 시 합계 갱신 |
| `motion-page` | 350ms | 최상위 화면 간 전체 전환 |

**Easings:**

| Token | Curve | Use |
|---|---|---|
| `ease-enter` | `cubic-bezier(0.0, 0.0, 0.2, 1)` | 나타나는 것 — 시트, 토스트, 화면 push |
| `ease-exit` | `cubic-bezier(0.4, 0.0, 1, 1)` | 사라지는 것 — dismiss, pop |
| `ease-standard` | `cubic-bezier(0.4, 0.0, 0.2, 1)` | 양방향 전환 — 접히는 카드, 탭 콘텐츠 |
| `ease-spring` | `cubic-bezier(0.34, 1.56, 0.64, 1)` | 예약. 월 합계 최초 표시에만. 다른 곳의 overshoot는 가볍게 느껴진다. |

**Signature motions.**

1. **Money-moves.** 합계가 갱신되면 이전 숫자가 위로 20 슬라이드하며 페이드아웃(`motion-fast / ease-exit`), 새 숫자가 아래에서 20 슬라이드인(`motion-standard / ease-enter`). 금액을 크로스페이드하지 않는다 — 값 사이에서 깜빡이는 금액은 버그처럼 보인다.
2. **Bottom-sheet presentation.** 시트는 `y+40`에서 `motion-standard / ease-enter`로 올라오고 백드롭은 `rgba(2,9,19,0)`→`rgba(2,9,19,0.5)` 동기 페이드. Dismiss는 `motion-fast / ease-exit` — 떠나는 건 들어오는 것보다 가볍다.
3. **포함/제외 토글.** 토글은 `motion-instant`로 즉시 플립하고, 합계 카드의 금액이 money-moves 모션으로 따라 갱신된다. 토글과 합계 갱신 사이의 인과가 눈에 보여야 한다.
4. **Reduce motion.** 시스템 애니메이션 축소 설정 시 모든 `motion-*` 토큰은 `motion-instant`로 붕괴. 예외 없음. 슬라이드는 크로스페이드로 대체.
