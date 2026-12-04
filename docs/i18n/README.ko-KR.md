# 삼국살 — 비공식 Android WebView 클라이언트

**Kotlin과 Jetpack Compose로 제작한 삼국살 공식 웹 게임용 Android WebView 래퍼입니다.** 개인 학습 및 사용을 위해 가로 화면과 몰입형 전체 화면을 제공합니다.

> **비공식 프로젝트입니다.** 게임 운영사나 권리자와 제휴·승인·협력 관계가 없습니다. 게임 서버 또는 오프라인 게임을 제공하지 않습니다.

**문서 언어:** [English](../../README.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja-JP.md) · **한국어** · [Español](README.es-ES.md) · [Français](README.fr-FR.md)

## APK 다운로드

[GitHub Releases](https://github.com/fox5211111/Legends-of-the-Three-Kingdoms/releases/tag/v1.0-personal)의 **Assets** 항목에서 개인용 사전 릴리스 APK를 다운로드할 수 있습니다.

## 프로젝트 개요

| 항목 | 내용 |
| --- | --- |
| 앱 이름 | 삼국살 / 三国杀 (SanGuoSha) |
| 종류 | 비공식 Android WebView 래퍼 |
| 기술 | Kotlin, Jetpack Compose, Material 3 |
| 웹 엔진 | Android System WebView |
| 공식 웹사이트 | [www.sanguosha.com](https://www.sanguosha.com/) |
| 최소 Android | Android 7.0 (API 24) |
| 현재 버전 설정 | `versionName = "1.0"`, `versionCode = 1` |
| 애플리케이션 ID | `com.aistudio.sanguosha.webapp` |

## 주요 기능

- **공식 웹 게임 접속:** WebView에서 공식 사이트를 로드하고 필요 시 외부 링크를 Android로 전달합니다.
- **가로·전체 화면:** 몰입형 게임 화면을 제공합니다.
- **Fox 시작 화면:** 짧은 동영상과 재생 실패 시 대체 화면이 있습니다.
- **고지 및 설정:** 최초 이용 시 면책 고지를 표시하며 ‘다시 표시하지 않음’ 설정을 로컬에 저장합니다.
- **웹 세션 지원:** 쿠키, DOM Storage 및 기본 캐시를 사용합니다. 로그인 유지 여부는 웹사이트에도 영향을 받습니다.
- **생명주기 관리:** 백그라운드 이동 시 WebView 타이머와 HTML `<audio>` / `<video>` 요소의 일시 중지 및 재개를 처리합니다. 모든 Web Audio나 iframe 소리를 제어한다고 보장하지는 않습니다.
- **오류 처리:** 네트워크 오류, SSL 인증서 문제, Renderer 프로세스 종료를 구분합니다.
- **Renderer 복구:** 지원되는 Android에서 손상된 WebView를 해제하고 사용자가 ‘새로고침’을 누르면 새 세션을 생성합니다.
- **뒤로 가기:** 웹 기록 이동 및 루트 화면에서 두 번 눌러 종료합니다.

**주의:** Renderer 종료 이후 새로고침하면 저장되지 않은 게임 진행 상황이 사라질 수 있습니다.

## 구조 및 테스트

`MainActivity` 하나와 Compose 화면을 사용하며, `AndroidView`에 `WebView`를 포함합니다. `WebViewLifecycleCoordinator`는 생명주기·비동기 JS 콜백·해제를 담당하고 `GameWebViewSessionManager`는 세션 ID와 오류·복구 상태를 관리합니다. JUnit/Robolectric 테스트 및 Roborazzi 의존성이 포함됩니다.

주요 파일: `MainActivity.kt`, `ui/screens/GameScreen.kt`, `FoxStartupScreen.kt`, `DisclaimerScreen.kt`, `ui/components/ErrorOverlay.kt`, `WebViewLifecycleCoordinatorTest.kt`.

## 설치 및 빌드

1. Android Studio와 호환되는 Android SDK, JDK, Gradle 환경을 준비합니다.
2. 저장소를 복제합니다.

   ```bash
   git clone https://github.com/fox5211111/Legends-of-the-Three-Kingdoms.git
   ```

3. Android Studio에서 프로젝트를 열고 Gradle을 동기화합니다.
4. 로컬 Debug 서명 구성을 확인합니다.
5. USB 디버깅을 켠 Android 7.0+ 기기에서 **Debug** 빌드를 실행합니다. 공식 사이트 연결이 필요합니다.

macOS/Linux 또는 호환 셸:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

**Windows:** 현재 저장소에는 `gradlew`만 있고 `gradlew.bat`는 없습니다. Android Studio의 Gradle 작업 등을 이용하세요.

**서명:** Debug 구성은 프로젝트 루트의 `debug.keystore`를 사용하지만 이 파일은 Git에 포함되지 않습니다. 새 개발 환경에서는 로컬 키 설정이 필요할 수 있습니다. 기존 앱을 덮어쓰려면 동일한 애플리케이션 ID와 서명 인증서를 유지해야 합니다. 키 파일과 암호를 커밋하지 마세요.

이 저장소는 주로 개인용 **Debug 빌드**를 위한 것입니다.

## 개발 경과와 제한 사항

| 단계 | 내용 |
| --- | --- |
| 1 | WebView 생명주기, 오디오, 자원 해제 |
| 2 | 미사용 Gradle 의존성 정리 |
| 3A | OPPO K13 Turbo 실제 기기 테스트 및 메모리 관찰 |
| 3B | Renderer 종료 복구, 세션 분리, 오류 재시도 |

2단계 로컬 Debug APK 비교 결과는 약 **21.72 MiB → 16.04 MiB**(약 **26.12%** 감소)였습니다. 환경에 따른 크기나 다른 기기에서의 성능을 보장하지 않습니다.

검토 기준 커밋: [`0dd22e5`](https://github.com/fox5211111/Legends-of-the-Three-Kingdoms/commit/0dd22e517298d2dd55bbdd962d5ecbfbe3bf7caa).

공식 웹사이트, 네트워크, Android System WebView에 의존합니다. `onRenderProcessGone()`은 API 26 이상에서만 사용할 수 있어 API 24–25에는 동일한 복구 콜백이 없습니다.

**언어 메뉴는 GitHub 문서 번역만 의미하며 앱 UI가 해당 언어로 현지화되었다는 뜻은 아닙니다.**

**면책 조항:** 이 프로젝트는 삼국살 공식 애플리케이션이 아니며 운영사 또는 권리자와 관계가 없습니다. 게임 이름, 상표, 이미지, 웹 콘텐츠 등의 권리는 각 권리자에게 있습니다. 공식 사이트의 이용 약관과 관련 법률을 준수하세요. 현재 `LICENSE` 파일이 없으므로 공개된 소스라고 해서 재배포 권한이 부여되는 것은 아닙니다.
