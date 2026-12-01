// core — 순수 Java 규칙 모듈 (외부 라이브러리 없음)
// core — 純粋な Java ルールのモジュール（外部ライブラリなし）
plugins {
    `java-library`
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.12.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
