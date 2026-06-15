# 가계부 (Kakeibo)

개인용 식비·생활비 자동 가계부 Android 앱.
카드사 문자(SMS), 카카오톡 알림톡, 카드/페이 앱 푸시에서 결제 알림을 자동 수집해 기록한다.

## 핵심 동작

```
결제 발생
  ├─ 카드사 문자  ──→ SmsReceiver ──────────┐
  ├─ 카카오톡 알림톡 ─→ NotificationListener ──┤→ PaymentParser → 중복 제거 → Room DB
  └─ 카드/페이 앱 푸시 → NotificationListener ──┘      (금액/가맹점/취소 파싱)
```

- **자동 분류**: 키워드 규칙(쿠팡, 쿠팡이츠 → 식비 등)으로 식비/생활비/기타 분류.
  규칙은 앱의 "규칙" 탭에서 추가·삭제 가능. 가맹점명뿐 아니라 알림 원문에도 매칭.
- **중복 제거 (2단계)**: 같은 결제가 문자·카톡·푸시로 여러 번 와도 한 건만 저장.
  1. `dedupKey`(금액 + 정규화 가맹점명 + 5분 버킷)에 UNIQUE 인덱스
  2. ±3분 내 같은 금액 거래와 가맹점명 유사도 비교 (버킷 경계·표기 차이 보완)
- **포함/제외 토글**: 쿠팡 결제가 식비/생활비가 아닐 때 거래별로 합계에서 제외하거나
  카테고리를 직접 변경 가능 (내역 행의 스위치 / 행 탭 → 편집).
- **승인취소 자동 처리**: 취소 알림 수신 시 7일 내 같은 금액·유사 가맹점 거래를
  취소 표시하고 합계에서 제외.
- **공동/개인 구분**: 카테고리와 독립된 축. 자동 추측(평일 11~14시 식비 = 개인
  회사 점심, 배달앱 = 공동, 생활비 = 공동, 기타 = 개인) 후 내역 행의 뱃지를
  **탭 한 번**으로 전환. 결제자는 서니(자동 수집 기본)/옥수(수기 입력 시 선택).
- **월간 리포트 공유**: 내역 화면의 공유 버튼(또는 매달 1일 알림)으로 한 달
  내역을 이미지/텍스트로 카카오톡 등에 공유. **식비·생활비 중 공동으로 표시되고
  합계에 포함된 내역만** 들어간다 — 개인 지출(회사 점심 등)·기타·제외·취소
  내역과 수신 원문은 절대 공유되지 않음 (`MonthlyReport` + 단위테스트로 보장).
  옥수 카드 결제는 사용처 뒤 "(옥수)"로 표기.
- **디자인 시스템**: 루트 `DESIGN.md`(toss/TDS 변형) — 색·타이포·컴포넌트 토큰.
  UI 작업 전 필독.

## 빌드 & 설치

요구사항: JDK 17+, Android SDK (이 저장소의 `local.properties`가 SDK 경로 지정)

```
.\gradlew.bat assembleDebug          # APK 빌드
.\gradlew.bat testDebugUnitTest      # 파서 단위테스트
```

APK 위치: `app/build/outputs/apk/debug/app-debug.apk`

폰에 설치 (USB 디버깅 켠 상태):
```
%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe install app\build\outputs\apk\debug\app-debug.apk
```

## 최초 설정 (폰에서)

1. 앱 실행 → **설정 탭**
2. **알림 접근 권한** 허용 (카카오톡·카드/페이 앱 푸시 수집용)
3. **SMS 수신 권한** 허용 (카드사 문자 수집용)
4. 이후 결제 알림이 오면 자동으로 "내역" 탭에 기록됨

> 알림 리스너가 감시하는 앱 목록은
> `PaymentNotificationListener.kt`의 `watchedPackages`에서 수정.

## 프로젝트 구조

```
app/src/main/java/com/jinsun/kakeibo/
├── App.kt                          # 앱 초기화 + 수동 DI (Graph)
├── parser/PaymentParser.kt         # 결제 메시지 파싱 + dedupKey 생성
├── data/
│   ├── model/                      # Transaction, Rule, Category
│   ├── db/                         # Room DAO + Database
│   └── TransactionRepository.kt    # 중복 제거·자동 분류·취소 처리
├── receiver/SmsReceiver.kt         # 카드사 문자 수신
├── service/PaymentNotificationListener.kt  # 카톡/푸시 알림 수신
└── ui/                             # Compose UI (내역/규칙/설정 3탭)
```
