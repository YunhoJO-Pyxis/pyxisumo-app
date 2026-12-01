package com.pyxisumo.app.service.ingest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pyxisumo.app.client.sumoapi.SumoApi;
import java.io.IOException;
import java.nio.file.Path;

/**
 * 시험용 가짜 Sumo-API — 저장해 둔 응답(fixtures/api_202609.json)을 돌려준다.
 * <br>テスト用の偽 Sumo-API — 保存しておいたレスポンスを返す。
 * "ERROR" 로 적힌 주소는 서버 오류처럼 예외를 던진다 / "ERROR" と書かれた URL はサーバーエラーのように例外を投げる。
 */
class FakeSumoApi implements SumoApi {

    private final JsonNode data;

    FakeSumoApi(Path file) throws IOException {
        this.data = new ObjectMapper().readTree(file.toFile());
    }

    private JsonNode at(String key) {
        JsonNode v = data.get(key);
        if (v != null && v.isTextual() && v.asText().equals("ERROR")) throw new RuntimeException("HTTP 500 (test)");
        return v;
    }

    @Override public JsonNode basho(String b) { return at("basho/" + b); }
    @Override public JsonNode banzuke(String b, String d) { return at("basho/" + b + "/banzuke/" + d); }
    @Override public JsonNode torikumi(String b, String d, int day) { return at("basho/" + b + "/torikumi/" + d + "/" + day); }
    @Override public JsonNode rikishis(int limit, int skip, boolean retired) { return skip == 0 ? at("rikishis") : null; }
    @Override public JsonNode kimarite() { return at("kimarite"); }
}
