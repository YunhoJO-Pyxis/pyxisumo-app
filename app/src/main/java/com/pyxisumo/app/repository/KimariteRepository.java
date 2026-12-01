package com.pyxisumo.app.repository;

import com.pyxisumo.app.entity.Kimarite;
import com.pyxisumo.app.repository.row.KimariteNameRow;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * 결정수(kimarite).
 * <br>決まり手（kimarite）。
 *
 * <p>읽기 전용이다. 화면용 조회는 파이썬판과 결과를 똑같이 맞추려고 SQL 을 그대로 쓴다
 * ({@code nativeQuery = true}). 결과는 {@code repository.row} 의 인터페이스로 받는다.
 * <br>読み取り専用。画面用のクエリは Python 版と結果を同じにするため SQL をそのまま使う。
 * 結果は {@code repository.row} のインターフェースで受け取る。
 * <p>쓰기(자료 받기)는 {@code repository.jdbc.IngestWriter} 가 한다 / 書き込み（データ取得）は IngestWriter が行う。
 */
@Repository
public interface KimariteRepository extends JpaRepository<Kimarite, String> {

    /**
     * 결정수 이름표 (세 언어).
     * <br>決まり手の名前（三言語）。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: KIMARITE_NAMES · 화면용 주소 / 画面用アドレス: /api/kimarite
     */
    @Query(nativeQuery = true, value = """
            SELECT code AS "code",
                   name_ko AS "nameKo",
                   name_ja AS "nameJa",
                   name_en AS "nameEn"
            FROM kimarite ORDER BY code
            """)
    List<KimariteNameRow> findNames();
}
