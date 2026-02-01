# YouthShield - Project Context

## 프로젝트 개요
자녀(아들) 갤럭시 폰에서 유튜브 등 특정 앱 사용을 제어하는 안드로이드 앱.
부모가 몰래 설치하여 동작시키며, 런처 아이콘 숨김 기능 포함.

## 기술 스택
- **Language**: Kotlin
- **Min SDK**: 26 (Android 8.0) / **Target SDK**: 34
- **Build**: Gradle 8.2 + Kotlin 1.9.22 + AGP 8.2.0
- **Dependencies**: AndroidX only (core-ktx, appcompat, material)
- **JVM Target**: 17

## 핵심 기술
- **AccessibilityService**: 포그라운드 앱 감지 → 차단 대상이면 홈으로 이동
- **Foreground Service**: KeepAliveService로 프로세스 유지
- **BootReceiver**: 재부팅 시 자동 시작 (삼성 QUICKBOOT 포함)
- **activity-alias**: 런처 아이콘 숨김/표시

## 패키지 구조
```
com.youthshield.app/
├── YouthShieldApp.kt          # Application class
├── service/
│   ├── AppBlockerAccessibilityService.kt  # 핵심 차단 로직
│   └── KeepAliveService.kt               # Foreground service
├── receiver/
│   └── BootReceiver.kt        # 부팅 시 서비스 시작
├── ui/
│   ├── PinEntryActivity.kt    # PIN 입력/생성
│   └── SettingsActivity.kt    # 차단 설정 관리
├── policy/
│   └── PolicyManager.kt       # SharedPreferences 기반 정책
└── util/
    ├── LauncherUtil.kt        # 아이콘 숨김/표시
    └── ServiceUtil.kt         # 접근성 서비스 상태 확인
```

## 컨벤션
- 한국어 주석 사용 가능
- 파일당 하나의 클래스/오브젝트
- Policy 변경은 PolicyManager를 통해서만

## 현재 상태
- **Phase 1 완료**: 유튜브 앱 전체 차단 (AccessibilityService + 홈 이동)
- PLAN.md에 Phase 2+ 로드맵 있음 (시간 제한, 원격 정책, 쇼츠 차단 등)

## 참고 문서
- `PLAN.md`: 전체 설계 및 구현 계획
