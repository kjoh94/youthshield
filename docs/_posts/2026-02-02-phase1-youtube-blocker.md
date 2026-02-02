---
layout: default
title: "Phase 1 완료: 유튜브 차단 앱 개발기"
date: 2026-02-02
---

# Phase 1 완료: 유튜브 차단 앱 개발기

## 왜 만들었나

아들이 유튜브를 너무 많이 봐서, 폰에서 유튜브 앱을 강제로 차단하는 앱을 만들기로 했다. 부모가 몰래 설치해서 동작시키고, 앱 아이콘도 숨길 수 있어야 한다.

## 기술 스택

- **언어**: Kotlin
- **타겟**: Android 8.0+ (갤럭시)
- **빌드**: Gradle 8.2 + AGP 8.2.0
- **핵심**: AccessibilityService

## 어떻게 동작하는가

### 1. 앱 감지 (AccessibilityService)

Android의 접근성 서비스를 활용한다. `TYPE_WINDOW_STATE_CHANGED` 이벤트를 감지하면, 현재 포그라운드 앱의 패키지명을 확인한다.

```kotlin
override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
        val packageName = event.packageName?.toString() ?: return
        if (PolicyManager.isBlocked(packageName)) {
            // 홈으로 이동
            performGlobalAction(GLOBAL_ACTION_HOME)
        }
    }
}
```

### 2. 차단 동작

차단 대상 앱이 감지되면 `GLOBAL_ACTION_HOME`으로 즉시 홈 화면으로 이동시킨다. 사용자 입장에서는 유튜브를 열자마자 바로 튕기는 것처럼 보인다.

### 3. 프로세스 유지

`KeepAliveService`라는 Foreground Service가 항상 동작하면서 프로세스가 죽지 않도록 유지한다. Android 8.0 이상에서는 백그라운드 제한이 있어서 Foreground Service가 필수다.

### 4. 재부팅 대응

`BootReceiver`가 `BOOT_COMPLETED` 브로드캐스트를 받아서 서비스를 자동 시작한다. 삼성 갤럭시의 `QUICKBOOT_POWERON`도 처리한다.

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

## 보안 기능

- **PIN 인증**: 앱 실행 시 4자리 PIN 입력 필요. 최초 실행 시 PIN 생성, 이후 PIN 검증.
- **아이콘 숨김**: `activity-alias`를 활용해서 런처에서 앱 아이콘을 숨길 수 있다. 다이얼러에서 특정 코드를 입력하면 다시 표시.

## 현재 한계

- 유튜브 앱 전체 차단만 가능 (쇼츠만 차단 같은 세밀한 제어 불가)
- 시간대별 제한 없음 (24시간 차단 or 해제)
- 정책 변경하려면 앱에 직접 접근해야 함 (원격 제어 불가)

## 다음 계획 (Phase 2+)

- 시간대별 차단/허용 스케줄
- 쇼츠만 선별 차단
- Firebase Remote Config로 원격 정책 변경
- 사용 통계 수집 및 리포트
