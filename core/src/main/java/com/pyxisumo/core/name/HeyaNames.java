package com.pyxisumo.core.name;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 헤야(部屋) 일본어 표기 표 — 파이썬 원본: pyxisumo/heya_names.py
 * <br>部屋の日本語表記の表 — Python 原本: pyxisumo/heya_names.py
 *
 * <p>Sumo-API 는 헤야를 <b>영문으로만</b> 준다. 한자는 기계로 만들 수 없으므로 표로 둔다.
 * 여기 없는 헤야는 로마자를 음역한 한국어만 나오고 한자는 비워 둔다 — <b>추측해서 넣지 않는다</b>.
 * 빠진 곳이 보이면 이 표에 한 줄 추가하면 된다.
 * <br>Sumo-API は部屋を<b>英字のみ</b>で返す。漢字は機械では作れないので表にしておく。
 * ここにない部屋はローマ字を音訳した韓国語だけが出て、漢字は空のまま — <b>推測では入れない</b>。
 * 抜けが見つかったらこの表に一行追加すればよい。
 *
 * <p>키는 영문 표기를 소문자로 눌러 쓴 것 (영문·숫자 말고는 뺀다).
 * <br>キーは英字表記を小文字に詰めたもの（英数字以外は除く）。
 */
public final class HeyaNames {

    private HeyaNames() {}

    /** 영문(정규화) → 한자 / 英字（正規化）→ 漢字 */
    public static final Map<String, String> HEYA_JA;

    /** 한자 → 영문. 같은 한자에 키가 여럿이면 짧은 쪽 / 漢字 → 英字。同じ漢字に複数あれば短い方 */
    private static final Map<String, String> BY_JA = new HashMap<>();

    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("arashio", "荒汐");
        m.put("asakayama", "浅香山");
        m.put("azumazeki", "東関");
        m.put("chiganoura", "千賀ノ浦");
        m.put("dewanoumi", "出羽海");
        m.put("fujishima", "藤島");
        m.put("futagoyama", "二子山");
        m.put("hakkaku", "八角");
        m.put("hanaregoma", "放駒");
        m.put("isegahama", "伊勢ヶ濱");
        m.put("isenoumi", "伊勢ノ海");
        m.put("ikazuchi", "雷");
        m.put("irumagawa", "入間川");
        m.put("kagamiyama", "鏡山");
        m.put("kasugano", "春日野");
        m.put("kataonami", "片男波");
        m.put("kise", "木瀬");
        m.put("kokonoe", "九重");
        m.put("michinoku", "陸奧");
        m.put("minato", "湊");
        m.put("minezaki", "峰崎");
        m.put("musashigawa", "武蔵川");
        m.put("nakamura", "中村");
        m.put("naruto", "鳴戸");
        m.put("nishikido", "錦戸");
        m.put("nishonoseki", "二所ノ関");
        m.put("oguruma", "尾車");
        m.put("oitekaze", "追手風");
        m.put("onomatsu", "阿武松");
        m.put("onoe", "尾上");
        m.put("otowayama", "音羽山");
        m.put("oshiogawa", "押尾川");
        m.put("otake", "大嶽");
        m.put("sadogatake", "佐渡ヶ嶽");
        m.put("sakaigawa", "境川");
        m.put("shikihide", "式秀");
        m.put("shikoroyama", "錣山");
        m.put("takadagawa", "高田川");
        m.put("takasago", "高砂");
        m.put("takekuma", "武隈");
        m.put("tamanoi", "玉ノ井");
        m.put("tagonoura", "田子ノ浦");
        m.put("tatsunami", "立浪");
        m.put("tokitsukaze", "時津風");
        m.put("tokiwayama", "常盤山");
        m.put("nishikiyama", "錦山");
        m.put("yamahibiki", "山響");
        m.put("hidenoyama", "秀ノ山");
        m.put("ajigawa", "安治川");
        m.put("oshima", "大島");
        m.put("miyagino", "宮城野");
        m.put("nishiiwa", "西岩");
        m.put("shibatayama", "芝田山");
        m.put("minatogawa", "湊川");
        m.put("asahiyama", "朝日山");
        HEYA_JA = Collections.unmodifiableMap(m);
        // 파이썬: sorted(key=(len, key)) + setdefault — 'otakebeya' 를 되돌리면 '오타케베야' 가 되어 버린다
        // Python と同じく短いキーを優先する
        List<String> keys = new ArrayList<>(m.keySet());
        keys.sort((a, b) -> a.length() != b.length() ? Integer.compare(a.length(), b.length()) : a.compareTo(b));
        for (String k : keys) BY_JA.putIfAbsent(m.get(k), k);
    }

    /** 소문자로, 영문·숫자만 남긴다 / 小文字にして英数字だけ残す */
    public static String normalize(String name) {
        return (name == null ? "" : name).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    /**
     * 한자 헤야명 → 로마자. 표에 없으면 null — 영문 없이 한자만 들어온 헤야에도 한국어 표기를 만들기 위한 것.
     * <br>漢字の部屋名 → ローマ字。表になければ null。
     */
    public static String romajiForJa(String nameJa) {
        if (nameJa == null || nameJa.isEmpty()) return null;
        return BY_JA.get(nameJa.strip());
    }

    /** 영문 헤야명 → 한자. 모르면 null (추측하지 않는다) / 英字の部屋名 → 漢字。知らなければ null */
    public static String japaneseFor(String nameEn) {
        if (nameEn == null || nameEn.isEmpty()) return null;
        String key = normalize(nameEn);
        if (HEYA_JA.containsKey(key)) return HEYA_JA.get(key);
        // 'beya'(部屋) 접미사가 붙어 오는 경우 / 「beya」接尾辞付きの場合
        if (key.endsWith("beya") && HEYA_JA.containsKey(key.substring(0, key.length() - 4))) {
            return HEYA_JA.get(key.substring(0, key.length() - 4));
        }
        return null;
    }
}
