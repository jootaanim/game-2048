# 초간단 2048 (Simple 2048)

스와이프·방향키로 타일을 밀어 같은 숫자를 합치는 2048 퍼즐 안드로이드 앱입니다.
깔끔한 모던 핀테크 스타일 UI, 실행 취소 최대 10회, 진행 상태 자동 저장, 보드 크기 3×3·4×4·5×5,
보드 크기별 기록, 라이트/다크 테마, 10개 언어, 하단 Google AdMob 배너를 갖추고 있습니다.

> v1.0.3 (Rule 16): 설정 탭에서 제목만 봐도 알 수 있는 항목의 회색 부제를 정리했습니다 — 상단 `설정` 부제, `앱 공유하기`·`개발자의 다른 앱 보기` 부제, `문의 페이지`·`개인정보처리방침` 부제를 없앴습니다. `보드 크기` 설명, `게임`(진동·소리) 설명, `문의하기 · 앱 정보` 이메일 부제, `앱 버전` 아래 안내 문구 2문단은 그대로 유지합니다. v1.0.2의 Rule 14(설정 탭 최상단 공유·개발자 앱)·Rule 13(G 등급 광고 상한)·헤더 `i` 버튼 제거는 그대로입니다.

- **앱 이름**: 초간단 2048 (`en` Simple 2048)
- **패키지명**: `com.jootaanim.game2048`
- **버전**: v1.0.3 (`versionCode 4`)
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
- **설정 탭(v1.0.3, Rule 16)**: 맨 위 **`앱 공유하기`**·**`개발자의 다른 앱 보기`** 카드, 화면 테마(시스템/라이트/다크), 보드 크기(3×3·4×4·5×5, 크기별 게임 분리 안내), 진동·소리(동작 설명), 앱 언어, 문의하기 · 앱 정보(운영자 이메일 부제 + `앱 버전` 아래 기기 저장·AdMob 안내 2문단). 제목만 봐도 아는 항목에는 회색 부제를 두지 않습니다.
- **공유 · 개발자 앱(v1.0.2, Rule 14)**: 설정 탭 제일 위 카드의 `앱 공유하기`는 `Intent.ACTION_SEND`(`text/plain`) 시스템 공유 시트로 앱 이름·간단 소개·`https://play.google.com/store/apps/details?id=com.jootaanim.game2048`를 공유하고, `개발자의 다른 앱 보기`는 `Intent.ACTION_VIEW`로 `https://jootaanim.github.io/`를 엽니다. 두 버튼 모두 `ActivityNotFoundException`을 안전하게 처리하며 10개 언어 문자열을 제공합니다. **인앱 결제·유료 기능 없음(무료 + AdMob 광고 전용)**.
- **문의하기 · 앱 정보**: 설정 탭의 `문의하기 · 앱 정보` 행에서 열기(헤더 `i` 버튼 없음). 운영자 `psdus`, 이메일 `psdus0331@gmail.com` 열기/복사, `contact.html`·`privacy-policy.html` 링크

## 구조

- 루트 세로 `LinearLayout` 3단: `[본문 weight=1] / [AdMob 배너 슬롯] / [하단 3탭 바]`
  - 배너 로드 전·실패 시 슬롯은 `GONE`(높이 0)이라 본문·버튼을 가리지 않습니다.
- 하단 탭: `게임` / `기록` / `설정`
- AdMob(psdus0331@gmail.com): 앱 **Simple 2048** `ca-app-pub-4656291081553950~4791124101`, 배너 `banner_main` `ca-app-pub-4656291081553950/4299123336`
  - 디버그 빌드는 Google 공식 테스트 ID(앱 `ca-app-pub-3940256099942544~3347511713` / 배너 `ca-app-pub-3940256099942544/6300978111`)를 사용합니다.
  - 광고는 전체이용가(G 등급) 상한으로 요청합니다 — `MobileAds.initialize` 직전에 `RequestConfiguration.setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)`를 적용해 18세 이상 성인·도박·주류·선정적 광고를 차단합니다(가이드 13번).

## 소스

| 파일 | 설명 |
| --- | --- |
| `app/src/main/java/com/jootaanim/game2048/Game2048Logic.kt` | 2048 규칙 순수 함수(합치기·이동·게임 오버/승리 감지·새 타일) |
| `Game2048Store.kt` | 진행 상태·실행 취소 기록·보드 크기별 기록·설정 로컬 저장(SharedPreferences/JSON) |
| `BoardView.kt` | 보드 커스텀 뷰(타일 그리기, 스와이프 제스처, 합치기/새 타일 애니메이션) |
| `MainActivity.kt` | 화면 틀·게임 상태·테마/언어·AdMob 배너·앱 공유/개발자 앱 열기·키보드 방향키 |
| `GameScreen.kt` / `RecordsScreen.kt` / `SettingsScreen.kt` | 게임·기록·설정(앱 공유·다른 앱 보기 카드 포함)·문의하기 화면 |
| `Ui.kt` | 공통 UI 도구(타일 색상·둥근 카드·칩 버튼·플로우 레이아웃) |
| `app/src/test/...` | Robolectric API 35 테스트(규칙·저장·화면·10개 언어·브랜드 표기 0건·배너 비겹침·Rule 14·스크린샷) |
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

게임 진행 상태·기록·설정은 기기 내부에만 저장되며 서버로 전송하지 않습니다. 하단에는 Google AdMob 배너 광고가 게재되며, 인앱 결제나 유료 기능은 없습니다.
자세한 내용은 [개인정보처리방침](https://jootaanim.github.io/game-2048/privacy-policy.html)을 참고하세요.
