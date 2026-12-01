// 모든 모듈 공통 설정 / 全モジュール共通設定
plugins {
    java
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
