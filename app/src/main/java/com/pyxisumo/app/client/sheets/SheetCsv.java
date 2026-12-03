package com.pyxisumo.app.client.sheets;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * '웹에 게시' 한 구글 스프레드시트의 탭 하나를 CSV 로 읽는다 — API 키·서비스 계정이 필요 없다 (읽기 전용).
 * <br>「ウェブに公開」した Google スプレッドシートのタブを CSV で読む — API キー・サービスアカウント不要（読み取り専用）。
 *
 * <p>파이썬 원본: pyxisumo/sync_sheets.py 의 fetch_tab (csv.DictReader 와 같게 첫 줄을 머리글로 쓴다).
 * <br>Python 原本: sync_sheets.py の fetch_tab（csv.DictReader と同じく1行目を見出しにする）。
 */
@Slf4j
@Component
public class SheetCsv {

    static final String CSV_URL = "https://docs.google.com/spreadsheets/d/%s/gviz/tq?tqx=out:csv&sheet=%s";

    private final HttpClient http = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(30))
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build();

    /** 탭 하나 → 행 목록 (머리글 → 값) / タブ一つ → 行の一覧（見出し → 値） */
    public List<Map<String, String>> fetchTab(String sheetId, String tab) {
        String url = String.format(CSV_URL, sheetId, URLEncoder.encode(tab, StandardCharsets.UTF_8).replace("+", "%20"));
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
            .timeout(Duration.ofSeconds(30))
            .header("User-Agent", "PyxiSUMO/0.1")
            .GET().build();
        try {
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (res.statusCode() != 200) {
                throw new IllegalStateException("시트 '" + tab + "' HTTP " + res.statusCode());
            }
            List<Map<String, String>> rows = parse(res.body());
            log.info("시트 / シート '{}': {}행 / 行", tab, rows.size());
            return rows;
        } catch (IOException e) {
            throw new IllegalStateException("시트 '" + tab + "' 를 읽지 못했습니다 / シートを読めませんでした: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("중단됨 / 中断", e);
        }
    }

    /**
     * CSV 글 → 행 목록. 첫 줄은 머리글. 모자란 칸은 null (파이썬 DictReader 와 같다), 빈 줄은 건너뛴다.
     * <br>CSV テキスト → 行の一覧。1行目は見出し。足りない欄は null（DictReader と同じ）、空行は飛ばす。
     */
    public static List<Map<String, String>> parse(String text) {
        List<List<String>> records = records(text.startsWith("﻿") ? text.substring(1) : text);
        List<Map<String, String>> out = new ArrayList<>();
        if (records.isEmpty()) return out;
        List<String> head = records.get(0);
        for (int i = 1; i < records.size(); i++) {
            List<String> r = records.get(i);
            Map<String, String> m = new HashMap<>();
            for (int c = 0; c < head.size(); c++) m.put(head.get(c), c < r.size() ? r.get(c) : null);
            out.add(m);
        }
        return out;
    }

    /** RFC 4180 — 따옴표 안의 쉼표·줄바꿈·"" 를 처리한다 / 引用符内のカンマ・改行・"" を扱う */
    static List<List<String>> records(String s) {
        List<List<String>> out = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder cell = new StringBuilder();
        boolean quoted = false;
        boolean any = false;          // 이 줄에 글자가 하나라도 있었나 / この行に何かあったか
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (quoted) {
                if (ch == '"') {
                    if (i + 1 < s.length() && s.charAt(i + 1) == '"') {
                        cell.append('"');
                        i++;
                    } else {
                        quoted = false;
                    }
                } else {
                    cell.append(ch);
                }
                continue;
            }
            switch (ch) {
                case '"' -> { quoted = true; any = true; }
                case ',' -> { row.add(cell.toString()); cell.setLength(0); any = true; }
                case '\r' -> { /* \r\n 의 \r 은 무시 / \r\n の \r は無視 */ }
                case '\n' -> {
                    if (any || cell.length() > 0) {
                        row.add(cell.toString());
                        out.add(row);
                    }
                    row = new ArrayList<>();
                    cell.setLength(0);
                    any = false;
                }
                default -> { cell.append(ch); any = true; }
            }
        }
        if (any || cell.length() > 0) {
            row.add(cell.toString());
            out.add(row);
        }
        return out;
    }
}
