# 개인정보 처리방침 — Coupesmith

**최종 수정일:** 2026년 12월 28일  
**개발자:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**패키지:** `com.northfield.coupesmith`

## 1. 로컬 우선 개인정보 보호
Coupesmith는 칵테일 균형 조정, 홈 바 보틀 매칭, 배치 스케일링, 슈퍼 주스 계산을 위해 100% 오프라인으로 작동합니다. 모든 레시피, 커스텀 스펙, 보틀 인벤토리는 Android Room과 DataStore를 사용하여 기기에 로컬로 저장됩니다. Coupesmith에는 **서드파티 광고 SDK** 및 **행동 분석 트래커**가 포함되어 있지 않습니다.

## 2. 선택적 클라우드 동기화 및 AI 선반 스캐너 (Pro)
- **Google 로그인 및 클라우드 Firestore 동기화 (선택 사항):** 동기화 및 AI 허브에서 로그인을 선택한 경우에만 활성화됩니다. 바 인벤토리와 커스텀 스펙은 기기 간 동기화 목적으로만 테넌트가 격리된 Firestore 워크스페이스(`fleet-04-maani` / `coupe-smith`)에 저장됩니다.
- **AI 백바 사진 스캐너 (선택 사항):** 권한이 필요 없는 Android 사진 선택기를 통해 선반 사진을 선택하고 스캔을 트리거하면, 보틀을 식별하고 구조화된 칵테일 스펙을 반환할 목적으로만 선택한 이미지가 Firebase AI Logic(`gemini-2.5-flash`)에 안전하게 전송됩니다. 이미지는 Coupesmith에 영구적으로 저장되지 않습니다.
- **Google Play 결제:** 구독 및 평생 잠금 해제는 Google Play에서 직접 처리됩니다. Coupesmith는 결제 카드 정보에 접근하거나 저장하지 않습니다.

## 3. 권한
Coupesmith는 민감한 런타임 권한을 요청하지 않습니다 (카메라, 연락처, 위치 액세스 없음).

## 4. 데이터 삭제 및 연락처
Android 설정에서 언제든지 로그아웃하고 로컬 앱 데이터를 지우거나, `maanindersinghsidhu@gmail.com`으로 이메일을 보내 동기화된 클라우드 레코드 삭제를 요청할 수 있습니다.
