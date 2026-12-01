// PyxiSUMO — Java 판 (Gradle 멀티 모듈)
// PyxiSUMO — Java版（Gradle マルチモジュール）
//
//   core : 순수 Java 규칙 (지위·성적·예측 규칙·이름 표기). 외부 라이브러리 없음.
//          純粋な Java のルール（番付・成績・予想ルール・名前表記）。外部ライブラリなし。
//   app  : Spring Boot — Sumo-API 수집, DB 저장, 명령 실행 / 서버 모드.
//          Spring Boot — Sumo-API 収集、DB 保存、コマンド実行／サーバーモード。
rootProject.name = "pyxisumo"
include("core", "app")
