package com.pyxisumo.app.controller;

import com.pyxisumo.app.service.BashoService;
import com.pyxisumo.app.service.ingest.Values;
import com.pyxisumo.app.schedule.RunStatus;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <b>서버 모드(미니 PC)</b>의 상태 보기 — 오늘 날짜, 지금 열리는 대회, 마지막 자동 실행 결과.
 * 사이트 자료 API 는 {@link SiteApiController}.
 * <br><b>サーバーモード（ミニ PC）</b>の状態表示 — 今日の日付、開催中の場所、最後の自動実行の結果。サイトデータの API は SiteApiController。
 *
 * <pre>GET http://localhost:8080/api/status</pre>
 */
@RestController
@RequestMapping("/api")
@Profile("server")
@RequiredArgsConstructor
public class StatusController {

    private final BashoService bashoService;
    private final RunStatus status;

    @GetMapping("/status")
    public Map<String, Object> status() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("today", Values.todayJst().toString());
        out.put("activeBasho", bashoService.findActive(Values.todayJst()).orElse(null));
        out.put("lastRun", status.last());
        out.put("lastError", status.lastError());
        return out;
    }
}
