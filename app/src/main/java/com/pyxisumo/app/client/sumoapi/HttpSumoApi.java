package com.pyxisumo.app.client.sumoapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Sumo-API 를 실제로 부르는 구현 (Java 표준 HttpClient).
 * <br>Sumo-API を実際に呼び出す実装（Java 標準の HttpClient）。
 *
 * <ul>
 *   <li>무료 API 에 대한 예의로 호출 사이를 0.6초 이상 띄운다.
 *       <br>無料 API への礼儀として、呼び出しの間を 0.6 秒以上あける。</li>
 *   <li>429·5xx·망 오류는 2·4·8초 쉬고 다시 해 본다 (최대 4번).
 *       <br>429・5xx・ネットワークエラーは 2・4・8 秒待って再試行する（最大 4 回）。</li>
 *   <li>404 는 '아직 없음' 이므로 null.
 *       <br>404 は「まだない」なので null。</li>
 * </ul>
 * 파이썬 원본: pyxisumo/sumoapi.py 의 SumoApi
 */
@Component
public class HttpSumoApi implements SumoApi {

    private static final Logger log = LoggerFactory.getLogger(HttpSumoApi.class);
    private static final String USER_AGENT = "PyxiSUMO/0.1 (Java)";

    private final String baseUrl;
    private final long minIntervalMs;
    private final int maxRetries;
    private final Duration timeout;
    private final HttpClient http;
    private final ObjectMapper json = new ObjectMapper();
    private long lastCallNanos = 0;

    public HttpSumoApi(
            @Value("${pyxisumo.sumo-api.base-url:https://www.sumo-api.com/api}") String baseUrl,
            @Value("${pyxisumo.sumo-api.min-interval-ms:600}") long minIntervalMs,
            @Value("${pyxisumo.sumo-api.max-retries:4}") int maxRetries,
            @Value("${pyxisumo.sumo-api.timeout-seconds:30}") int timeoutSeconds) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.minIntervalMs = minIntervalMs;
        this.maxRetries = maxRetries;
        this.timeout = Duration.ofSeconds(timeoutSeconds);
        this.http = HttpClient.newBuilder().connectTimeout(this.timeout)
            .followRedirects(HttpClient.Redirect.NORMAL).build();
    }

    @Override
    public JsonNode basho(String bashoId) {
        return get("basho/" + bashoId, Map.of());
    }

    @Override
    public JsonNode banzuke(String bashoId, String division) {
        return get("basho/" + bashoId + "/banzuke/" + division, Map.of());
    }

    @Override
    public JsonNode torikumi(String bashoId, String division, int day) {
        return get("basho/" + bashoId + "/torikumi/" + division + "/" + day, Map.of());
    }

    @Override
    public JsonNode rikishis(int limit, int skip, boolean includeRetired) {
        Map<String, Object> q = new LinkedHashMap<>();
        q.put("limit", limit);
        q.put("skip", skip);
        q.put("intai", includeRetired ? "true" : "false");
        return get("rikishis", q);
    }

    /**
     * /api/kimarite 는 매개변수 없이 부르면 HTTP 400 을 준다 (2026-09 확인). 유력한 조합을 차례로 해 본다.
     * <br>/api/kimarite はパラメータなしだと HTTP 400 を返す（2026-09 確認）。有力な組み合わせを順に試す。
     */
    @Override
    public JsonNode kimarite() {
        List<Map<String, Object>> sets = List.of(
            linked("limit", 1000, "skip", 0),
            linked("sortField", "count", "sortOrder", "desc", "limit", 1000, "skip", 0),
            linked("sortField", "kimarite", "sortOrder", "asc", "limit", 1000, "skip", 0),
            Map.of());
        SumoApiException last = null;
        for (Map<String, Object> params : sets) {
            try {
                JsonNode data = get("kimarite", params);
                if (data != null) return data;
            } catch (SumoApiException e) {
                if (e.status != 400 && e.status != 422) throw e;   // 매개변수 문제가 아니다 / パラメータの問題ではない
                last = e;
            }
        }
        if (last != null) throw last;
        return null;
    }

    private static Map<String, Object> linked(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put((String) kv[i], kv[i + 1]);
        return m;
    }

    /** 한 번 부르기 (쉬기·다시 하기 포함) / 1 回の呼び出し（待機・再試行を含む） */
    JsonNode get(String path, Map<String, Object> params) {
        StringJoiner qs = new StringJoiner("&");
        params.forEach((k, v) -> {
            if (v != null) qs.add(enc(k) + "=" + enc(String.valueOf(v)));
        });
        String url = baseUrl + "/" + path + (qs.length() > 0 ? "?" + qs : "");

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            throttle();
            HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(timeout)
                .header("User-Agent", USER_AGENT).header("Accept", "application/json").GET().build();
            try {
                HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                lastCallNanos = System.nanoTime();
                int code = res.statusCode();
                if (code == 404) return null;
                if (code >= 200 && code < 300) {
                    String body = res.body();
                    return body == null || body.isBlank() ? null : json.readTree(body);
                }
                if ((code == 429 || code >= 500) && attempt < maxRetries) {
                    long backoff = 1L << attempt;
                    log.warn("HTTP {} on {} — {}초 후 다시 / {}秒後に再試行 ({}/{})", code, url, backoff, backoff, attempt, maxRetries);
                    sleep(backoff * 1000);
                    continue;
                }
                throw new SumoApiException("HTTP " + code + " for " + url, code, null);
            } catch (IOException e) {
                lastCallNanos = System.nanoTime();
                if (attempt < maxRetries) {
                    sleep((1L << attempt) * 1000);
                    continue;
                }
                throw new SumoApiException("network error for " + url + ": " + e.getMessage(), 0, e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new SumoApiException("interrupted: " + url, 0, e);
            }
        }
        throw new SumoApiException("giving up on " + url, 0, null);
    }

    private void throttle() {
        long waitMs = minIntervalMs - (System.nanoTime() - lastCallNanos) / 1_000_000;
        if (lastCallNanos != 0 && waitMs > 0) sleep(waitMs);
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
