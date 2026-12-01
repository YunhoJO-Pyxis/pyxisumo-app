package com.pyxisumo.app.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pyxisumo.app.dto.BashoRangeDto;
import com.pyxisumo.app.dto.BashoSummaryDto;
import com.pyxisumo.app.dto.DayNumberDto;
import com.pyxisumo.app.dto.PredictionRunDto;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 사이트 화면에 필요한 자료를 JSON 파일로 내보낸다 (batch 명령 {@code export-site}).
 * <br>サイト画面に必要なデータを JSON ファイルに書き出す（batch コマンド {@code export-site}）。
 *
 * <pre>
 *   web/data/manifest.json                        언제 만들었나 · 무엇이 들어 있나 / いつ作ったか・何が入っているか
 *   web/data/api/basho.json                       = GET /api/basho
 *   web/data/api/basho/202611/banzuke.json        = GET /api/basho/202611/banzuke
 *   web/data/api/basho/202611/torikumi/days/8.json = GET /api/basho/202611/torikumi/days/8
 *   …
 * </pre>
 *
 * <p>파일 위치가 서버 모드의 REST API 주소({@code controller.SiteApiController})와 같다.
 * 화면(web/ — Next.js)은 이 파일만 읽어 페이지를 만든다. DB 에 직접 닿지 않는다.
 * <br>ファイルの位置がサーバーモードの REST API のアドレスと同じ。画面はこのファイルだけを読んでページを作る。
 *
 * <p><b>무엇을 어떤 값으로 내보내나</b>는 파이썬판 site/build.py 가 실제로 읽는 것과 같다.
 * <br><b>何をどの値で書き出すか</b>は Python 版 build.py が実際に読むものと同じ。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SiteExportService {

    private static final ZoneId JST = ZoneId.of("Asia/Tokyo");

    /** 화면용 자료를 읽는 서비스 / 画面用データを読むサービス */
    private final SiteDataService site;

    /** JSON 쓰기 (한 줄로, 들여쓰기 없이) / JSON の書き込み（一行、インデントなし） */
    private final ObjectMapper json = new ObjectMapper();

    /** 결과 요약 / 結果の要約 */
    public record Summary(int files, int basho, String current, ZonedDateTime generated) {}

    /**
     * 전부 내보낸다. 예전 파일은 먼저 지운다 (없어진 대회·선수의 파일이 남지 않게).
     * <br>すべて書き出す。古いファイルは先に消す（なくなった場所・力士のファイルが残らないように）。
     *
     * @param out 쓸 폴더 (보통 web/data) / 書き込むフォルダ（通常 web/data）
     */
    public Summary export(Path out) {
        long t0 = System.currentTimeMillis();
        ZonedDateTime now = ZonedDateTime.now(JST);
        Writer w = new Writer(out.resolve("api"));
        w.clean();
        // 예전 형식(q/조회이름/…)이 남아 있으면 지운다 / 旧形式（q/クエリ名/…）が残っていれば消す
        deleteTree(out.resolve("q"));

        // ── 대회 목록과 지금 대회 / 場所一覧と現在の場所 ─────────────────────
        List<BashoSummaryDto> bashoList = w.put("basho", site.findBashoList());
        if (bashoList.isEmpty()) {
            throw new IllegalStateException(
                "반즈케가 들어 있는 대회가 없습니다. 먼저 데이터를 넣어 주세요.\n"
                    + "番付が入っている場所がありません。先にデータを入れてください。");
        }
        for (BashoSummaryDto b : bashoList) {
            // 개최 중이면 '센슈라쿠가 다 끝났나' 를 본다 (화면이 '종료' 로 바꾼다)
            // 開催中なら「千秋楽が全部終わったか」を見る（画面が「終了」に変える）
            if ("ongoing".equals(b.status())) {
                w.put("basho/" + b.id() + "/last-day", site.findLastDayDone(b.id()));
            }
            w.put("basho/" + b.id() + "/banzuke", site.findBanzuke(b.id()));
        }
        String cur = bashoList.get(0).id();

        // ── 지금 대회 — 진행 중 바쇼 · 오늘의 대전 · 맞대결 / 現在の場所 ─────────
        w.put("basho/" + cur + "/fingerprint", site.findFingerprint(cur));
        w.put("basho/" + cur + "/banzuke/sekitori", site.findBanzukeSekitori(cur));
        w.put("basho/" + cur + "/torikumi/recent-days", site.findRecentDays(cur));
        w.put("basho/" + cur + "/awards", site.findForBasho(cur));
        w.put("basho/" + cur + "/h2h", site.findH2hAmongCurrent(cur));
        for (DayNumberDto d : w.put("basho/" + cur + "/torikumi/days", site.findDays(cur))) {
            if (d.day() != null) {
                w.put("basho/" + cur + "/torikumi/days/" + d.day(), site.findDay(cur, d.day()));
            }
        }

        // ── 선수 · 헤야 · 사이트 전체 / 力士・部屋・サイト全体 ─────────────────
        w.put("site/stats", site.findSiteStats());
        w.put("rikishi/with-page", site.findIdsWithPage());
        w.put("rikishi/shikona", site.findLatestAll());
        w.put("rikishi/profiles", site.findProfiles());
        w.put("rikishi/history", site.findAllHistory());
        w.put("rikishi/opponents", site.findTopOpponentsAll());
        w.put("rikishi/awards", site.findAllAwards());
        w.put("rikishi/kinboshi", site.findKinboshiAll());
        w.put("heya", site.findDirectory());
        w.put("heya/members", site.findSekitoriMembersAll());
        w.put("kimarite", site.findNames());
        w.put("prediction/accuracy", site.findAccuracyHistory());
        w.put("prediction/heya", site.findPredictedHeyaSlugs());

        // ── 대전 기록 — 한 해씩 (한 번에 받으면 원격 DB 가 끊는다)
        //    取組記録 — 一年ずつ（一度に取ると遠隔 DB が切断する）
        BashoRangeDto range = w.put("torikumi/range", site.findRange());
        if (range != null && range.firstBasho() != null) {
            int lo = Integer.parseInt(range.firstBasho().substring(0, 4));
            int hi = Integer.parseInt(range.lastBasho().substring(0, 4));
            for (int y = lo; y <= hi; y++) {
                w.put("torikumi/year/" + y, site.findBoutsOfYear(y));
            }
        }

        // ── 예측 / 予想 ───────────────────────────────────────────────
        PredictionRunDto run = w.put("prediction/latest", site.findLatest());
        if (run != null) {
            w.put("prediction/" + run.id() + "/entries", site.findEntries(run.id()));
            String source = run.sourceBashoId();
            if (source != null && source.length() == 6) {
                // 지난 10년 (파이썬판 build_yosou 와 같은 계산) / 過去10年（Python 版と同じ計算）
                String lo = (Integer.parseInt(source.substring(0, 4)) - 10) + source.substring(4);
                w.put("prediction/promo-rates/" + lo + "-" + source, site.findPromoRates(lo, source));
            }
        }

        // ── 목록표 / マニフェスト ─────────────────────────────────────────
        Map<String, Object> manifest = new LinkedHashMap<>();
        manifest.put("generated", now.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
        manifest.put("gen_time", now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + " JST");
        manifest.put("current", cur);
        manifest.put("files", new TreeSet<>(w.written));
        write(out.resolve("manifest.json"), manifest);

        Summary s = new Summary(w.written.size(), bashoList.size(), cur, now);
        log.info("사이트 자료 {}개 파일 · 대회 {}개 · 지금 대회 {} · {}초 → {}",
            s.files(), s.basho(), s.current(), (System.currentTimeMillis() - t0) / 1000, out.toAbsolutePath());
        log.info("サイトデータ {} ファイル · 場所 {} · 現在の場所 {}", s.files(), s.basho(), s.current());
        return s;
    }

    /**
     * api 폴더에 파일을 쓰고, 쓴 목록을 기억한다.
     * <br>api フォルダにファイルを書き、書いた一覧を覚える。
     */
    private final class Writer {

        private final Path root;
        private final List<String> written = new ArrayList<>();

        private Writer(Path root) {
            this.root = root;
        }

        /**
         * {@code path}(REST 주소에서 /api/ 뒤) 에 자료를 쓰고, 그 자료를 그대로 돌려준다.
         * <br>{@code path}（REST アドレスの /api/ の後）にデータを書き、そのデータをそのまま返す。
         */
        <T> T put(String path, T data) {
            write(root.resolve(path + ".json"), data);
            written.add("api/" + path + ".json");
            return data;
        }

        void clean() {
            deleteTree(root);
        }
    }

    private void write(Path file, Object doc) {
        try {
            Files.createDirectories(file.getParent());
            json.writeValue(file.toFile(), doc);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void deleteTree(Path dir) {
        if (!Files.exists(dir)) return;
        try (Stream<Path> s = Files.walk(dir)) {
            for (Path p : s.sorted(Comparator.reverseOrder()).toList()) Files.delete(p);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
