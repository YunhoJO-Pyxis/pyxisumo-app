package com.pyxisumo.app.config;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 파이썬판과 같은 DATABASE_URL('postgresql://사용자:비밀번호@주소:포트/DB?sslmode=require')을
 * Java(JDBC)가 쓰는 모양으로 바꾼다. 그래서 접속 정보를 새로 만들 필요가 없다.
 * <br>Python 版と同じ DATABASE_URL を Java（JDBC）が使う形に変換する。だから接続情報を新しく作る必要がない。
 *
 * <ul>
 *   <li>stringtype=unspecified — 날짜 같은 값을 글자로 넘겨도 DB 가 알아서 맞춘다 (파이썬과 같은 동작).
 *       <br>日付などを文字列で渡しても DB が型を合わせる（Python と同じ動作）。</li>
 *   <li>Supabase 의 연결 풀(포트 6543)이면 prepareThreshold=0 — 풀에서는 미리 준비된 SQL 을 쓸 수 없다.
 *       <br>Supabase の接続プール（ポート 6543）なら prepareThreshold=0 — プールでは準備済み SQL を使えない。</li>
 * </ul>
 */
public record DatabaseUrl(String jdbcUrl, String user, String password) {

    public static DatabaseUrl parse(String url) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException(
                "DATABASE_URL 이 없습니다 / DATABASE_URL がありません. "
                    + "예 / 例: postgresql://postgres:PW@db.xxxx.supabase.co:5432/postgres?sslmode=require");
        }
        String s = url.strip();
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() > 1) s = s.substring(1, s.length() - 1);
        if (s.startsWith("jdbc:")) return new DatabaseUrl(s, null, null);   // 이미 JDBC 모양 / 既に JDBC 形式
        if (!s.startsWith("postgresql://") && !s.startsWith("postgres://")) {
            throw new IllegalArgumentException("postgresql:// 로 시작해야 합니다 / postgresql:// で始まる必要があります");
        }
        URI u = URI.create(s.replaceFirst("^postgres(ql)?://", "http://"));
        String user = null;
        String password = null;
        String info = u.getRawUserInfo();
        if (info != null) {
            int c = info.indexOf(':');
            user = dec(c >= 0 ? info.substring(0, c) : info);
            password = c >= 0 ? dec(info.substring(c + 1)) : null;
        }
        int port = u.getPort() > 0 ? u.getPort() : 5432;
        String db = u.getRawPath() == null || u.getRawPath().length() <= 1 ? "postgres" : u.getRawPath().substring(1);

        List<String> params = new ArrayList<>();
        if (u.getRawQuery() != null && !u.getRawQuery().isEmpty()) params.add(u.getRawQuery());
        if (!s.contains("stringtype=")) params.add("stringtype=unspecified");
        if (port == 6543 && !s.contains("prepareThreshold=")) params.add("prepareThreshold=0");
        String jdbc = "jdbc:postgresql://" + u.getHost() + ":" + port + "/" + db
            + (params.isEmpty() ? "" : "?" + String.join("&", params));
        return new DatabaseUrl(jdbc, user, password);
    }

    private static String dec(String s) {
        return URLDecoder.decode(s.replace("+", "%2B"), StandardCharsets.UTF_8);
    }

    /** 화면에 찍을 때 비밀번호를 가린다 / 表示するときパスワードを隠す */
    @Override
    public String toString() {
        return jdbcUrl + " (user=" + user + ", password=" + (password == null ? "없음" : "****") + ")";
    }
}
