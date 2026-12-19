# GameShelf - 개인 게임 라이브러리

중간고사 기획안 기반 Android 네이티브 앱. 게임과 기록을 직접 입력하며 외부 API, 계정, 서버를 사용하지 않습니다.

## 실행 방법 (Windows)
1. 프로젝트를 다운로드하거나 clone 합니다.
2. 프로젝트 루트의 준비하기.bat을 한 번 실행하여 공식 Gradle 8.11.1 Wrapper 파일을 내려받습니다(인터넷 필요).
3. Android Studio에서 File > Open으로 settings.gradle.kts가 있는 GameShelf 폴더를 엽니다.
4. Gradle JDK 17 (또는 호환 내장 JDK)와 Android SDK Platform 36을 설치합니다.
5. File > Sync Project with Gradle Files 이후 에뮬레이터 또는 실기기에서 app을 실행합니다.
6. 터미널에서 gradlew.bat testDebugUnitTest assembleDebug로 단위 테스트 및 APK 빌드를 수행합니다.

## 개발 환경
Kotlin 2.1.21, AGP 8.10.1, Gradle 8.11.1, compile SDK 36 / target 35 / min 24, JDK 17, Fragment, Navigation, ViewBinding, RecyclerView, Room 2.7.2 (KAPT), Coroutine.

## 기능
- 게임 등록/목록/상세/수정/삭제, 제목 검색 및 상태 필터
- 플레이 기록 등록·수정·삭제와 누적 시간 합산
- 업적 등록·수정·삭제, 달성 여부 및 날짜, 등록한 업적 기준 달성률
- Room의 games, play_records, achievements 3개 테이블과 FK CASCADE

## 화면 구조
GameListFragment → GameDetailFragment → GameRecordFragment.
GameListFragment 또는 GameDetailFragment → GameFormFragment.

## 기획 대비 변경
게임 메모 컬럼 추가, 기록과 업적 목록 전환 방식, 삭제 확인 대화상자, SDK 36/target 35.

## GitHub Actions
Actions의 Android build and emulator tests에서 JVM 단위 테스트, 실제 APK 빌드, API 35 에뮬레이터 테스트를 진행합니다. 성공 여부는 실제 워크플로 결과를 확인해야 합니다. 테스트 결과와 APK, 가능한 화면 캡처는 gameshelf-ci-results artifact에 업로드됩니다.
