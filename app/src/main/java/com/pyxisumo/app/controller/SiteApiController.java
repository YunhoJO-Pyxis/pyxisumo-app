package com.pyxisumo.app.controller;

import com.pyxisumo.app.dto.AccuracyDto;
import com.pyxisumo.app.dto.AwardDto;
import com.pyxisumo.app.dto.BanzukeLineDto;
import com.pyxisumo.app.dto.BashoAwardLineDto;
import com.pyxisumo.app.dto.BashoRangeDto;
import com.pyxisumo.app.dto.BashoSummaryDto;
import com.pyxisumo.app.dto.BoutDto;
import com.pyxisumo.app.dto.DayBoutDto;
import com.pyxisumo.app.dto.DayNumberDto;
import com.pyxisumo.app.dto.FingerprintDto;
import com.pyxisumo.app.dto.H2hBoutDto;
import com.pyxisumo.app.dto.HeyaCardDto;
import com.pyxisumo.app.dto.HeyaMemberDto;
import com.pyxisumo.app.dto.HeyaSlugDto;
import com.pyxisumo.app.dto.KimariteNameDto;
import com.pyxisumo.app.dto.KinboshiDto;
import com.pyxisumo.app.dto.LastDayDoneDto;
import com.pyxisumo.app.dto.LatestShikonaDto;
import com.pyxisumo.app.dto.OpponentDto;
import com.pyxisumo.app.dto.PredictionLineDto;
import com.pyxisumo.app.dto.PredictionRunDto;
import com.pyxisumo.app.dto.PromoRateDto;
import com.pyxisumo.app.dto.RikishiHistoryDto;
import com.pyxisumo.app.dto.RikishiIdDto;
import com.pyxisumo.app.dto.RikishiProfileDto;
import com.pyxisumo.app.dto.SiteStatsDto;
import com.pyxisumo.app.service.SiteDataService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 사이트 자료 REST API — <b>서버 모드(미니 PC)</b> 에서만 켜진다.
 * <br>サイトデータの REST API — <b>サーバーモード（ミニ PC）</b>でのみ有効。
 *
 * <p>주소는 export-site 가 쓰는 파일 위치와 같다:
 * <br>アドレスは export-site が書くファイルの位置と同じ:
 * <pre>
 *   GET http://localhost:8080/api/basho/202611/banzuke   ⇔   web/data/api/basho/202611/banzuke.json
 * </pre>
 * 그래서 화면은 지금(정적 파일)도 나중(서버)도 같은 모양의 자료를 받는다.
 * <br>だから画面は今（静的ファイル）も将来（サーバー）も同じ形のデータを受け取る。
 *
 */
@RestController
@RequestMapping("/api")
@Profile("server")
@RequiredArgsConstructor
public class SiteApiController {

    private final SiteDataService site;

    /** 반즈케가 있는 대회 목록 (최신순) / 番付がある場所の一覧（新しい順） */
    @GetMapping("/basho")
    public List<BashoSummaryDto> findBashoList() {
        return site.findBashoList();
    }

    /** 센슈라쿠 관취 대전 수와 결과가 난 수 / 千秋楽の関取の取組数と決着数 */
    @GetMapping("/basho/{bashoId}/last-day")
    public LastDayDoneDto findLastDayDone(@PathVariable String bashoId) {
        return site.findLastDayDone(bashoId);
    }

    /** 그 대회 자료의 지문 (바뀌면 달라진다) / その場所のデータの指紋（変われば変わる） */
    @GetMapping("/basho/{bashoId}/fingerprint")
    public FingerprintDto findFingerprint(@PathVariable String bashoId) {
        return site.findFingerprint(bashoId);
    }

    /** 사이트 전체 수록 현황 / サイト全体の収録状況 */
    @GetMapping("/site/stats")
    public SiteStatsDto findSiteStats() {
        return site.findSiteStats();
    }

    /** 한 대회의 반즈케 (마쿠시타 아래까지) / 一場所の番付（幕下以下まで） */
    @GetMapping("/basho/{bashoId}/banzuke")
    public List<BanzukeLineDto> findBanzuke(@PathVariable String bashoId) {
        return site.findBanzuke(bashoId);
    }

    /** 한 대회의 반즈케 — 관취(마쿠우치·쥬료)만 / 一場所の番付 — 関取（幕内・十両）のみ */
    @GetMapping("/basho/{bashoId}/banzuke/sekitori")
    public List<BanzukeLineDto> findBanzukeSekitori(@PathVariable String bashoId) {
        return site.findBanzukeSekitori(bashoId);
    }

    /** 모든 선수의 대회별 지위·성적 (선수별, 최신 대회부터) / 全力士の場所別の地位・成績（力士別、新しい場所から） */
    @GetMapping("/rikishi/history")
    public List<RikishiHistoryDto> findAllHistory() {
        return site.findAllHistory();
    }

    /** 마쿠시타 1~15매목이 몇 승이면 다음 대회에 쥬료였나 (지난 10년) / 幕下1〜15枚目が何勝なら翌場所十両だったか（過去10年） */
    @GetMapping("/prediction/promo-rates/{lo}-{hi}")
    public List<PromoRateDto> findPromoRates(@PathVariable String lo, @PathVariable String hi) {
        return site.findPromoRates(lo, hi);
    }

    /** 대전이 들어와 있는 모든 날 / 取組が入っているすべての日 */
    @GetMapping("/basho/{bashoId}/torikumi/days")
    public List<DayNumberDto> findDays(@PathVariable String bashoId) {
        return site.findDays(bashoId);
    }

    /** 대전이 들어와 있는 최근 두 날 / 取組が入っている直近の二日 */
    @GetMapping("/basho/{bashoId}/torikumi/recent-days")
    public List<DayNumberDto> findRecentDays(@PathVariable String bashoId) {
        return site.findRecentDays(bashoId);
    }

    /** 하루치 관취 대전 (두 선수의 그때 지위·역대 전적 포함) / 一日分の関取の取組（両力士の当時の地位・対戦成績付き） */
    @GetMapping("/basho/{bashoId}/torikumi/days/{day}")
    public List<DayBoutDto> findDay(@PathVariable String bashoId, @PathVariable Integer day) {
        return site.findDay(bashoId, day);
    }

    /** 지금 반즈케 선수끼리의 대전 전부 (맞대결 검색용) / 今の番付の力士同士の取組すべて（対戦検索用） */
    @GetMapping("/basho/{bashoId}/h2h")
    public List<H2hBoutDto> findH2hAmongCurrent(@PathVariable String bashoId) {
        return site.findH2hAmongCurrent(bashoId);
    }

    /** 대전 기록이 들어 있는 범위 / 取組記録が入っている範囲 */
    @GetMapping("/torikumi/range")
    public BashoRangeDto findRange() {
        return site.findRange();
    }

    /** 한 해의 대전 (선수 페이지의 '이 대회 대전'·승패 줄 재료) / 一年分の取組（力士ページの「この場所の取組」・星取の材料） */
    @GetMapping("/torikumi/year/{year}")
    public List<BoutDto> findBoutsOfYear(@PathVariable Integer year) {
        return site.findBoutsOfYear(year);
    }

    /** 선수마다 많이 붙은 상대 20명 (2번 이상) / 力士ごとに多く対戦した相手20人（2回以上） */
    @GetMapping("/rikishi/opponents")
    public List<OpponentDto> findTopOpponentsAll() {
        return site.findTopOpponentsAll();
    }

    /** 금성 수 (마에가시라가 요코즈나를 이긴 것, 부전승 제외) / 金星の数（前頭が横綱に勝ったもの、不戦勝除く） */
    @GetMapping("/rikishi/kinboshi")
    public List<KinboshiDto> findKinboshiAll() {
        return site.findKinboshiAll();
    }

    /** 선수 페이지가 만들어지는 id (반즈케에 오른 적 있는 사람) / 力士ページが作られる id（番付に載ったことがある人） */
    @GetMapping("/rikishi/with-page")
    public List<RikishiIdDto> findIdsWithPage() {
        return site.findIdsWithPage();
    }

    /** 선수 프로필 (최고 지위·통산 성적 포함) / 力士プロフィール（最高位・通算成績付き） */
    @GetMapping("/rikishi/profiles")
    public List<RikishiProfileDto> findProfiles() {
        return site.findProfiles();
    }

    /** 선수마다 가장 최근 시코나 / 力士ごとの最新の四股名 */
    @GetMapping("/rikishi/shikona")
    public List<LatestShikonaDto> findLatestAll() {
        return site.findLatestAll();
    }

    /** 한 대회의 우승·삼상 (그 대회 지위·성적 포함) / 一場所の優勝・三賞（その場所の地位・成績付き） */
    @GetMapping("/basho/{bashoId}/awards")
    public List<BashoAwardLineDto> findForBasho(@PathVariable String bashoId) {
        return site.findForBasho(bashoId);
    }

    /** 우승·삼상 전부 / 優勝・三賞すべて */
    @GetMapping("/rikishi/awards")
    public List<AwardDto> findAllAwards() {
        return site.findAllAwards();
    }

    /** 헤야 디렉토리 (세키토리 수·SNS) / 部屋ディレクトリ（関取数・SNS） */
    @GetMapping("/heya")
    public List<HeyaCardDto> findDirectory() {
        return site.findDirectory();
    }

    /** 헤야마다 지금의 세키토리 / 部屋ごとの現在の関取 */
    @GetMapping("/heya/members")
    public List<HeyaMemberDto> findSekitoriMembersAll() {
        return site.findSekitoriMembersAll();
    }

    /** 가장 최근의 예측 실행 / 最新の予想の実行 */
    @GetMapping("/prediction/latest")
    public PredictionRunDto findLatest() {
        return site.findLatest();
    }

    /** 예측 적중률 기록 / 予想の的中率の記録 */
    @GetMapping("/prediction/accuracy")
    public List<AccuracyDto> findAccuracyHistory() {
        return site.findAccuracyHistory();
    }

    /** 예측 한 줄씩 (직전 지위·성적, 발표 뒤에는 실제 지위) / 予想一行ずつ（直前の地位・成績、発表後は実際の地位） */
    @GetMapping("/prediction/{runId}/entries")
    public List<PredictionLineDto> findEntries(@PathVariable Long runId) {
        return site.findEntries(runId);
    }

    /** 최신 예측에 선수가 있는 헤야 / 最新の予想に力士がいる部屋 */
    @GetMapping("/prediction/heya")
    public List<HeyaSlugDto> findPredictedHeyaSlugs() {
        return site.findPredictedHeyaSlugs();
    }

    /** 결정수 이름표 (세 언어) / 決まり手の名前（三言語） */
    @GetMapping("/kimarite")
    public List<KimariteNameDto> findNames() {
        return site.findNames();
    }
}
