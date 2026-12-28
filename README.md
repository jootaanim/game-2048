# 초간단 2048 (Simple 2048)

스와이프·방향키로 타일을 밀어 같은 숫자를 합치는 2048 퍼즐 안드로이드 앱입니다.
깔끔한 모던 핀테크 스타일 UI, 실행 취소 최대 10회, 진행 상태 자동 저장, 보드 크기 3×3·4×4·5×5,
보드 크기별 기록, 라이트/다크 테마, 10개 언어, 하단 Google AdMob 배너를 갖추고 있습니다.

- **앱 이름**: 초간단 2048 (`en` Simple 2048)
- **패키지명**: `com.jootaanim.game2048`
- **버전**: v1.0.0 (`versionCode 1`)
- **지원 언어**: ko · en(기본) · ja · zh-TW · es · pt-BR · de · fr · id · vi (그 외 언어는 영어 폴백)
- **웹 페이지**: https://jootaanim.github.io/game-2048/ · [문의하기](https://jootaanim.github.io/game-2048/contact.html) · [개인정보처리방침](https://jootaanim.github.io/game-2048/privacy-policy.html)

## 주요 기능

- **2048 엔진**: 상·하·좌·우 스와이프 제스처와 키보드 방향키(W·A·S·D 포함) 지원, 한 번의 이동에서 타일은 한 번만 합쳐지는 규칙(더블 머지 방지)
- **시각 피드백**: 합쳐진 타일은 살짝 커졌다 돌아오고 새 타일은 작게 나타나는 애니메이션, 합칠 때 진동·소리(설정에서 켜고 끄기)
- **실행 취소(Undo)**: 최대 10회, 남은 횟수를 버튼에 표시
- **새 게임**: 점수가 있을 때는 한 번 확인 후 시작, 보드 크기별 진행 중인 게임을 따로 저장
- **2048 달성**: 축하 카드 → “계속하기”로 끝없이 이어서 플레이(4096·8192 도전)
- **게임 오버 감지**: 더 이상 움직일 수 없으면 게임 오버 카드와 점수 표시
- **진행 상태 자동 저장**: 앱을 닫아도 보드·점수·실행 취소 기록이 남아 이어서 하기
- **기록 탭**: 보드 크기별 최고 점수, 최고 타일, 플레이 횟수, 2048 클리어 횟수(로컬 저장), 기록 초기화
- **설정 탭**: 화면 테마(시스템/라이트/다크), 보드 크기(3×3·4×4·5×5), 진동·소리, 앱 언어, 문의하기 · 앱 정보
- **문의하기 · 앱 정보**: 헤더 우측 `i` 버튼·설정에서 열기. 운영자 `psdus`, 이메일 `psdus0331@gmail.com` 열기/복사, `contact.html`·`privacy-policy.html` 링크

## 구조

- 루트 세로 `LinearLayout` 3단: `[본문 weight=1] / [AdMob 배너 슬롯] / [하단 3탭 바]`
  - 배너 로드 전·실패 시 슬롯은 `GONE`(높이 0)이라 본문·버튼을 가리지 않습니다.
- 하단 탭: `게임` / `기록` / `설정`
- AdMob(psdus0331@gmail.com): 앱 **Simple 2048** `ca-app-pub-4656291081553950~4791124101`, 배너 `banner_main` `ca-app-pub-4656291081553950/4299123336`
  - 디버그 빌드는 Google 공식 테스트 ID(앱 `ca-app-pub-3940256099942544~3347511713` / 배너 `ca-app-pub-3940256099942544/6300978111`)를 사용합니다.

## 소스

| 파일 | 설명 |
| --- | --- |
| `app/src/main/java/com/jootaanim/game2048/Game2048Logic.kt` | 2048 규칙 순수 함수(합치기·이동·게임 오버/승리 감지·새 타일) |
| `Game2048Store.kt` | 진행 상태·실행 취소 기록·보드 크기별 기록·설정 로컬 저장(SharedPreferences/JSON) |
| `BoardView.kt` | 보드 커스텀 뷰(타일 그리기, 스와이프 제스처, 합치기/새 타일 애니메이션) |
| `MainActivity.kt` | 화면 틀·게임 상태·테마/언어·AdMob 배너·키보드 방향키 |
| `GameScreen.kt` / `RecordsScreen.kt` / `SettingsScreen.kt` | 게임·기록·설정·문의하기 화면 |
| `Ui.kt` | 공통 UI 도구(타일 색상·둥근 카드·칩 버튼·플로우 레이아웃) |
| `app/src/test/...` | Robolectric API 35 테스트(규칙·저장·화면·10개 언어·브랜드 표기 0건·배너 비겹침·스크린샷) |
| `tools/` | 아이콘·피처 그래픽·문자열·스토어 문구 생성 스크립트 |
| `docs/` | GitHub Pages(앱 소개·문의하기·개인정보처리방침) |

## 빌드 · 테스트

```bash
# 테스트 (debug + release 변형)
./gradlew testDebugUnitTest testReleaseUnitTest

# 릴리스 서명 빌드 (키 파일·비밀번호는 저장소에 커밋하지 않음)
RELEASE_SIGNING_PROPERTIES=/path/to/keystore.properties ./gradlew assembleRelease bundleRelease
```

## 개인정보

게임 진행 상태·기록·설정은 기기 내부에만 저장되며 서버로 전송하지 않습니다. 하단에는 Google AdMob 배너 광고가 게재됩니다.
자세한 내용은 [개인정보처리방침](https://jootaanim.github.io/game-2048/privacy-policy.html)을 참고하세요.
