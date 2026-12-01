package com.pyxisumo.app.repository.jdbc;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * 읽기 전용 비교(check-live)용 — DB 에 들어 있는 반즈케·대전을 <b>Sumo-API 번호</b>로 읽는다.
 * <br>読み取り専用の比較（check-live）用 — DB に入っている番付・取組を <b>Sumo-API の番号</b>で読む。
 *
 * <p>Java 수집이 '쓰려는 줄'(API 번호로 된 목록)과 한 줄씩 맞춰 보려고 같은 모양(List)으로 돌려준다.
 * 그래서 DTO 가 아니라 JdbcTemplate 로 직접 읽는다.
 * <br>Java の収集が「書こうとする行」（API 番号の一覧）と一行ずつ照合するため、同じ形（List）で返す。
 * そのため DTO ではなく JdbcTemplate で直接読む。
 */
@Repository
@RequiredArgsConstructor
public class LiveCompareReader {

    private final JdbcTemplate jdbc;

    /**
     * 반즈케 — (api 번호, 단, 지위, 매수, 동서, 승, 패, 휴).
     * <br>番付 — (API 番号, 段, 地位, 枚数, 東西, 勝, 敗, 休)。
     */
    public List<List<Object>> banzukeByApiId(String bashoId) {
        return jdbc.query("""
                SELECT r.sumo_api_id, CAST(be.division AS text), CAST(be.rank_kind AS text), be.rank_num,
                       CAST(be.side AS text), be.wins, be.losses, be.absences
                FROM banzuke_entry be JOIN rikishi r ON r.id = be.rikishi_id
                WHERE be.basho_id = ?
                """, (rs, i) -> {
                List<Object> row = new ArrayList<>();
                row.add(rs.getLong(1));
                row.add(rs.getString(2));
                row.add(rs.getString(3));
                int num = rs.getInt(4);
                row.add(rs.wasNull() ? null : num);
                row.add(rs.getString(5));
                row.add((long) rs.getInt(6));
                row.add((long) rs.getInt(7));
                row.add((long) rs.getInt(8));
                return row;
            }, bashoId);
    }

    /**
     * 대전 — (날, 단, 번호, 동·서·승자 api 번호, 결정수, 부전).
     * <br>取組 — (日, 段, 番号, 東・西・勝者の API 番号, 決まり手, 不戦)。
     */
    public List<List<Object>> torikumiByApiId(String bashoId, int fromDay, int toDay) {
        return jdbc.query("""
                SELECT t.day, CAST(t.division AS text), t.match_no,
                       e.sumo_api_id, w.sumo_api_id, x.sumo_api_id, t.kimarite, t.is_fusen
                FROM torikumi t
                LEFT JOIN rikishi e ON e.id = t.east_id
                LEFT JOIN rikishi w ON w.id = t.west_id
                LEFT JOIN rikishi x ON x.id = t.winner_id
                WHERE t.basho_id = ? AND t.day BETWEEN ? AND ?
                """, (rs, i) -> {
                List<Object> row = new ArrayList<>();
                row.add(rs.getInt(1));
                row.add(rs.getString(2));
                row.add((long) rs.getInt(3));
                for (int c = 4; c <= 6; c++) {
                    long v = rs.getLong(c);
                    row.add(rs.wasNull() ? null : v);
                }
                row.add(rs.getString(7));
                row.add(rs.getBoolean(8));
                return row;
            }, bashoId, fromDay, toDay);
    }
}
