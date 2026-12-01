package com.pyxisumo.core.site;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 사이트 뿌리에 두는 파일 — 자기 도메인(CNAME) · ads.txt.
 * <br>サイトのルートに置くファイル — 独自ドメイン（CNAME）・ads.txt。
 * 파이썬 원본: pyxisumo/site/build.py 의 site_domain / adsense_pub / ads_txt / write_root_extras
 *
 * <p>PYXISUMO_DOMAIN 이 있으면 CNAME 을 쓴다. GitHub 화면에서만 도메인을 적으면 다음 올리기 때
 * 공개 저장소의 CNAME 이 지워져 도메인이 풀리므로, 만들 때마다 쓴다.
 * <br>PYXISUMO_DOMAIN があれば CNAME を書く。GitHub 画面だけで設定すると次のアップロードで
 * CNAME が消えてドメインが外れるので、毎回書く。
 * <p>PYXISUMO_ADSENSE_PUB 가 있으면 ads.txt 를 쓴다 (광고 신청 때).
 * <br>PYXISUMO_ADSENSE_PUB があれば ads.txt を書く（広告申請のとき）。
 */
public final class SiteRootFiles {

    private static final Pattern DOMAIN = Pattern.compile(
            "(?=.{4,253}$)([a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\\.)+[a-z]{2,63}");
    private static final Pattern PUB = Pattern.compile("pub-\\d{10,20}");

    private SiteRootFiles() {
    }

    /** "https://www.Example.com/" → "www.example.com". 이상하면 "" / おかしければ "" */
    public static String domain(String value) {
        String v = value == null ? "" : value.strip().toLowerCase(Locale.ROOT);
        for (String pre : new String[]{"https://", "http://"}) {
            if (v.startsWith(pre)) v = v.substring(pre.length());
        }
        v = stripSlashes(v);
        return DOMAIN.matcher(v).matches() ? v : "";
    }

    /** "ca-pub-123…" 또는 "pub-123…" → "pub-123…". 이상하면 "" / おかしければ "" */
    public static String adsensePub(String value) {
        String v = value == null ? "" : value.strip().toLowerCase(Locale.ROOT);
        if (v.startsWith("ca-")) v = v.substring(3);
        return PUB.matcher(v).matches() ? v : "";
    }

    /**
     * Google 이 정한 ads.txt 한 줄 (f08c47fec0942fa0 은 Google 고정 인증 ID).
     * <br>Google が定めた ads.txt の1行（f08c47fec0942fa0 は Google 固定の認証 ID）。
     */
    public static String adsTxt(String pub) {
        return "google.com, " + pub + ", DIRECT, f08c47fec0942fa0\n";
    }

    /** 파이썬 str.strip("/") 와 같다 / Python の str.strip("/") と同じ */
    private static String stripSlashes(String s) {
        int a = 0, b = s.length();
        while (a < b && s.charAt(a) == '/') a++;
        while (b > a && s.charAt(b - 1) == '/') b--;
        return s.substring(a, b);
    }
}
