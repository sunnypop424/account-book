# Design Preferences (pending corrections)

- 2026-06-12 — 사용자 피드백: "프로토타입 같다, 투박하다, 디테일 부족". DESIGN.md의 절제
  원칙보다 한 단계 풍부하게 조정함:
  - 합계 카드 = 블루 그라데이션 히어로 카드 (#3182F6 → #5FA8F8, radius 20)
  - 내역 행/카테고리에 컬러 이모지 서클 아이콘 (사용처 키워드 매핑, `merchantEmoji`)
  - 행의 Switch 토글 → Lucide CircleCheck/Circle 체크 아이콘으로 경량화
  - 리스트 구분선·회색 날짜 밴드 제거 → 여백 기반
  - 폰트 = Pretendard 번들, 아이콘 = Lucide (Material 아이콘 금지)
- 2026-06-12 — 사용자 피드백 2차:
  - **box-shadow 흰 박스 비선호** → 모든 카드는 그림자 없는 1px `#E5E8EB` 보더 박스(`KCard`)로
  - 버튼은 TDS Button 스펙(https://tossmini-docs.toss.im/tds-mobile/components/button/) 준수 —
    fill/weak × xlarge(56 · 17/600 · radius 16) 기본
  - 이모지는 **Tossface 폰트** 번들(res/font/tossface.ttf, OFL) — 시스템 이모지 대신 사용
  - 전반 디자인은 tossmini-docs.toss.im/tds-mobile 하위 문서를 레퍼런스로
- 향후 UI 작업 시 이 톤(토스 베이스 + 위 디테일)을 기준으로 할 것.
