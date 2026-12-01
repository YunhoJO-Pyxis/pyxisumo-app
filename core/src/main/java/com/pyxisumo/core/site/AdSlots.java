package com.pyxisumo.core.site;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 광고 자리 — 지금은 <b>자리만</b> 잡아 둔다. 광고 코드는 아직 넣지 않는다.
 * <br>広告枠 — 今は<b>枠だけ</b>確保する。広告コードはまだ入れない。
 * 파이썬 원본: pyxisumo/site/build.py 의 ads_mode / ad_slot
 *
 * <p>설정 PYXISUMO_ADS (GitHub 저장소 변수 또는 .env):
 * <br>設定 PYXISUMO_ADS（GitHub リポジトリ変数 または .env）:
 * <ul>
 *   <li>비어 있음 / off — 아무것도 넣지 않는다 (지금 사이트와 바이트까지 같다)
 *       <br>空 / off — 何も入れない（今のサイトとバイト単位で同じ）</li>
 *   <li>placeholder — 점선 상자로 자리만 보여 준다 (시험용)
 *       <br>placeholder — 点線の箱で枠の位置だけ見せる（テスト用）</li>
 *   <li>모르는 값은 off — 오타 하나로 이상한 것이 공개되지 않게
 *       <br>知らない値は off — 打ち間違いで変なものが公開されないように</li>
 * </ul>
 *
 * <p>자리는 두 곳: top(머리 아래·본문 위), bottom(본문 끝·꼬리말 위).
 * 단추 바로 옆에 두면 잘못 누르게 되어 AdSense 정책 위반이므로 28px 이상 띄운다(CSS).
 * <br>枠は2か所: top（ヘッダーの下・本文の上）、bottom（本文の終わり・フッターの上）。
 * ボタンのすぐ隣は誤クリックを招き AdSense のポリシー違反になるので 28px 以上離す（CSS）。
 */
public final class AdSlots {

    /** 쓸 수 있는 방식 / 使えるモード */
    public static final List<String> MODES = List.of("off", "placeholder");
    /** 자리 이름 / 枠の名前 */
    public static final List<String> SLOTS = List.of("top", "bottom");

    /** 언어별 이름표 (i18n.py 의 add("광고 자리", ...) 와 같다) / 言語別ラベル */
    private static final Map<String, String> LABEL = Map.of(
            "ko", "광고 자리",
            "ja", "広告枠",
            "en", "Ad space");

    private AdSlots() {
    }

    /**
     * 설정값 → "off" 또는 "placeholder". 앞뒤 공백·대소문자는 무시한다.
     * <br>設定値 → "off" か "placeholder"。前後の空白・大文字小文字は無視する。
     */
    public static String mode(String value) {
        String v = value == null ? "" : value.strip().toLowerCase(Locale.ROOT);
        return MODES.contains(v) ? v : "off";
    }

    /**
     * 광고 자리 하나의 HTML. off 면 빈 글자.
     * <br>広告枠1つの HTML。off なら空文字。
     *
     * @param slot "top" 또는 "bottom" — 그 밖의 값은 예외 / それ以外は例外
     * @param mode 설정값 (mode() 로 정리한다) / 設定値（mode() で整える）
     * @param lang "ko" / "ja" / "en" — 모르면 한국어 / 不明なら韓国語
     */
    public static String html(String slot, String mode, String lang) {
        if (!SLOTS.contains(slot)) {
            throw new IllegalArgumentException("모르는 광고 자리: " + slot);
        }
        if (mode(mode).equals("off")) {
            return "";
        }
        String label = escape(LABEL.getOrDefault(lang, LABEL.get("ko")));
        return "<aside class=\"ad-slot ad-slot--" + slot + "\" data-ad-slot=\"" + slot + "\""
                + " aria-label=\"" + label + "\"><span>" + label + " · AD</span></aside>";
    }

    /** 파이썬 html.escape(quote=True) 와 같은 바꾸기 / Python の html.escape と同じ置換 */
    static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#x27;");
    }
}
