package com.pyxisumo.app.service.ingest;

import com.fasterxml.jackson.databind.JsonNode;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * API 가 준 값을 DB 에 넣을 모양으로 바꾸는 작은 함수들.
 * <br>API が返した値を DB に入れる形に変える小さな関数群。
 *
 * <p>파이썬 원본: pyxisumo/ingest.py 의 as_int · as_id · as_num · as_basho_id · as_date · slugify
 * — 경계 동작(0, 빈 문자열, 시각이 붙은 날짜 등)까지 그대로 옮겼다.
 * <br>境界の動作（0、空文字、時刻付きの日付など）までそのまま移した。
 */
public final class Values {

    private Values() {}

    /** 일본 시간 (스모의 날짜는 전부 일본 기준) / 日本時間（相撲の日付はすべて日本基準） */
    public static final ZoneId JST = ZoneId.of("Asia/Tokyo");

    /** JSON 값 → Java 값 (문자열·숫자·참거짓·null) / JSON の値 → Java の値 */
    public static Object raw(JsonNode v) {
        if (v == null || v.isNull() || v.isMissingNode()) return null;
        if (v.isTextual()) return v.asText();
        if (v.isIntegralNumber()) return v.asLong();
        if (v.isNumber()) return v.asDouble();
        if (v.isBoolean()) return v.asBoolean();
        return v.toString();
    }

    /** 파이썬의 str(v) 와 같은 글자 / Python の str(v) と同じ文字列 */
    private static String str(JsonNode v) {
        if (v.isBoolean()) return v.asBoolean() ? "True" : "False";
        return v.asText();
    }

    private static boolean isBlank(JsonNode v) {
        return v == null || v.isNull() || v.isMissingNode() || (v.isTextual() && v.asText().isEmpty());
    }

    /**
     * 정수로. 비었거나 정수가 아니면 def. ("3.0" 처럼 소수점이 있으면 정수가 아니다 — 파이썬 int("3.0") 과 같게)
     * <br>整数に。空か整数でなければ def。（"3.0" のように小数点があれば整数ではない — Python の int("3.0") と同じ）
     */
    public static Long asInt(JsonNode v, Long def) {
        if (isBlank(v)) return def;
        try {
            return Long.parseLong(str(v).strip());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    /**
     * 선수 번호. <b>0 은 '없음'</b> — API 는 아직 안 치른 대전의 승자를 0 으로 준다.
     * <br>力士番号。<b>0 は「なし」</b> — API は未実施の取組の勝者を 0 で返す。
     */
    public static Long asId(JsonNode v) {
        Long n = asInt(v, null);
        return n == null || n == 0 ? null : n;
    }

    /** 실수로 (키·몸무게). 0 은 0.0 / 実数に（身長・体重）。0 は 0.0 */
    public static Double asNum(JsonNode v) {
        if (isBlank(v)) return null;
        if (v.isNumber()) return v.asDouble();
        if (v.isBoolean()) return v.asBoolean() ? 1.0 : 0.0;
        try {
            return Double.parseDouble(v.asText().strip());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** '2026.09', '202609', '2026-09' → '202609' */
    public static String asBashoId(JsonNode v) {
        if (isBlank(v)) return null;
        String digits = str(v).replaceAll("(?U)\\D", "");
        return digits.length() >= 6 ? digits.substring(0, 6) : null;
    }

    private static final Pattern YMD = Pattern.compile("(\\d{4})[-/.]?(\\d{2})[-/.]?(\\d{2})");

    /**
     * 날짜 → 'YYYY-MM-DD'. <b>시각과 시간대가 붙어 있으면 일본 시간으로 읽는다.</b>
     * API 는 초일을 '2026-09-12T15:00:00Z' 처럼 주는데, 이것은 일본 시간 9월 13일 0시다.
     * 앞 10글자만 자르면 하루 이른 9월 12일이 된다 (실제로 사이트가 하루 앞서 간 적이 있다).
     * <br>日付 → 'YYYY-MM-DD'。<b>時刻とタイムゾーンが付いていれば日本時間で読む。</b>
     * API は初日を '2026-09-12T15:00:00Z' のように返すが、これは日本時間の 9月13日 0時。
     */
    public static String asDate(JsonNode v) {
        if (isBlank(v)) return null;
        String s = str(v).strip();
        String iso = s.replace("Z", "+00:00");
        if (iso.contains("T") || iso.contains(" ")) {
            try {
                OffsetDateTime dt = OffsetDateTime.parse(iso.replace(' ', 'T'));
                return dt.atZoneSameInstant(JST).toLocalDate().toString();
            } catch (DateTimeParseException e) {
                // 시간대가 없으면 아래에서 날짜만 읽는다 / タイムゾーンがなければ下で日付だけ読む
            }
        }
        Matcher m = YMD.matcher(s);
        return m.lookingAt() ? m.group(1) + "-" + m.group(2) + "-" + m.group(3) : null;
    }

    /** 오늘 날짜 (일본 시간) / 今日の日付（日本時間） */
    public static LocalDate todayJst() {
        return LocalDate.now(JST);
    }

    /** 헤야 영문명 → slug. 'Isegahama' → 'isegahama' / 部屋の英語名 → slug */
    public static String slugify(String name) {
        String s = Normalizer.normalize(name == null ? "" : name, Normalizer.Form.NFKD).strip().toLowerCase(Locale.ROOT);
        s = s.replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
        return s.isEmpty() ? "unknown" : s;
    }

    /**
     * 파이썬의 str.title() — 낱말 첫 글자만 대문자. 'yori-kiri' → 'Yori-Kiri'
     * <br>Python の str.title() — 単語の先頭だけ大文字。
     */
    public static String title(String s) {
        StringBuilder b = new StringBuilder(s.length());
        boolean prevCased = false;
        for (char c : s.toCharArray()) {
            boolean cased = Character.isLetter(c);
            b.append(cased ? (prevCased ? Character.toLowerCase(c) : Character.toUpperCase(c)) : c);
            prevCased = cased;
        }
        return b.toString();
    }
}
