package com.pyxisumo.app.batch;

import com.pyxisumo.app.dto.ActiveBashoDto;
import com.pyxisumo.app.service.AutoCycleService;
import com.pyxisumo.app.service.PredictService;
import com.pyxisumo.app.service.BashoService;
import com.pyxisumo.app.service.NameService;
import com.pyxisumo.app.service.SiteExportService;
import com.pyxisumo.app.service.ingest.IngestService;
import com.pyxisumo.app.service.ingest.LiveCheck;
import com.pyxisumo.app.service.ingest.Values;
import com.pyxisumo.core.predict.BashoIds;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * batch 모드의 명령들 — 명령 하나를 실행하고 끝난다 (.bat 파일과 GitHub Actions 가 부른다).
 * <br>batch モードのコマンド — コマンドを一つ実行して終わる（.bat ファイルと GitHub Actions が呼ぶ）。
 *
 * <pre>
 *   check-live  [--basho 202611] [--days 13-14]   읽기 전용 비교 (DB 에 안 씀)  / 読み取り専用の比較（DB に書かない）
 *   ingest-live [--basho 202611] [--days 13-14]   장중 갱신 (DB 에 씀)        / 場所中の更新（DB に書く）
 *   ingest-basho --basho 202611                   대회 반즈케 전 단           / 場所の番付（全段）
 *   ingest-daily                                  결정수·선수 목록 + 표기(시트·채우기) + 최신 반즈케 재확인 / 決まり手・力士一覧＋表記＋最新番付の再確認
 *   names                                         한국어·일본어 표기만 (시트 동기화 + 빈 칸 채우기) / 表記だけ（シート同期＋空欄の補完）
 *   export-site [--out web/data]                  화면용 자료(JSON) 내보내기 — DB 에 안 씀 / 画面用データ（JSON）の書き出し — DB に書かない
 *   ingest-auto                                   자동 갱신 한 바퀴 (10분마다) — 반즈케 발표·대회 중·대회 뒤 3일 / 自動更新の一巡（10分ごと）
 *   predict --source 202611 [--target 202701]     예상 반즈케 만들기 / 予想番付を作る
 *   evaluate --target 202701                      예상 반즈케 채점 (실제 반즈케가 나온 뒤) / 予想番付の採点（実際の番付が出た後）
 * </pre>
 * --basho 를 빼면 '지금 열리는 대회와 오늘·내일' 을 DB 에서 찾는다 (파이썬판의 장중 갱신과 같다).
 * <br>--basho を省くと「開催中の場所と今日・明日」を DB から探す（Python 版の場所中更新と同じ）。
 */
@Slf4j
@Component
@Profile("!server")
@RequiredArgsConstructor
public class BatchCommands implements CommandLineRunner {

    /** Sumo-API → DB 자료 받기 / Sumo-API → DB のデータ取得 */
    private final IngestService ingest;
    /** 읽기 전용 비교 / 読み取り専用の比較 */
    private final LiveCheck check;
    /** 지금 열리는 대회 찾기 / 開催中の場所を探す */
    private final BashoService bashoService;
    /** 화면용 JSON 내보내기 / 画面用 JSON の書き出し */
    private final SiteExportService export;
    /** 예상 반즈케 / 予想番付 */
    private final PredictService predict;
    /** 자동 갱신 한 바퀴 / 自動更新の一巡 */
    private final AutoCycleService auto;
    /** 한국어·일본어 표기 / 韓国語・日本語表記 */
    private final NameService names;

    /**
     * 자동 갱신의 결과 표시 — server/cycle.sh 가 이 줄을 보고 공개할지 정한다 (로그 글자에 기대지 않는다).
     * <br>自動更新の結果表示 — server/cycle.sh がこの行を見て公開するか決める（ログの文字に頼らない）。
     */
    public static final String RESULT_CHANGED = "PYXISUMO_RESULT=changed";
    public static final String RESULT_SKIP = "PYXISUMO_RESULT=skip";

    @Override
    public void run(String... args) {
        List<String> a = new ArrayList<>();
        for (String s : args) if (!s.startsWith("--spring.")) a.add(s);   // 스프링 설정은 빼고 / Spring の設定は除く
        String cmd = a.isEmpty() ? "help" : a.get(0);
        String basho = option(a, "--basho");
        String days = option(a, "--days");

        switch (cmd) {
            case "check-live" -> {
                Target t = target(basho, days);
                if (t == null) return;
                log.info("읽기 전용 비교 / 読み取り専用の比較: {} {}일째 / 日目", t.basho, t.days);
                boolean ok = true;
                for (LiveCheck.Report r : check.run(t.basho, t.days)) {
                    System.out.print(r);
                    ok &= r.ok();
                }
                System.out.println(ok
                    ? "결과: 같음 — Java 수집이 파이썬판과 같은 내용을 씁니다 / 結果: 同じ — Java の収集は Python 版と同じ内容を書きます"
                    : "결과: 다른 곳이 있습니다 (위 목록) — 경기 진행 중이면 10분 사이에 결과가 바뀐 것일 수 있습니다\n"
                        + "結果: 違いがあります（上の一覧）— 取組中なら10分の間に結果が変わった可能性があります");
            }
            case "ingest-live" -> {
                Target t = target(basho, days);
                if (t == null) return;
                ingest.live(t.basho, t.days);
            }
            case "ingest-basho" -> {
                if (basho == null) throw new IllegalArgumentException("--basho 가 필요합니다 / --basho が必要です");
                ingest.basho(basho);
            }
            case "ingest-daily" -> daily();
            case "names" -> {
                names.syncSheets();
                names.fill();
            }
            case "ingest-auto" -> {
                AutoCycleService.Result r = auto.run(LocalDateTime.now(Values.JST));
                System.out.println(r.what());
                System.out.println(r.changed() ? RESULT_CHANGED : RESULT_SKIP + "  (건너뜁니다 / スキップ)");
            }
            case "predict" -> {
                if (basho == null) basho = option(a, "--source");
                if (basho == null) throw new IllegalArgumentException("--source 가 필요합니다 / --source が必要です");
                String targetId = option(a, "--target");
                predict.predict(basho, targetId != null ? targetId : BashoIds.next(basho))
                    .orElseThrow(() -> new IllegalStateException("예측하지 못했습니다 / 予想できませんでした"));
            }
            case "evaluate" -> {
                String targetId = option(a, "--target");
                if (targetId == null) throw new IllegalArgumentException("--target 이 필요합니다 / --target が必要です");
                if (!predict.evaluate(targetId)) throw new IllegalStateException("채점하지 못했습니다 / 採点できませんでした");
            }
            case "export-site" -> {
                String outDir = option(a, "--out");
                export.export(Path.of(outDir != null ? outDir : "web/data"));
            }
            default -> System.out.println("""
                사용법 / 使い方:
                  check-live   [--basho 202611] [--days 13-14]   읽기 전용 비교 / 読み取り専用の比較
                  ingest-live  [--basho 202611] [--days 13-14]   장중 갱신 / 場所中の更新
                  ingest-basho  --basho 202611                   대회 반즈케 / 場所の番付
                  ingest-daily                                   매일 갱신 / 毎日の更新
                  names                                          표기만 (시트 + 채우기) / 表記だけ（シート＋補完）
                  export-site  [--out web/data]                  화면용 자료 내보내기 / 画面用データの書き出し
                  ingest-auto                                    자동 갱신 한 바퀴 / 自動更新の一巡
                  predict      --source 202611 [--target 202701] 예상 반즈케 만들기 / 予想番付を作る
                  evaluate     --target 202701                   예상 반즈케 채점 / 予想番付の採点
                """);
        }
    }

    /**
     * 매일 갱신 — 결정수·선수 목록 → 한국어 표기 시트 동기화 → 발표된 최신 반즈케 재확인 → 빈 표기 채우기.
     * (파이썬판 ingest-daily 와 같은 일. 표기 채우기를 맨 뒤에 두어 반즈케에서 새로 들어온 이름도 채운다)
     * <br>毎日の更新 — 決まり手・力士一覧 → 韓国語表記のシート同期 → 発表済みの最新番付の再確認 → 空の表記の補完。
     * （Python 版 ingest-daily と同じ。補完を最後に置き、番付から新しく入った名前も埋める）
     */
    public void daily() {
        try {
            ingest.kimarite();
        } catch (RuntimeException e) {
            // 용어집은 없어도 반즈케·예측은 돈다 / 用語集がなくても番付・予想は動く
            log.warn("결정수 목록을 받지 못했습니다 / 決まり手一覧を取得できませんでした: {}", e.toString());
        }
        ingest.rikishis();
        try {
            names.syncSheets();
        } catch (RuntimeException e) {
            // 시트가 잠깐 안 열려도 나머지는 돈다 / シートが一時的に開けなくても残りは動く
            log.warn("시트 동기화를 건너뜁니다 / シート同期をスキップ: {}", e.toString());
        }
        bashoService.findLatestReleased(Values.todayJst()).ifPresent(ingest::basho);
        names.fill();
    }

    private record Target(String basho, List<Integer> days) {}

    private Target target(String basho, String days) {
        if (basho != null) {
            return new Target(basho, days != null ? DayRange.parse(days) : DayRange.parse("1-15"));
        }
        Optional<ActiveBashoDto> act = bashoService.findActive(Values.todayJst());
        if (act.isEmpty()) {
            System.out.println("본바쇼 기간이 아니므로 건너뜁니다 / 本場所期間ではないためスキップします (--basho 로 직접 지정 가능)");
            return null;
        }
        return new Target(act.get().id(), days != null ? DayRange.parse(days) : DayRange.todayAndTomorrow(act.get().day()));
    }

    private static String option(List<String> a, String name) {
        int i = a.indexOf(name);
        if (i >= 0 && i + 1 < a.size()) return a.get(i + 1);
        for (String s : a) if (s.startsWith(name + "=")) return s.substring(name.length() + 1);
        return null;
    }
}
