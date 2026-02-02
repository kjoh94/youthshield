---
layout: default
title: Home
---

# YouthShield

자녀 스마트폰에서 유튜브 등 특정 앱 사용을 제어하는 안드로이드 앱입니다.

## 주요 기능

- **유튜브 앱 차단**: AccessibilityService로 실시간 감지 → 홈 화면 이동
- **백그라운드 유지**: Foreground Service로 프로세스 상시 동작
- **자동 시작**: 재부팅 시 자동 실행 (삼성 갤럭시 지원)
- **아이콘 숨김**: 런처에서 앱 아이콘 숨김/표시 전환
- **PIN 보호**: 설정 접근 시 PIN 인증 필요

## 개발 일지

{% for post in site.posts %}
- [{{ post.title }}]({{ post.url | prepend: site.baseurl }}) ({{ post.date | date: "%Y-%m-%d" }})
{% endfor %}

## 링크

- [GitHub 저장소](https://github.com/kjoh94/youthshield)
- [개발 계획 (PLAN.md)](https://github.com/kjoh94/youthshield/blob/master/PLAN.md)
