package com.pyxisumo.app.client.sumoapi;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Sumo-API 에서 필요한 주소들. 실제 구현은 {@link HttpSumoApi}, 시험에서는 가짜 구현을 넣는다.
 * <br>Sumo-API の必要な URL。実装は {@link HttpSumoApi}、テストでは偽の実装を入れる。
 *
 * <p>없는 자료(아직 발표 전인 대진표 등)는 null 을 돌려준다 — 오류가 아니라 '아직' 이다.
 * <br>存在しない資料（未発表の取組など）は null を返す — エラーではなく「まだ」。
 */
public interface SumoApi {

    /** /api/basho/{id} — 대회 정보(초일·센슈라쿠), 우승·삼상 / 場所情報（初日・千秋楽）、優勝・三賞 */
    JsonNode basho(String bashoId);

    /** /api/basho/{id}/banzuke/{단} — 반즈케와 성적 / 番付と成績 */
    JsonNode banzuke(String bashoId, String division);

    /** /api/basho/{id}/torikumi/{단}/{날} — 그날의 대진표·결과 / その日の取組・結果 */
    JsonNode torikumi(String bashoId, String division, int day);

    /** /api/rikishis — 선수 목록 한 쪽 (최대 1000명) / 力士一覧の1ページ（最大1000人） */
    JsonNode rikishis(int limit, int skip, boolean includeRetired);

    /** /api/kimarite — 결정수 목록 / 決まり手の一覧 */
    JsonNode kimarite();
}
