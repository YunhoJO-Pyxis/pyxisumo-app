package com.pyxisumo.app.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pyxisumo.app.controller.SiteApiController;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 저장소(repository)의 SQL 이 바르게 적혔는지 — DB 없이 확인한다.
 * <br>リポジトリの SQL が正しく書かれているか — DB なしで確認する。
 *
 * <ul>
 *   <li>SQL 의 {@code :이름} 과 메서드의 {@code @Param("이름")} 이 하나도 빠짐없이 맞는가
 *       / SQL の {@code :名前} とメソッドの {@code @Param("名前")} が過不足なく合うか</li>
 *   <li>PostgreSQL 전용 {@code ::} (형 바꾸기)를 쓰지 않았는가 — JPA 가 이름 붙은 값으로 오해한다. CAST(… AS …) 로 쓴다
 *       / PostgreSQL 専用の {@code ::} を使っていないか — JPA が名前付きパラメータと誤解する</li>
 *   <li>REST API 주소가 겹치지 않는가 / REST API のアドレスが重複しないか</li>
 * </ul>
 */
class RepositoryQueryTest {

    private static final List<Class<?>> REPOSITORIES = List.of(
        BashoRepository.class, BanzukeEntryRepository.class, TorikumiRepository.class,
        RikishiRepository.class, ShikonaRepository.class, BashoAwardRepository.class,
        HeyaRepository.class, PredictionRunRepository.class, PredictionEntryRepository.class,
        KimariteRepository.class);

    /** {@code :bashoId} 같은 이름 붙은 값 (작은따옴표 안은 뺀다) / 名前付きパラメータ（引用符の中は除く） */
    private static final Pattern NAMED = Pattern.compile("(?<![:\\w]):([A-Za-z]\\w*)");

    @Test
    void everyNamedParameterHasParam() {
        int checked = 0;
        for (Class<?> repo : REPOSITORIES) {
            for (Method m : repo.getDeclaredMethods()) {
                Query q = m.getAnnotation(Query.class);
                if (q == null) continue;
                checked++;
                String sql = withoutStrings(q.value());
                String where = repo.getSimpleName() + "." + m.getName();
                assertTrue(q.nativeQuery(), where + ": nativeQuery = true 여야 한다");
                assertFalse(sql.contains("::"), where + ": '::' 대신 CAST(… AS …) / '::' の代わりに CAST");

                Set<String> inSql = new TreeSet<>();
                Matcher mt = NAMED.matcher(sql);
                while (mt.find()) inSql.add(mt.group(1));
                Set<String> inParams = new TreeSet<>();
                for (Parameter p : m.getParameters()) {
                    Param a = p.getAnnotation(Param.class);
                    assertTrue(a != null, where + ": @Param 이 없는 인자 / @Param のない引数 " + p.getName());
                    inParams.add(a.value());
                }
                assertEquals(inSql, inParams, where);
            }
        }
        assertTrue(checked >= 30, "조회 수 / クエリ数: " + checked);
    }

    @Test
    void apiPathsAreUnique() {
        Set<String> seen = new HashSet<>();
        for (Method m : SiteApiController.class.getDeclaredMethods()) {
            GetMapping g = m.getAnnotation(GetMapping.class);
            if (g == null) continue;
            for (String path : g.value()) {
                // {bashoId} 와 {runId} 는 같은 자리로 본다 / 変数名の違いは同じ位置とみなす
                assertTrue(seen.add(path.replaceAll("\\{\\w+}", "{}")), "주소가 겹친다 / アドレスの重複: " + path);
            }
        }
        assertTrue(seen.size() >= 28, "API 수 / API 数: " + seen.size());
    }

    /** '…' 안을 지운다 (':' 같은 글자가 이름 붙은 값으로 보이지 않게) / '…' の中を消す */
    private static String withoutStrings(String sql) {
        return sql.replaceAll("'[^']*'", "''");
    }
}
