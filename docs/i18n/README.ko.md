# Coupesmith — 크래프트 칵테일 ＆ 논알콜 바 랩

**Coupesmith** (`com.northfield.coupesmith`)는 네이티브 Kotlin과 Jetpack Compose로 제작된 오프라인 우선 정밀 믹솔로지 워크벤치, 칵테일 열역학 계산기, 홈 바 보틀 매처입니다.

## 주요 기능
- **대화형 산도 · 당도 · 희석 삼원 플롯:** 애니메이션 쿠페 글래스 수위 게이지 및 기법 기반 얼음 희석 물리학(셰이큰, 스티어드, 빌트, 배치드)이 포함된 실시간 단맛/신맛/증류주 평형 맵.
- **논알콜 및 베르주 패리티:** 클래식 칵테일과 함께 완벽한 0.0% ABV 보태니컬, 슈럽, 주석산/구연산 산도-당도 모델링 제공.
- **홈 바 보틀 매처:** 제조 가능(Make Now) 및 1병 부족(1-Bottle-Away) 잠금 해제 제안 기능이 있는 오프라인 스펙 북.
- **배치 및 냉동실 도어 스케일러:** 사전 희석 물 수학, -18°C 냉동실 푸어링 가능성 검사, 슈퍼 주스 산도 중량 계산을 통해 인분 또는 750 mL 병 수율별 스펙 스케일링.
- **Android 공유 시트 및 단축키:** Android 공유 시트를 통해 텍스트/JSON에서 레시피를 가져오고 산도-당도 랩, 바 매처, 배치 스케일러로 바로 이동.
- **Coupesmith Pro (선택 사항):** Gemini 2.5 Flash 백바 선반 사진 스캐너, 선택적 다기기 Firestore 바 동기화, 브랜드화된 바 메뉴 PDF 북릿 내보내기.

## 개인정보 보호 및 아키テク처
- 광고 및 추적 SDK가 없는 100% 오프라인 지원 코어 계산기.
- 민감한 런타임 권한 제로 (선반 이미지에 Android 권한 없는 사진 선택기 사용).
- 개발자: **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).

## 빌드
```bash
./gradlew assembleDebug testDebugUnitTest
```
