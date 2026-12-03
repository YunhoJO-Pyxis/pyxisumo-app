package com.pyxisumo.core.name;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 로마자(헵번식) → 한글 음역.  파이썬 원본: pyxisumo/romaji.py
 * <br>ローマ字 → ハングル表記、読み仮名の括弧を外す、「ん」の区切り。
 *
 * <p>읽기용 자바판이다. 사이트는 여전히 파이썬 코드로 돈다. 이 파일은 파이썬과
 * <b>같은 입력에 같은 결과</b>를 내도록 한 줄씩 옮겼고, {@code ParityWithPythonTest} 가
 * 파이썬이 만든 정답 파일(testdata/names.tsv)과 비교해 확인한다.
 *
 * <p>파이썬 → 자바 대응
 * <pre>
 *   def to_hangul(romaji, *, known=True, kana=None)  →  toHangul(romaji, known, kana)
 *   def split_reading(name) -> (base, kana)           →  splitReading(name) → String[2]
 *   def shikona_only(name)                            →  shikonaOnly(name)
 *   dict[str, str]                                    →  Map&lt;String, String&gt;
 *   None                                              →  null
 * </pre>
 *
 * <p>표기 방침: 스모 팬·매체에서 통용되는 대로 어두에서도 ㅋ·ㅌ 를 쓴다 (코토자쿠라, 타카야스).
 * 기계 음역이므로 완벽하지 않다 — 손으로 고친 이름이 항상 우선한다.
 */
public final class Romaji {

    private Romaji() {}

    // 종성 인덱스 (유니코드 한글 조합용)
    private static final int JONG_N = 4;    // ㄴ
    private static final int JONG_S = 19;   // ㅅ

    /** 로마자 음절 → 한글. 파이썬의 SYLLABLES. 긴 것부터 맞춰야 하므로 KEYS 를 길이순으로 정렬한다. */
    static final Map<String, String> SYLLABLES = new LinkedHashMap<>();
    static {
        String[][] t = {
            // 모음
            {"a", "아"}, {"i", "이"}, {"u", "우"}, {"e", "에"}, {"o", "오"},
            // か행
            {"ka", "카"}, {"ki", "키"}, {"ku", "쿠"}, {"ke", "케"}, {"ko", "코"},
            {"kya", "캬"}, {"kyu", "큐"}, {"kyo", "쿄"},
            // が행
            {"ga", "가"}, {"gi", "기"}, {"gu", "구"}, {"ge", "게"}, {"go", "고"},
            {"gya", "갸"}, {"gyu", "규"}, {"gyo", "교"},
            // さ행
            {"sa", "사"}, {"shi", "시"}, {"si", "시"}, {"su", "스"}, {"se", "세"}, {"so", "소"},
            {"sha", "샤"}, {"shu", "슈"}, {"sho", "쇼"}, {"she", "셰"},
            // ざ행
            {"za", "자"}, {"ji", "지"}, {"zi", "지"}, {"zu", "즈"}, {"ze", "제"}, {"zo", "조"},
            {"ja", "자"}, {"ju", "주"}, {"jo", "조"}, {"je", "제"},
            {"jya", "자"}, {"jyu", "주"}, {"jyo", "조"},
            // た행
            {"ta", "타"}, {"chi", "치"}, {"ti", "치"}, {"tsu", "츠"}, {"tu", "츠"},
            {"te", "테"}, {"to", "토"},
            {"cha", "차"}, {"chu", "추"}, {"cho", "초"}, {"che", "체"},
            // だ행
            {"da", "다"}, {"di", "지"}, {"du", "즈"}, {"de", "데"}, {"do", "도"},
            // な행
            {"na", "나"}, {"ni", "니"}, {"nu", "누"}, {"ne", "네"}, {"no", "노"},
            {"nya", "냐"}, {"nyu", "뉴"}, {"nyo", "뇨"},
            // は행
            {"ha", "하"}, {"hi", "히"}, {"fu", "후"}, {"hu", "후"}, {"he", "헤"}, {"ho", "호"},
            {"hya", "햐"}, {"hyu", "휴"}, {"hyo", "효"},
            {"fa", "화"}, {"fi", "휘"}, {"fe", "훼"}, {"fo", "훠"},
            // ば행
            {"ba", "바"}, {"bi", "비"}, {"bu", "부"}, {"be", "베"}, {"bo", "보"},
            {"bya", "뱌"}, {"byu", "뷰"}, {"byo", "뵤"},
            // ぱ행
            {"pa", "파"}, {"pi", "피"}, {"pu", "푸"}, {"pe", "페"}, {"po", "포"},
            {"pya", "퍄"}, {"pyu", "퓨"}, {"pyo", "표"},
            // ま행
            {"ma", "마"}, {"mi", "미"}, {"mu", "무"}, {"me", "메"}, {"mo", "모"},
            {"mya", "먀"}, {"myu", "뮤"}, {"myo", "묘"},
            // や행
            {"ya", "야"}, {"yu", "유"}, {"yo", "요"},
            // ら행
            {"ra", "라"}, {"ri", "리"}, {"ru", "루"}, {"re", "레"}, {"ro", "로"},
            {"rya", "랴"}, {"ryu", "류"}, {"ryo", "료"},
            // わ행
            {"wa", "와"}, {"wo", "오"}, {"we", "웨"}, {"wi", "위"},
            // 발음(撥音) — 아래에서 받침으로 처리
            {"n", ""},
        };
        for (String[] kv : t) SYLLABLES.put(kv[0], kv[1]);
    }

    /** 긴 키부터 (파이썬: sorted(SYLLABLES, key=len, reverse=True) — 길이가 같으면 원래 순서 유지). */
    private static final List<String> KEYS = new ArrayList<>(SYLLABLES.keySet());
    static {
        KEYS.sort(Comparator.comparingInt(String::length).reversed());   // List.sort 는 안정 정렬
    }

    private static final String VOWELS = "aiueo";
    /** 촉음(っ)으로 겹쳐 적는 자음 */
    private static final List<String> DOUBLE =
        Arrays.asList("kk", "tt", "pp", "ss", "gg", "dd", "bb", "zz", "cch", "tch");

    /** 로마자만으로는 읽기가 갈리는 이름. 키는 소문자 로마자. 사람이 알려 준 것을 적는다. */
    static final Map<String, String> KNOWN_READINGS = new HashMap<>();
    static {
        KNOWN_READINGS.put("kazekeno", "카제켄오");   // 風賢央 かぜけんおう — dc 제보 (2026-09)
    }

    /** 읽기표의 키 (소문자 로마자) — 이름 채우기가 '이미 넣은 값' 을 찾을 때 / 読み表のキー（名前補完が既存値を探すとき） */
    public static Set<String> knownReadingKeys() {
        return Collections.unmodifiableSet(KNOWN_READINGS.keySet());
    }

    // ------------------------------------------------------------------
    //  읽는 법 괄호 떼기 · 시코나만 남기기
    // ------------------------------------------------------------------

    /** 괄호 안이 가나(ぁ-ゖ, ァ-ヺ, ー, ・, 공백)일 때만. 파이썬: _READING_RE */
    private static final Pattern READING =
        Pattern.compile("^(?<base>.*?)\\s*[(（](?<kana>[ぁ-ゖァ-ヺー・ 　]+)[)）]\\s*$");

    /**
     * '旭富士(あさひふじ)' → {"旭富士", "あさひふじ"}.  괄호가 없거나 가나가 아니면 {원문, null}.
     *
     * <p>Sumo-API 는 마쿠시타 아래 선수의 한자 이름에 읽는 법을 괄호로 붙여 준다.
     * 반즈케에 적히는 것은 한자 시코나뿐이므로 읽는 법은 따로 떼어 둔다.
     */
    public static String[] splitReading(String name) {
        String t = name == null ? "" : name.strip();
        Matcher m = READING.matcher(t);
        if (!m.matches() || m.group("base").strip().isEmpty()) {
            return new String[] {t, null};
        }
        return new String[] {m.group("base").strip(), m.group("kana").strip()};
    }

    /**
     * 시코나만 남기고 본명을 뗀다. 'Terunofuji Haruo' → 'Terunofuji', '照ノ富士　春雄' → '照ノ富士'.
     * 반즈케에 적히는 것은 시코나뿐이므로 첫 낱말만 쓴다 (전각 공백도 본다).
     */
    public static String shikonaOnly(String name) {
        String t = splitReading(name)[0];
        if (t.isEmpty()) return "";
        for (String sep : new String[] {"　", " "}) {
            int k = t.indexOf(sep);
            if (k >= 0) return t.substring(0, k).strip();
        }
        return t;
    }

    // ------------------------------------------------------------------
    //  음역
    // ------------------------------------------------------------------

    /** 한글 음절에 받침을 붙인다. 이미 받침이 있으면 건드리지 않는다. */
    private static String addFinal(String syllable, int jong) {
        if (syllable == null || syllable.length() != 1) return syllable;
        char c = syllable.charAt(0);
        if (c < '가' || c > '힣') return syllable;
        int code = c - 0xAC00;
        if (code % 28 != 0) return syllable;
        return String.valueOf((char) (0xAC00 + (code / 28) * 28 + jong));
    }

    /** 파이썬: _normalize. 소문자로, 장음 기호를 떼고, 'oh' 장음을 줄인다. */
    static String normalize(String s) {
        String t = s.strip().toLowerCase(Locale.ROOT);
        t = t.replace("ō", "o").replace("ū", "u").replace("ā", "a");
        t = t.replace("ē", "e").replace("ī", "i");
        t = t.replace("ô", "o").replace("û", "u");
        t = t.replace("'", "").replace("-", "").replace("　", " ");
        // 장음 표기 'oh' (Ohho, Ohtani) → 'o'
        t = t.replaceAll("ohh", "oh");
        t = t.replaceAll("oh(?=[bcdfghjklmnpqrstvwxyz])", "o");
        // 'uu' 장음(ゅう)만 줄인다. 'ou'/'oo' 는 형태소 경계라 줄이지 않는다
        // (Sadanoumi = 사다노우미, Kotooshu = 코토오슈).
        t = t.replace("uu", "u");
        return t;
    }

    private static final String KANA_AFTER_N =
        "あいうえおぁぃぅぇぉやゆよゃゅょアイウエオァィゥェォヤユヨャュョ";
    private static final String KANA_NA = "なにぬねのナニヌネノ";

    /**
     * 로마자의 'n+모음/y' 자리 중 <b>ん 에서 끊어 읽어야 하는</b> 곳 (끊을 위치 목록).
     *
     * <p>'Gojinyu' 만 보면 고지뉴(じにゅ)인지 고진유(じんゆ)인지 알 수 없다. 읽는 법(ごうじんゆう)이
     * 있으면 순서대로 맞춰 본다: 로마자에서 n 뒤에 모음·y 가 오는 자리 = 가나에서 な행 이거나
     * 'ん+모음/や행'. 두 목록의 개수가 다르면 맞출 수 없으므로 null (예전처럼 읽는다).
     */
    static List<Integer> nSplits(String word, String kana) {
        List<Boolean> events = new ArrayList<>();          // true = ん 에서 끊는다
        for (int i = 0; i < kana.length(); i++) {
            char ch = kana.charAt(i);
            char nxt = i + 1 < kana.length() ? kana.charAt(i + 1) : '\0';
            if ((ch == 'ん' || ch == 'ン') && nxt != '\0' && KANA_AFTER_N.indexOf(nxt) >= 0) {
                events.add(true);
            } else if (KANA_NA.indexOf(ch) >= 0) {
                events.add(false);
            }
        }
        List<Integer> spots = new ArrayList<>();
        for (int j = 0; j < word.length() - 1; j++) {
            char nx = word.charAt(j + 1);
            if (word.charAt(j) == 'n' && (VOWELS.indexOf(nx) >= 0 || nx == 'y')) spots.add(j);
        }
        if (spots.size() != events.size()) return null;
        List<Integer> cuts = new ArrayList<>();
        for (int k = 0; k < spots.size(); k++) {
            if (events.get(k)) cuts.add(spots.get(k) + 1);
        }
        return cuts;
    }

    public static String toHangul(String romaji) {
        return toHangul(romaji, true, null);
    }

    /**
     * 'Hoshoryu' → '호쇼류'. 해석하지 못한 글자는 그대로 남긴다.
     *
     * @param known false 면 KNOWN_READINGS 를 보지 않는다 — 예전에 기계가 넣은 값을 되짚을 때.
     * @param kana  시코나의 읽는 법 (예: 'ごうじんゆう'). 주면 첫 낱말의 'n' 을 그에 맞춰 끊어 읽는다.
     */
    public static String toHangul(String romaji, boolean known, String kana) {
        if (romaji == null || romaji.isEmpty()) return "";
        List<String> out = new ArrayList<>();
        String[] words = romaji.strip().split("[\\s\u3000]+");
        for (int k = 0; k < words.length; k++) {
            String w = words[k];
            if (w.isEmpty()) continue;
            String key = normalize(w).replace(" ", "");
            if (known && KNOWN_READINGS.containsKey(key)) {
                out.add(KNOWN_READINGS.get(key));
                continue;
            }
            for (String x : normalize(w).split("[\\s\u3000]+")) {
                if (x.isEmpty()) continue;
                List<Integer> cuts = (kana != null && !kana.isEmpty() && k == 0) ? nSplits(x, kana) : null;
                if (cuts != null && !cuts.isEmpty()) {
                    StringBuilder sb = new StringBuilder();
                    int a = 0;
                    for (int b : cuts) { sb.append(word(x.substring(a, b))); a = b; }
                    sb.append(word(x.substring(a)));
                    out.add(sb.toString());
                } else {
                    out.add(word(x));
                }
            }
        }
        out.removeIf(String::isEmpty);
        return String.join(" ", out);
    }

    /** 한 낱말. 파이썬: _word */
    private static String word(String t) {
        List<String> out = new ArrayList<>();
        int i = 0;
        boolean pendingSokuon = false;

        while (i < t.length()) {
            // 촉음 — 앞 음절에 ㅅ받침
            boolean doubled = false;
            for (String d : DOUBLE) {
                if (t.startsWith(d, i)) { doubled = true; break; }
            }
            if (doubled) {
                pendingSokuon = true;
                i += 1;                        // 겹친 자음 하나만 소비
                continue;
            }

            // 발음 ん — 뒤에 모음이나 y 가 오면 な행이므로 받침이 아니다
            if (t.charAt(i) == 'n') {
                // (낱말 끝의 n 은 아래 음절표의 "n" 이 받침으로 처리한다 — 파이썬과 같게)
                char nxt = i + 1 < t.length() ? t.charAt(i + 1) : '\0';
                if (nxt != '\0' && VOWELS.indexOf(nxt) < 0 && nxt != 'y') {
                    if (!out.isEmpty()) {
                        out.set(out.size() - 1, addFinal(out.get(out.size() - 1), JONG_N));
                    } else {
                        out.add("응");
                    }
                    i += 1;
                    continue;
                }
            }

            boolean matched = false;
            for (String key : KEYS) {
                if (key.isEmpty() || !t.startsWith(key, i)) continue;
                String syl = SYLLABLES.get(key);
                // 빈 음절(발음 n)이라도 i 를 반드시 전진시킨다 (아니면 무한 루프)
                i += key.length();
                if (!syl.isEmpty()) {
                    if (pendingSokuon && !out.isEmpty()) {
                        out.set(out.size() - 1, addFinal(out.get(out.size() - 1), JONG_S));
                    }
                    pendingSokuon = false;
                    out.add(syl);
                } else if (!out.isEmpty()) {
                    out.set(out.size() - 1, addFinal(out.get(out.size() - 1), JONG_N));
                }
                matched = true;
                break;
            }
            if (!matched) {
                // 해석 못 한 글자는 버리지 않고 남겨 눈에 띄게 한다
                out.add(String.valueOf(t.charAt(i)));
                i += 1;
            }
        }
        return String.join("", out);
    }
}
