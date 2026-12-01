// 모든 모듈 공통 설정 / 全モジュール共通設定
plugins {
    java
    // IntelliJ 가 Gradle 을 읽을 때 아래 'idea' 설정(검색에서 뺄 폴더)을 따른다
    // IntelliJ が Gradle を読み込むとき、下の 'idea' 設定（検索から外すフォルダ）に従う
    idea
}

// IntelliJ 에서 뺄 폴더 — 화면(web) 쪽이 만드는 큰 폴더는 IntelliJ 가 색인하지 않게 한다 (VS Code 담당)
// IntelliJ から外すフォルダ — 画面（web）側が作る大きなフォルダは IntelliJ が索引しないようにする（VS Code 担当）
idea {
    module {
        excludeDirs.addAll(listOf(
            file("web/node_modules"),   // npm 부품 / npm の部品
            file("web/.next"),          // Next.js 임시 / Next.js の一時ファイル
            file("web/out"),            // 완성된 사이트 / 完成したサイト
            file("web/check-out"),      // 비교용 사이트 / 比較用サイト
            file("web/data"),           // Java 가 만든 자료 (약 7천 개) / Java が作ったデータ（約7千個）
        ))
    }
}

allprojects {
    group = "com.pyxisumo"
    version = "0.1.0"
    repositories {
        mavenCentral()
    }
}

subprojects {
    apply(plugin = "java")

    // Java 21 로 빌드한다 (IntelliJ 의 Gradle JVM 도 21 로 맞출 것)
    // Java 21 でビルドする（IntelliJ の Gradle JVM も 21 に合わせること）
    extensions.configure<JavaPluginExtension> {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(21))
        }
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"            // 한국어·일본어 주석 / 韓国語・日本語コメント
        options.compilerArgs.add("-parameters")
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        // 테스트 출력도 UTF-8 로 (Windows 콘솔에서 글자가 깨지지 않게)
        // テスト出力も UTF-8 で（Windows コンソールで文字化けしないように）
        systemProperty("file.encoding", "UTF-8")
        testLogging {
            events("failed")
            exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        }
    }
}
