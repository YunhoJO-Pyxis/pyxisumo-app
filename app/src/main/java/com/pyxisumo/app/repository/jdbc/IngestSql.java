package com.pyxisumo.app.repository.jdbc;

/**
 * 수집이 DB 에 쓰는 SQL. 전부 <b>여러 번 돌려도 결과가 같다</b>(멱등) — 배치가 겹쳐 떠도 안전하다.
 * <br>収集が DB に書く SQL。すべて<b>何度実行しても結果が同じ</b>（冪等）— バッチが重なっても安全。
 *
 * <p>파이썬 원본 pyxisumo/db.py 의 SQL 과 글자 그대로 같다 (자리표시자만 %s → ?).
 * 선수 번호는 API 번호(sumo_api_id)로 받아 DB 번호(rikishi.id)로 바꿔 넣는다.
 * <br>Python 原本 pyxisumo/db.py の SQL と文字どおり同じ（プレースホルダのみ %s → ?）。
 * 力士番号は API の番号（sumo_api_id）で受け取り、DB の番号（rikishi.id）に変換して入れる。
 */
public enum IngestSql {

    /** 헤야 / 部屋 — (slug, name_ja, name_en, name_ko) */
    UPSERT_HEYA("""
        INSERT INTO heya (slug, name_ja, name_en, name_ko)
        VALUES (?, ?, ?, ?)
        ON CONFLICT (slug) DO UPDATE SET
          name_ja = COALESCE(EXCLUDED.name_ja, heya.name_ja),
          name_en = COALESCE(EXCLUDED.name_en, heya.name_en),
          name_ko = COALESCE(EXCLUDED.name_ko, heya.name_ko),
          updated_at = now()
        """),

    /** 선수 기본 정보 / 力士の基本情報 — (api id, 생일, 출신, 키, 몸무게, 헤야 slug, 데뷔, 은퇴) */
    UPSERT_RIKISHI("""
        INSERT INTO rikishi (
          sumo_api_id, birth_date, shusshin, height_cm, weight_kg,
          heya_id, debut_basho, retired_basho
        )
        VALUES (
          ?, ?, ?, ?, ?,
          (SELECT id FROM heya WHERE slug = ?), ?, ?
        )
        ON CONFLICT (sumo_api_id) DO UPDATE SET
          birth_date    = COALESCE(EXCLUDED.birth_date,    rikishi.birth_date),
          shusshin      = COALESCE(EXCLUDED.shusshin,      rikishi.shusshin),
          height_cm     = COALESCE(EXCLUDED.height_cm,     rikishi.height_cm),
          weight_kg     = COALESCE(EXCLUDED.weight_kg,     rikishi.weight_kg),
          heya_id       = COALESCE(EXCLUDED.heya_id,       rikishi.heya_id),
          debut_basho   = COALESCE(EXCLUDED.debut_basho,   rikishi.debut_basho),
          retired_basho = EXCLUDED.retired_basho,
          updated_at    = now()
        """),

    /** 시코나 이력 / 四股名の履歴 — (api id, 시작 대회, 끝 대회, 한자, 가나, 영문) */
    UPSERT_SHIKONA("""
        INSERT INTO shikona (rikishi_id, from_basho, to_basho, name_ja, name_kana, name_en)
        VALUES ((SELECT id FROM rikishi WHERE sumo_api_id = ?), ?, ?, ?, ?, ?)
        ON CONFLICT (rikishi_id, from_basho) DO UPDATE SET
          to_basho  = EXCLUDED.to_basho,
          name_ja   = COALESCE(EXCLUDED.name_ja,   shikona.name_ja),
          name_kana = COALESCE(EXCLUDED.name_kana, shikona.name_kana),
          name_en   = COALESCE(EXCLUDED.name_en,   shikona.name_en)
        """),

    /** 대회 / 場所 — (id, 이름, 초일, 센슈라쿠) */
    UPSERT_BASHO("""
        INSERT INTO basho (id, name_ja, start_date, end_date)
        VALUES (?, ?, ?, ?)
        ON CONFLICT (id) DO UPDATE SET
          name_ja    = COALESCE(EXCLUDED.name_ja,    basho.name_ja),
          start_date = COALESCE(EXCLUDED.start_date, basho.start_date),
          end_date   = COALESCE(EXCLUDED.end_date,   basho.end_date),
          updated_at = now()
        """),

    /** 반즈케 한 칸 + 성적 / 番付の一枠＋成績 — (대회, api id, 단, 종류, 매수, 동서, 원문, 승, 패, 휴) */
    UPSERT_BANZUKE("""
        INSERT INTO banzuke_entry (
          basho_id, rikishi_id, division, rank_kind, rank_num, side,
          rank_label, wins, losses, absences
        )
        VALUES (
          ?, (SELECT id FROM rikishi WHERE sumo_api_id = ?),
          ?::division_t, ?::rank_kind_t, ?, ?::side_t,
          ?, ?, ?, ?
        )
        ON CONFLICT (basho_id, rikishi_id) DO UPDATE SET
          division   = EXCLUDED.division,
          rank_kind  = EXCLUDED.rank_kind,
          rank_num   = EXCLUDED.rank_num,
          side       = EXCLUDED.side,
          rank_label = EXCLUDED.rank_label,
          wins       = EXCLUDED.wins,
          losses     = EXCLUDED.losses,
          absences   = EXCLUDED.absences
        """),

    /** 결정수 용어집 / 決まり手の用語集 — (code, 일본어, 영어, 분류) */
    UPSERT_KIMARITE("""
        INSERT INTO kimarite (code, name_ja, name_en, category)
        VALUES (?, ?, ?, ?)
        ON CONFLICT (code) DO UPDATE SET
          name_ja  = COALESCE(EXCLUDED.name_ja,  kimarite.name_ja),
          name_en  = COALESCE(EXCLUDED.name_en,  kimarite.name_en),
          category = COALESCE(EXCLUDED.category, kimarite.category)
        """),

    /**
     * 처음 보는 결정수는 이름만 담은 자리를 먼저 만든다 (대전 표의 외래키 때문에).
     * <br>初めて見る決まり手は名前だけの枠を先に作る（取組表の外部キーのため）。
     */
    UPSERT_KIMARITE_STUB("""
        INSERT INTO kimarite (code, name_en) VALUES (?, ?)
        ON CONFLICT (code) DO NOTHING
        """),

    /**
     * 표에 없는 선수 번호는 자리만 먼저 만든다 — 한 명 없다고 그 대회가 통째로 안 들어가는 일을 막는다.
     * <br>表にない力士番号は枠だけ先に作る — 一人いないだけで場所全体が入らない事故を防ぐ。
     */
    UPSERT_RIKISHI_STUB("""
        INSERT INTO rikishi (sumo_api_id) VALUES (?)
        ON CONFLICT (sumo_api_id) DO NOTHING
        """),

    /** 대전 한 판 / 取組一番 — (대회, 날, 단, 번호, 동 api, 서 api, 승자 api, 결정수, 부전) */
    UPSERT_TORIKUMI("""
        INSERT INTO torikumi (
          basho_id, day, division, match_no,
          east_id, west_id, winner_id, kimarite, is_fusen
        )
        VALUES (
          ?, ?, ?::division_t, ?,
          (SELECT id FROM rikishi WHERE sumo_api_id = ?),
          (SELECT id FROM rikishi WHERE sumo_api_id = ?),
          (SELECT id FROM rikishi WHERE sumo_api_id = ?),
          ?, ?
        )
        ON CONFLICT (basho_id, day, division, match_no) DO UPDATE SET
          east_id   = EXCLUDED.east_id,
          west_id   = EXCLUDED.west_id,
          winner_id = EXCLUDED.winner_id,
          kimarite  = EXCLUDED.kimarite,
          is_fusen  = EXCLUDED.is_fusen
        """),

    /** 한 대회의 하위 단 대전을 지운다 (반즈케 기록에서 매번 새로 만든다) / 下位の段の取組を消す */
    DELETE_TORIKUMI_LOWER("""
        DELETE FROM torikumi
        WHERE basho_id = ? AND division IN ('Sandanme','Jonidan','Jonokuchi')
        """),

    /** 우승·삼상 지우기 / 優勝・三賞を消す — (대회) */
    CLEAR_AWARDS("""
        DELETE FROM basho_award WHERE basho_id = ?
        """),

    /** 우승·삼상 / 優勝・三賞 — (대회, 상, 단, api id) */
    INSERT_AWARD("""
        INSERT INTO basho_award (basho_id, rikishi_id, award, division)
        SELECT ?, r.id, ?, ?::division_t
        FROM rikishi r WHERE r.sumo_api_id = ?
        ON CONFLICT DO NOTHING
        """);

    /** SQL 본문 / SQL 本文 */
    public final String text;

    IngestSql(String text) {
        this.text = text;
    }
}
