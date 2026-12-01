package com.pyxisumo.app.schedule;

import com.pyxisumo.app.batch.DayRange;
import com.pyxisumo.app.dto.ActiveBashoDto;
import com.pyxisumo.app.service.BashoService;
import com.pyxisumo.app.service.ingest.IngestService;
import com.pyxisumo.app.service.ingest.Values;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * <b>서버 모드(미니 PC)</b> — GitHub Actions 의 cron 대신 Spring 이 정해진 시각에 직접 실행한다.
 * <br><b>サーバーモード（ミニ PC）</b> — GitHub Actions の cron の代わりに Spring が決まった時刻に直接実行する。
 *
 * <p>하는 일은 batch 모드와 <b>같은 IngestService</b> 다. 바뀌는 것은 '누가 언제 부르나' 뿐이다.
 * GitHub Actions 처럼 월 2,000분 한도가 없으므로 장중 간격을 더 줄일 수 있다 (기본 3분).
 * 시각은 application-server.yml 에서 바꾼다.
 * <br>行う処理は batch モードと<b>同じ IngestService</b>。変わるのは「誰がいつ呼ぶか」だけ。
 * GitHub Actions のような月 2,000 分の上限がないので場所中の間隔を短くできる（既定 3 分）。
 * 時刻は application-server.yml で変更する。
 *
 * <p>(예측 만들기·사이트 만들기는 2·3단계에서 여기에 이어 붙인다 / 予想・サイト作成は第2・3段階でここに続ける)
 */
@Slf4j
@Component
@Profile("server")
@RequiredArgsConstructor
public class LiveScheduler {

    private final IngestService ingest;
    private final BashoService bashoService;
    private final RunStatus status;

    /**
     * 장중 갱신 — 기본: 홀수 달 13~19시, 3분마다. 대회 기간(초일 전날~센슈라쿠)이 아니면 아무것도 안 한다.
     * <br>場所中の更新 — 既定: 奇数月の 13〜19 時、3 分ごと。場所期間（初日前日〜千秋楽）でなければ何もしない。
     */
    @Scheduled(cron = "${pyxisumo.schedule.live:0 */3 13-19 * 1,3,5,7,9,11 *}", zone = "Asia/Tokyo")
    public void live() {
        Optional<ActiveBashoDto> act = bashoService.findActive(Values.todayJst());
        if (act.isEmpty()) return;
        String b = act.get().id();
        try {
            ingest.live(b, DayRange.todayAndTomorrow(act.get().day()));
            status.ok("live", b + " " + act.get().day() + "일째");
        } catch (RuntimeException e) {
            log.error("장중 갱신 실패 / 場所中の更新に失敗: {}", e.toString(), e);
            status.fail("live", e.toString());
        }
    }

    /** 매일 갱신 — 기본 05:00 / 毎日の更新 — 既定 05:00 */
    @Scheduled(cron = "${pyxisumo.schedule.daily:0 0 5 * * *}", zone = "Asia/Tokyo")
    public void daily() {
        try {
            try {
                ingest.kimarite();
            } catch (RuntimeException e) {
                log.warn("결정수 목록 실패 / 決まり手一覧の失敗: {}", e.toString());
            }
            ingest.rikishis();
            bashoService.findLatestReleased(Values.todayJst()).ifPresent(ingest::basho);
            status.ok("daily", "");
        } catch (RuntimeException e) {
            log.error("매일 갱신 실패 / 毎日の更新に失敗: {}", e.toString(), e);
            status.fail("daily", e.toString());
        }
    }
}
