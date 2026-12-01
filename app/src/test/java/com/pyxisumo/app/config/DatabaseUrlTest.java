package com.pyxisumo.app.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 파이썬판의 DATABASE_URL 을 JDBC 로 / Python 版の DATABASE_URL を JDBC に */
class DatabaseUrlTest {

    @Test
    void supabaseDirect() {
        DatabaseUrl d = DatabaseUrl.parse("postgresql://postgres:p%40ss+w@db.abc.supabase.co:5432/postgres?sslmode=require");
        assertEquals("jdbc:postgresql://db.abc.supabase.co:5432/postgres?sslmode=require&stringtype=unspecified", d.jdbcUrl());
        assertEquals("postgres", d.user());
        assertEquals("p@ss+w", d.password());
        assertTrue(!d.toString().contains("p@ss"), "비밀번호가 화면에 찍히면 안 된다 / パスワードを表示してはいけない");
    }

    @Test
    void poolerNeedsNoPreparedStatements() {
        DatabaseUrl d = DatabaseUrl.parse("\"postgresql://postgres.abc:pw@aws-0-ap.pooler.supabase.com:6543/postgres\"");
        assertEquals("jdbc:postgresql://aws-0-ap.pooler.supabase.com:6543/postgres?stringtype=unspecified&prepareThreshold=0",
            d.jdbcUrl());
        assertEquals("postgres.abc", d.user());
    }

    @Test
    void rejectsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> DatabaseUrl.parse(" "));
        assertThrows(IllegalArgumentException.class, () -> DatabaseUrl.parse("mysql://x"));
    }
}
