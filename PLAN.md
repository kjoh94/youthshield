# YouthShield - Phase 1: YouTube Blocker App

## Overview
AccessibilityService 기반 안드로이드 앱으로, 자녀 폰에서 YouTube 실행 시 자동으로 홈 화면으로 돌려보내는 앱.

---

## Project: `YouthShield`
- **Language**: Kotlin
- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 34
- **Dependencies**: AndroidX only (core-ktx, appcompat, material)

---

## 프로젝트 구조

```
YouthShield/app/src/main/
├── AndroidManifest.xml
├── java/com/youthshield/app/
│   ├── YouthShieldApp.kt                     # Application class, 알림 채널 생성
│   ├── service/
│   │   ├── AppBlockerAccessibilityService.kt  # 핵심: 포그라운드 앱 감지 + 차단
│   │   └── KeepAliveService.kt                # Foreground service로 프로세스 유지
│   ├── receiver/
│   │   └── BootReceiver.kt                    # 부팅 시 서비스 자동 시작
│   ├── ui/
│   │   ├── PinEntryActivity.kt                # PIN 입력/생성 화면
│   │   └── SettingsActivity.kt                # 차단 on/off, 아이콘 숨기기
│   ├── policy/
│   │   └── PolicyManager.kt                   # SharedPreferences 기반 정책 관리
│   └── util/
│       ├── LauncherUtil.kt                    # 런처 아이콘 표시/숨김
│       └── ServiceUtil.kt                     # 접근성 서비스 상태 확인
└── res/
    ├── xml/accessibility_service_config.xml    # 접근성 서비스 설정
    ├── layout/activity_pin_entry.xml
    ├── layout/activity_settings.xml
    └── drawable/ic_notification.xml
```

---

## 핵심 동작 원리

1. **AccessibilityService**가 `TYPE_WINDOW_STATE_CHANGED` 이벤트를 수신
2. 이벤트의 `packageName`이 차단 목록(`com.google.android.youtube`)에 있는지 확인
3. 차단 대상이면 `performGlobalAction(GLOBAL_ACTION_HOME)` 실행 → 홈 화면으로 이동
4. **KeepAliveService** (foreground service)가 앱 프로세스를 유지
5. **BootReceiver**가 재부팅 시 서비스 자동 시작

---

## 구현 순서 (10단계)

### Step 1: 프로젝트 생성
- Android Studio "Empty Activity" 템플릿으로 프로젝트 생성
- 패키지: `com.youthshield.app`
- `build.gradle.kts` 설정

### Step 2: PolicyManager
- SharedPreferences 래퍼 구현
- PIN 해싱 (SHA-256), 차단 패키지 목록 관리
- 단위 테스트 작성

### Step 3: Application 클래스
- `YouthShieldApp.kt` - 알림 채널 생성 (`IMPORTANCE_MIN`)
- PolicyManager 초기화

### Step 4: AccessibilityService (핵심)
- `accessibility_service_config.xml` 생성
- `AppBlockerAccessibilityService.kt` 구현
- 매니페스트에 서비스 등록 (BIND_ACCESSIBILITY_SERVICE 권한)

### Step 5: KeepAliveService
- Foreground service + 최소 알림
- `START_STICKY` + `onTaskRemoved` 재시작

### Step 6: BootReceiver
- `BOOT_COMPLETED`, `MY_PACKAGE_REPLACED`, `QUICKBOOT_POWERON` 수신
- 삼성 전용 빠른 부팅 액션 포함

### Step 7: PIN 입력 UI
- 최초 실행: PIN 생성 (4자리 이상)
- 이후 실행: PIN 검증 → 설정 화면 진입

### Step 8: Settings UI
- 차단 on/off 토글
- 접근성 서비스 상태 표시 + 설정 바로가기
- 서비스 시작 버튼

### Step 9: 런처 아이콘 숨기기
- `activity-alias` 방식으로 런처 아이콘 제어
- 숨긴 후 접근: `adb shell am start -n com.youthshield.app/.ui.PinEntryActivity`

### Step 10: 통합 테스트 + 삼성 최적화
- 배터리 최적화 제외 설정
- Release APK 빌드 (ProGuard)

---

## AndroidManifest.xml 핵심 설정

- **권한**: `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`
- **AccessibilityService**: `BIND_ACCESSIBILITY_SERVICE` 권한 + meta-data
- **activity-alias**: 런처 아이콘 숨김/표시용
- **BootReceiver**: 삼성 전용 QUICKBOOT 액션 포함

---

## 삼성 갤럭시 설치 후 필수 설정 (부모가 수행)

1. 앱 실행 → PIN 생성
2. 설정 → 접근성 → 설치된 서비스 → YouthShield → 활성화
3. 설정 → 앱 → YouthShield → 배터리 → **제한 없음** (필수!)
4. 설정 → 디바이스 케어 → 배터리 → 백그라운드 사용 제한 → YouthShield 제외
5. (선택) 앱 내에서 "아이콘 숨기기" 활성화
6. (선택) 최근 앱에서 잠금 (밀어서 종료 방지)

---

## 테스트 계획

- **유튜브 차단**: 유튜브 앱 실행 시 즉시 홈으로 이동 확인
- **차단 토글**: off 시 유튜브 정상 실행 확인
- **재부팅 생존**: 재부팅 후 서비스 자동 시작 + 차단 동작 확인
- **태스크 킬 생존**: 최근 앱에서 스와이프 후 차단 계속 동작 확인
- **PIN 보호**: 잘못된 PIN 입력 시 설정 진입 불가
- **아이콘 숨기기**: 런처에서 사라지는지 + adb로 접근 가능한지 확인

---

## 알려진 제한사항

- 유튜브가 100~200ms 정도 잠깐 보인 후 홈으로 이동 (AccessibilityService 한계)
- 자녀가 설정에서 접근성 서비스를 끌 수 있음 (Phase 2에서 감시 기능 추가)
- 브라우저에서 YouTube 웹사이트 접속은 차단 안됨 (Phase 2에서 추가)
- 다른 앱 내 임베디드 YouTube 플레이어는 차단 안됨

---

## 향후 확장 (Phase 2+)

- **시간 제한**: `PolicyManager`에 스케줄 추가, 이벤트 처리 시 시간 체크
- **원격 정책**: Firebase/REST API로 부모 폰에서 실시간 정책 변경
- **쇼츠 차단**: `canRetrieveWindowContent=true`로 전환 + UI 요소 분석
- **브라우저 차단**: 브라우저 URL 바 감시
- **사용량 리포트**: Room DB에 차단 로그 저장 → 서버 동기화
- **탬퍼 감지**: 접근성 서비스 비활성화 시 부모에게 알림
