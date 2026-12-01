// app — Spring Boot 애플리케이션 (수집·DB·명령·서버 모드)
// app — Spring Boot アプリケーション（収集・DB・コマンド・サーバーモード）
plugins {
    id("org.springframework.boot") version "3.5.6"
    id("io.spring.dependency-management") version "1.1.7"
}

dependencies {
    implementation(project(":core"))

    // 웹(서버 모드의 REST API) + JSON(Jackson) / Web（サーバーモードの REST API）+ JSON（Jackson）
    implementation("org.springframework.boot:spring-boot-starter-web")
    // DB 읽기 — Spring Data JPA (entity · repository) / DB の読み取り — Spring Data JPA（entity・repository）
    //   JdbcTemplate(자료 받기 쓰기용)도 함께 들어 있다 / JdbcTemplate（データ取得の書き込み用）も含まれる
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    // 표 구조 관리 (db/migration/*.sql) / テーブル構造の管理（db/migration/*.sql）
    implementation("org.flywaydb:flyway-core")
    implementation("org.flywaydb:flyway-database-postgresql")
    runtimeOnly("org.postgresql:postgresql")

    // Lombok — @Getter, @RequiredArgsConstructor, @Slf4j 같은 어노테이션으로 반복 코드를 줄인다
    // Lombok — @Getter・@RequiredArgsConstructor・@Slf4j などのアノテーションで定型コードを減らす
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    testCompileOnly("org.projectlombok:lombok")
    testAnnotationProcessor("org.projectlombok:lombok")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// 실행 파일 이름: app/build/libs/pyxisumo.jar / 実行ファイル名
tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    archiveFileName.set("pyxisumo.jar")
}
tasks.named<Jar>("jar") { enabled = false }
