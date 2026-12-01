package com.pyxisumo.app.dto;

import java.math.BigDecimal;

/**
 * DB 값 → DTO 값 바꾸기 (작은 정수·소수).
 * <br>DB の値 → DTO の値への変換（小さい整数・小数）。
 *
 * <p>DB 의 SMALLINT 는 Short, NUMERIC 은 BigDecimal 로 온다. 화면(JSON)에서는 그냥 숫자면 되므로
 * Integer / Double 로 맞춘다.
 * <br>DB の SMALLINT は Short、NUMERIC は BigDecimal で来る。画面（JSON）ではただの数値でよいので Integer / Double に揃える。
 */
public final class DtoValues {

    private DtoValues() {
    }

    public static Integer toInteger(Number n) {
        return n == null ? null : n.intValue();
    }

    public static Double toDouble(BigDecimal d) {
        return d == null ? null : d.doubleValue();
    }
}
