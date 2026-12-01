package com.pyxisumo.app.service;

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
import com.pyxisumo.app.repository.BanzukeEntryRepository;
import com.pyxisumo.app.repository.BashoAwardRepository;
import com.pyxisumo.app.repository.BashoRepository;
import com.pyxisumo.app.repository.HeyaRepository;
import com.pyxisumo.app.repository.KimariteRepository;
import com.pyxisumo.app.repository.PredictionEntryRepository;
import com.pyxisumo.app.repository.PredictionRunRepository;
import com.pyxisumo.app.repository.RikishiRepository;
import com.pyxisumo.app.repository.ShikonaRepository;
import com.pyxisumo.app.repository.TorikumiRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 사이트 화면에 필요한 자료를 모아 주는 서비스 — 저장소(repository)에서 읽고 DTO 로 바꾼다.
 * <br>サイト画面に必要なデータを集めるサービス — リポジトリから読み、DTO に変換する。
 *
 * <pre>
 *   export-site (SiteExportService) ─┐
 *   REST API   (SiteApiController) ──┴─▶ SiteDataService ─▶ repository (@Query) ─▶ DB
 *                                           Row ─▶ DTO (record) ─▶ JSON
 * </pre>
 *
 * <p>메서드 이름은 화면 쪽 web/src/lib/api.ts 의 {@code Api.이름} 과 같다 — 어느 화면이 무엇을 쓰는지 찾기 쉽게.
 * <br>メソッド名は画面側 api.ts の {@code Api.名前} と同じ — どの画面が何を使うか探しやすいように。
 *
 * <p>{@code @Transactional(readOnly = true)} — 읽기만 한다 (DB 에 쓰지 않는다).
 * <br>読むだけ（DB に書かない）。
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SiteDataService {

    /**
     * '마쿠시타 명단이 있다' 로 칠 인원 — 이보다 적으면 그 대회는 승진 확률 계산에서 뺀다 (파이썬판과 같은 60).
     * <br>「幕下の名簿がある」とみなす人数 — これより少ない場所は昇進確率の計算から除く（Python 版と同じ 60）。
     */
    public static final int PROMO_MIN_MAKUSHITA = 60;

    private final BashoRepository bashoRepository;
    private final BanzukeEntryRepository banzukeEntryRepository;
    private final TorikumiRepository torikumiRepository;
    private final RikishiRepository rikishiRepository;
    private final ShikonaRepository shikonaRepository;
    private final BashoAwardRepository bashoAwardRepository;
    private final HeyaRepository heyaRepository;
    private final PredictionRunRepository predictionRunRepository;
    private final PredictionEntryRepository predictionEntryRepository;
    private final KimariteRepository kimariteRepository;

    /**
     * 반즈케가 있는 대회 목록 (최신순).
     * <br>番付がある場所の一覧（新しい順）。
     */
    public List<BashoSummaryDto> findBashoList() {
        return bashoRepository.findBashoList().stream().map(BashoSummaryDto::from).toList();
    }

    /**
     * 센슈라쿠 관취 대전 수와 결과가 난 수.
     * <br>千秋楽の関取の取組数と決着数。
     * @return 없으면 null / なければ null
     */
    public LastDayDoneDto findLastDayDone(String bashoId) {
        return bashoRepository.findLastDayDone(bashoId).map(LastDayDoneDto::from).orElse(null);
    }

    /**
     * 그 대회 자료의 지문 (바뀌면 달라진다).
     * <br>その場所のデータの指紋（変われば変わる）。
     * @return 없으면 null / なければ null
     */
    public FingerprintDto findFingerprint(String bashoId) {
        return bashoRepository.findFingerprint(bashoId).map(FingerprintDto::from).orElse(null);
    }

    /**
     * 사이트 전체 수록 현황.
     * <br>サイト全体の収録状況。
     * @return 없으면 null / なければ null
     */
    public SiteStatsDto findSiteStats() {
        return bashoRepository.findSiteStats().map(SiteStatsDto::from).orElse(null);
    }

    /**
     * 한 대회의 반즈케 (마쿠시타 아래까지).
     * <br>一場所の番付（幕下以下まで）。
     */
    public List<BanzukeLineDto> findBanzuke(String bashoId) {
        return banzukeEntryRepository.findBanzuke(bashoId).stream().map(BanzukeLineDto::from).toList();
    }

    /**
     * 한 대회의 반즈케 — 관취(마쿠우치·쥬료)만.
     * <br>一場所の番付 — 関取（幕内・十両）のみ。
     */
    public List<BanzukeLineDto> findBanzukeSekitori(String bashoId) {
        return banzukeEntryRepository.findBanzukeSekitori(bashoId).stream().map(BanzukeLineDto::from).toList();
    }

    /**
     * 모든 선수의 대회별 지위·성적 (선수별, 최신 대회부터).
     * <br>全力士の場所別の地位・成績（力士別、新しい場所から）。
     */
    public List<RikishiHistoryDto> findAllHistory() {
        return banzukeEntryRepository.findAllHistory().stream().map(RikishiHistoryDto::from).toList();
    }

    /**
     * 마쿠시타 1~15매목이 몇 승이면 다음 대회에 쥬료였나 (지난 10년).
     * <br>幕下1〜15枚目が何勝なら翌場所十両だったか（過去10年）。
     * @param lo 처음 대회 (보통 10년 전) / 最初の場所（通常10年前）
     * @param hi 마지막 대회 / 最後の場所
     */
    public List<PromoRateDto> findPromoRates(String lo, String hi) {
        return banzukeEntryRepository.findPromoRates(lo, hi, PROMO_MIN_MAKUSHITA).stream().map(PromoRateDto::from).toList();
    }

    /**
     * 대전이 들어와 있는 모든 날.
     * <br>取組が入っているすべての日。
     */
    public List<DayNumberDto> findDays(String bashoId) {
        return torikumiRepository.findDays(bashoId).stream().map(DayNumberDto::from).toList();
    }

    /**
     * 대전이 들어와 있는 최근 두 날.
     * <br>取組が入っている直近の二日。
     */
    public List<DayNumberDto> findRecentDays(String bashoId) {
        return torikumiRepository.findRecentDays(bashoId).stream().map(DayNumberDto::from).toList();
    }

    /**
     * 하루치 관취 대전 (두 선수의 그때 지위·역대 전적 포함).
     * <br>一日分の関取の取組（両力士の当時の地位・対戦成績付き）。
     */
    public List<DayBoutDto> findDay(String bashoId, Integer day) {
        return torikumiRepository.findDay(bashoId, day).stream().map(DayBoutDto::from).toList();
    }

    /**
     * 지금 반즈케 선수끼리의 대전 전부 (맞대결 검색용).
     * <br>今の番付の力士同士の取組すべて（対戦検索用）。
     */
    public List<H2hBoutDto> findH2hAmongCurrent(String bashoId) {
        return torikumiRepository.findH2hAmongCurrent(bashoId).stream().map(H2hBoutDto::from).toList();
    }

    /**
     * 대전 기록이 들어 있는 범위.
     * <br>取組記録が入っている範囲。
     * @return 없으면 null / なければ null
     */
    public BashoRangeDto findRange() {
        return torikumiRepository.findRange().map(BashoRangeDto::from).orElse(null);
    }

    /**
     * 한 해의 대전 (선수 페이지의 '이 대회 대전'·승패 줄 재료).
     * <br>一年分の取組（力士ページの「この場所の取組」・星取の材料）。
     * <p>한 해(1월~12월 대회)씩 나눠 읽는다 — 한 번에 읽으면 원격 DB 가 끊는다 (파이썬판과 같다).
     * <br>一年（1月〜12月場所）ずつ読む — 一度に読むと遠隔 DB が切断する（Python 版と同じ）。
     */
    public List<BoutDto> findBoutsOfYear(Integer year) {
        return torikumiRepository.findBoutsBetween(year + "01", year + "12").stream().map(BoutDto::from).toList();
    }

    /**
     * 선수마다 많이 붙은 상대 20명 (2번 이상).
     * <br>力士ごとに多く対戦した相手20人（2回以上）。
     */
    public List<OpponentDto> findTopOpponentsAll() {
        return torikumiRepository.findTopOpponentsAll().stream().map(OpponentDto::from).toList();
    }

    /**
     * 금성 수 (마에가시라가 요코즈나를 이긴 것, 부전승 제외).
     * <br>金星の数（前頭が横綱に勝ったもの、不戦勝除く）。
     */
    public List<KinboshiDto> findKinboshiAll() {
        return torikumiRepository.findKinboshiAll().stream().map(KinboshiDto::from).toList();
    }

    /**
     * 선수 페이지가 만들어지는 id (반즈케에 오른 적 있는 사람).
     * <br>力士ページが作られる id（番付に載ったことがある人）。
     */
    public List<RikishiIdDto> findIdsWithPage() {
        return rikishiRepository.findIdsWithPage().stream().map(RikishiIdDto::from).toList();
    }

    /**
     * 선수 프로필 (최고 지위·통산 성적 포함).
     * <br>力士プロフィール（最高位・通算成績付き）。
     */
    public List<RikishiProfileDto> findProfiles() {
        return rikishiRepository.findProfiles().stream().map(RikishiProfileDto::from).toList();
    }

    /**
     * 선수마다 가장 최근 시코나.
     * <br>力士ごとの最新の四股名。
     */
    public List<LatestShikonaDto> findLatestAll() {
        return shikonaRepository.findLatestAll().stream().map(LatestShikonaDto::from).toList();
    }

    /**
     * 한 대회의 우승·삼상 (그 대회 지위·성적 포함).
     * <br>一場所の優勝・三賞（その場所の地位・成績付き）。
     */
    public List<BashoAwardLineDto> findForBasho(String bashoId) {
        return bashoAwardRepository.findForBasho(bashoId).stream().map(BashoAwardLineDto::from).toList();
    }

    /**
     * 우승·삼상 전부.
     * <br>優勝・三賞すべて。
     */
    public List<AwardDto> findAllAwards() {
        return bashoAwardRepository.findAllAwards().stream().map(AwardDto::from).toList();
    }

    /**
     * 헤야 디렉토리 (세키토리 수·SNS).
     * <br>部屋ディレクトリ（関取数・SNS）。
     */
    public List<HeyaCardDto> findDirectory() {
        return heyaRepository.findDirectory().stream().map(HeyaCardDto::from).toList();
    }

    /**
     * 헤야마다 지금의 세키토리.
     * <br>部屋ごとの現在の関取。
     */
    public List<HeyaMemberDto> findSekitoriMembersAll() {
        return heyaRepository.findSekitoriMembersAll().stream().map(HeyaMemberDto::from).toList();
    }

    /**
     * 가장 최근의 예측 실행.
     * <br>最新の予想の実行。
     * @return 없으면 null / なければ null
     */
    public PredictionRunDto findLatest() {
        return predictionRunRepository.findLatest().map(PredictionRunDto::from).orElse(null);
    }

    /**
     * 예측 적중률 기록.
     * <br>予想の的中率の記録。
     */
    public List<AccuracyDto> findAccuracyHistory() {
        return predictionRunRepository.findAccuracyHistory().stream().map(AccuracyDto::from).toList();
    }

    /**
     * 예측 한 줄씩 (직전 지위·성적, 발표 뒤에는 실제 지위).
     * <br>予想一行ずつ（直前の地位・成績、発表後は実際の地位）。
     */
    public List<PredictionLineDto> findEntries(Long runId) {
        return predictionEntryRepository.findEntries(runId).stream().map(PredictionLineDto::from).toList();
    }

    /**
     * 최신 예측에 선수가 있는 헤야.
     * <br>最新の予想に力士がいる部屋。
     */
    public List<HeyaSlugDto> findPredictedHeyaSlugs() {
        return predictionEntryRepository.findPredictedHeyaSlugs().stream().map(HeyaSlugDto::from).toList();
    }

    /**
     * 결정수 이름표 (세 언어).
     * <br>決まり手の名前（三言語）。
     */
    public List<KimariteNameDto> findNames() {
        return kimariteRepository.findNames().stream().map(KimariteNameDto::from).toList();
    }
}
