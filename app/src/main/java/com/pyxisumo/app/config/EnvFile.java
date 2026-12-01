package com.pyxisumo.app.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 파이썬판이 쓰는 .env 파일(C:\pyxisumo\.env)에서 DATABASE_URL 등을 읽는다.
 * 환경 변수에 이미 있으면 그것이 우선한다 (GitHub Actions 는 환경 변수로 준다).
 * <br>Python 版が使う .env ファイルから DATABASE_URL などを読む。
 * 環境変数に既にあればそれが優先（GitHub Actions は環境変数で渡す）。
 *
 * <p>파일 위치는 PYXISUMO_ENV_FILE 로 바꿀 수 있다 / ファイルの場所は PYXISUMO_ENV_FILE で変更できる。
 */
public final class EnvFile {

    private EnvFile() {}

    /** 기본 위치 / 既定の場所 */
    public static final String DEFAULT = "C:/pyxisumo/.env";

    /** @return 읽은 파일 (없으면 null) / 読んだファイル（なければ null） */
    public static Path load() {
        String where = firstNonBlank(System.getenv("PYXISUMO_ENV_FILE"), System.getProperty("pyxisumo.env-file"));
        Path[] candidates = where != null
            ? new Path[] {Path.of(where)}
            : new Path[] {Path.of(".env"), Path.of("../pyxisumo/.env"), Path.of(DEFAULT)};
        for (Path p : candidates) {
            if (Files.isRegularFile(p)) {
                apply(p);
                return p;
            }
        }
        return null;
    }

    /** KEY=VALUE 줄을 읽어, 환경 변수·시스템 속성에 없는 것만 시스템 속성으로 넣는다 */
    static void apply(Path p) {
        try {
            for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
                String t = line.strip();
                if (t.startsWith("\uFEFF")) t = t.substring(1);         // 메모장의 BOM / メモ帳の BOM
                if (t.isEmpty() || t.startsWith("#") || !t.contains("=")) continue;
                String k = t.substring(0, t.indexOf('=')).strip();
                String v = t.substring(t.indexOf('=') + 1).strip();
                if (System.getenv(k) == null && System.getProperty(k) == null) System.setProperty(k, v);
            }
        } catch (IOException e) {
            throw new IllegalStateException(".env 를 읽지 못했습니다 / .env を読めませんでした: " + p, e);
        }
    }

    /** 환경 변수 → 시스템 속성 순서로 찾는다 / 環境変数 → システムプロパティの順で探す */
    public static String get(String key) {
        return firstNonBlank(System.getenv(key), System.getProperty(key));
    }

    private static String firstNonBlank(String... vs) {
        for (String v : vs) if (v != null && !v.isBlank()) return v;
        return null;
    }
}
