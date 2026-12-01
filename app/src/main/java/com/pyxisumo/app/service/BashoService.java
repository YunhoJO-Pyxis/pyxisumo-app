package com.pyxisumo.app.service;

import com.pyxisumo.app.dto.ActiveBashoDto;
import com.pyxisumo.app.repository.BashoRepository;
import java.time.LocalDate;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 대회(basho) 상태 — 지금 열리는 대회, 반즈케가 발표된 최신 대회.
 * <br>場所（basho）の状態 — 開催中の場所、番付が発表された最新の場所。
 *
 * <p>batch 명령(ingest-live·ingest-daily)과 서버 모드의 정시 실행(LiveScheduler)·상태 API 가 쓴다.
 * <br>batch コマンドとサーバーモードの定時実行・状態 API が使う。
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BashoService {

    private final BashoRepository bashoRepository;

    /**
     * 지금 열리는 대회 — 초일 <b>전날</b>부터 센슈라쿠까지를 '열리는 중' 으로 본다 (초일·2일째 대진표는 이틀 전에 나온다).
     * 날짜는 반드시 일본 날짜로 넘긴다 (DB 서버는 UTC 라서 CURRENT_DATE 를 쓰면 하루 어긋난다).
     * <br>開催中の場所 — 初日の<b>前日</b>から千秋楽までを「開催中」とみなす。日付は必ず日本の日付で渡す。
     *
     * @param todayJst 오늘 (일본) / 今日（日本）
     * @return 기간이 아니면 비어 있다 / 期間外なら空
     */
    public Optional<ActiveBashoDto> findActive(LocalDate todayJst) {
        return bashoRepository.findActive(todayJst.toString())
            // 며칠째는 1~15 로 맞춘다 (초일 전날 = 0 → 1) / 何日目は 1〜15 に収める
            .map(r -> new ActiveBashoDto(r.getId().strip(), Math.max(1, Math.min(15, r.getDay()))));
    }

    /**
     * 반즈케가 발표된 가장 최근 대회.
     * <br>番付が発表された最新の場所。
     */
    public Optional<String> findLatestReleased(LocalDate todayJst) {
        return bashoRepository.findLatestReleasedId(todayJst.toString()).map(String::strip);
    }
}
