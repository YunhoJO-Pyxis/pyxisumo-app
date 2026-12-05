package com.pyxisumo.app.service;

import com.pyxisumo.app.client.sheets.SheetCsv;
import com.pyxisumo.app.config.EnvFile;
import com.pyxisumo.app.repository.jdbc.NameRepository;
import com.pyxisumo.app.repository.jdbc.NameRepository.Row;
import com.pyxisumo.core.name.HeyaNames;
import com.pyxisumo.core.name.Romaji;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 한국어·일본어 표기 — ① 시트 동기화(사람이 고친 표기) ② 빈 칸 채우기(기계 음역).
 * <br>韓国語・日本語表記 — ① シート同期（人が直した表記）② 空欄の補完（機械の音訳）。
 *
 * <p>파이썬 원본: pyxisumo/sync_sheets.py, pyxisumo/fill_names.py. 규칙도 같다:
 * <b>사람이 넣은 값은 덮어쓰지 않는다</b> — 고쳐 쓰는 것은 '예전 기계 음역과 똑같은 값' 일 때뿐.
 * <br>Python 原本: sync_sheets.py, fill_names.py。規則も同じ: <b>人が入れた値は上書きしない</b>
 * — 書き直すのは「以前の機械音訳と同じ値」のときだけ。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NameService {

    private final NameRepository repo;
    private final SheetCsv sheets;

    /** 채운 수 / 埋めた数 */
    public record Stats(int shikonaKo, int shikonaFixed, int shikonaReading, int heyaKo, int heyaJa, List<String> heyaUnknown) {}

    // ------------------------------------------------------------------
    //  ① 시트 동기화 / シート同期
    // ------------------------------------------------------------------

    /**
     * .env 의 SHEET_ID 시트(shikona · heya · kimarite 탭)에서 한국어 표기를 가져온다. 없으면 건너뛴다.
     * <br>.env の SHEET_ID のシート（shikona・heya・kimarite タブ）から韓国語表記を取り込む。なければスキップ。
     *
     * @return 실행했으면 true / 実行したら true
     */
    @Transactional
    public boolean syncSheets() {
        String id = EnvFile.get("SHEET_ID");
        if (id == null) {
            log.info("SHEET_ID 가 없어 시트 동기화를 건너뜁니다 / SHEET_ID がないためシート同期をスキップ");
            return false;
        }
        List<Object[]> sh = new ArrayList<>();
        for (Map<String, String> r : sheets.fetchTab(id, "shikona")) {
            if (truthy(r.get("name_ja")) && truthy(r.get("name_ko"))) {
                sh.add(new Object[] {r.get("name_ko").strip(), r.get("name_ja").strip()});
            }
        }
        log.info("shikona 한국어 표기 / 韓国語表記 {}행 반영 / 行反映", repo.sheetShikona(sh));

        List<Object[]> hy = new ArrayList<>();
        for (Map<String, String> r : sheets.fetchTab(id, "heya")) {
            if (truthy(r.get("slug")) && truthy(r.get("name_ko"))) {
                hy.add(new Object[] {r.get("name_ko").strip(), r.get("slug").strip()});
            }
        }
        repo.sheetHeya(hy);

        List<Object[]> km = new ArrayList<>();
        for (Map<String, String> r : sheets.fetchTab(id, "kimarite")) {
            if (!(truthy(r.get("code")) && truthy(r.get("name_ko")))) continue;
            String desc = r.get("desc_ko") == null ? "" : r.get("desc_ko").strip();
            km.add(new Object[] {r.get("name_ko").strip(), desc.isEmpty() ? null : desc,
                r.get("code").strip().toLowerCase(Locale.ROOT)});
        }
        repo.sheetKimarite(km);
        return true;
    }

    // ------------------------------------------------------------------
    //  ② 빈 칸 채우기 / 空欄の補完
    // ------------------------------------------------------------------

    @Transactional
    public Stats fill() {
        // Sumo-API 에 한자가 없는 선수(주로 은퇴)의 시코나 한자 — 빈 칸에만 / 漢字がない力士の四股名 — 空欄だけ
        int kanji = repo.fillLatestJa(loadKanji());
        if (kanji > 0) log.info("시코나 한자 채우기 / 四股名の漢字補完 {}건 (names/shikona-ja.tsv)", kanji);

        // 한자 이름 뒤 읽는 법 괄호 떼기 — '旭富士(あさひふじ)' → 旭富士 + あさひふじ
        // 漢字名の後ろの読みの括弧を外す
        int reading = repo.countReading();
        if (reading > 0) repo.stripReading();

        // 시코나 — 읽는 법이 있으면 그것으로 'n' 을 끊어 읽는다 (Gojinyu → 고진유)
        // 四股名 — 読みがあればそれで「n」を区切る
        List<Object[]> ko = new ArrayList<>();
        for (Row r : repo.shikonaWithoutKo()) {
            String v = Romaji.toHangul(Romaji.shikonaOnly(r.a()), true, r.b());
            if (!v.isEmpty()) ko.add(new Object[] {r.id(), v});
        }
        int shikonaKo = ko.isEmpty() ? 0 : repo.fillIfNull("shikona", "name_ko", ko);

        // 이미 넣어 둔 값 중 본명이 붙은 것 — 기계가 넣은 값일 때만 / 本名付きの既存値 — 機械が入れた値のときだけ
        List<Object[]> fix = new ArrayList<>();
        for (Row r : repo.shikonaSpaced()) {
            if (!Objects.equals(r.b(), Romaji.toHangul(r.a()))) continue;          // 사람이 고친 값 / 人が直した値
            String v = Romaji.toHangul(Romaji.shikonaOnly(r.a()));
            if (!v.isEmpty() && !v.equals(r.b())) fix.add(new Object[] {r.id(), v});
        }
        int fixed = fix.isEmpty() ? 0 : repo.repairShikonaKo(fix);

        // 읽는 법으로 'ん' 끊어 읽기 바로잡기 (豪刃雄 고지뉴 → 고진유) / 読みで「ん」の区切りを直す
        List<Object[]> kanaFix = new ArrayList<>();
        for (Row r : repo.shikonaWithKanaN()) {
            String base = Romaji.shikonaOnly(r.a());
            if (!r.b().equals(Romaji.toHangul(base)) && !r.b().equals(Romaji.toHangul(r.a()))) continue;
            String v = Romaji.toHangul(base, true, r.c());
            if (!v.isEmpty() && !v.equals(r.b())) kanaFix.add(new Object[] {r.id(), v});
        }
        if (!kanaFix.isEmpty()) fixed += repo.repairShikonaKo(kanaFix);

        // 읽기가 갈리는 이름 (Romaji 의 읽기표) / 読みが分かれる名前（読み表）
        List<Object[]> knownFix = new ArrayList<>();
        for (Row r : repo.shikonaKnown(Romaji.knownReadingKeys())) {
            String base = Romaji.shikonaOnly(r.a());
            String want = Romaji.toHangul(base);
            String old = r.b();
            if (old != null && !old.isEmpty() && !want.isEmpty() && !old.equals(want)
                && old.equals(Romaji.toHangul(base, false, null))) {
                knownFix.add(new Object[] {r.id(), want});
            }
        }
        if (!knownFix.isEmpty()) fixed += repo.repairShikonaKo(knownFix);

        // 헤야 — 영문이 없으면 한자에서 로마자를 되찾아 음역 / 部屋 — 英字がなければ漢字からローマ字を戻して音訳
        List<Object[]> hKo = new ArrayList<>();
        List<Object[]> hJa = new ArrayList<>();
        List<String> unknown = new ArrayList<>();
        for (Row r : repo.heyaMissing()) {
            String en = r.a(), ja = r.b(), cur = r.c();
            if (cur == null || cur.isEmpty()) {
                String src = en != null && !en.isEmpty() ? en : HeyaNames.romajiForJa(ja);
                String v = Romaji.toHangul(src == null ? "" : src);
                if (!v.isEmpty()) hKo.add(new Object[] {r.id(), v});
            }
            if ((ja == null || ja.isEmpty()) && en != null && !en.isEmpty()) {
                String j = HeyaNames.japaneseFor(en);
                if (j != null) hJa.add(new Object[] {r.id(), j});
                else unknown.add(en);
            }
        }
        int heyaKo = hKo.isEmpty() ? 0 : repo.fillIfNull("heya", "name_ko", hKo);
        int heyaJa = hJa.isEmpty() ? 0 : repo.fillIfNull("heya", "name_ja", hJa);

        log.info("표기 채우기 / 表記の補完 — 시코나 한국어 {}건 (본명·읽기 정리 {}건 · 읽는 법 괄호 {}건) · 헤야 한국어 {}건 · 헤야 한자 {}건",
            shikonaKo, fixed, reading, heyaKo, heyaJa);
        if (!unknown.isEmpty()) {
            List<String> u = new ArrayList<>(new TreeSet<>(unknown));
            log.info("한자를 모르는 헤야 / 漢字が分からない部屋 {}곳: {} → core/name/HeyaNames.java 의 표에 추가 / 表に追加",
                unknown.size(), String.join(", ", u.subList(0, Math.min(12, u.size()))));
        }
        return new Stats(shikonaKo, fixed, reading, heyaKo, heyaJa, unknown);
    }

    private static boolean truthy(String s) {
        return s != null && !s.isEmpty();
    }

    /** names/shikona-ja.tsv → (name_ja, sumo_api_id) / 読み込み */
    static List<Object[]> loadKanji() {
        List<Object[]> out = new ArrayList<>();
        try (var in = NameService.class.getResourceAsStream("/names/shikona-ja.tsv")) {
            if (in == null) return out;
            for (String line : new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).split("\\R")) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] f = line.split("\t", 2);
                if (f.length < 2 || f[1].isBlank()) continue;
                out.add(new Object[] {f[1].strip(), Integer.parseInt(f[0].strip())});
            }
        } catch (java.io.IOException | NumberFormatException e) {
            log.warn("names/shikona-ja.tsv 를 읽지 못했습니다 / 読めません: {}", e.toString());
        }
        return out;
    }
}
