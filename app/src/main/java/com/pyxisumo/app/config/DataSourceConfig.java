package com.pyxisumo.app.config;

import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * DB 접속 — DATABASE_URL(파이썬판과 같은 값)로 만든다.
 * <br>DB 接続 — DATABASE_URL（Python 版と同じ値）から作る。
 */
@Configuration
public class DataSourceConfig {

    private static final Logger log = LoggerFactory.getLogger(DataSourceConfig.class);

    @Bean
    public DataSource dataSource() {
        DatabaseUrl db = DatabaseUrl.parse(EnvFile.get("DATABASE_URL"));
        log.info("DB 접속 / DB 接続: {}", db);
        return DataSourceBuilder.create()
            .driverClassName("org.postgresql.Driver")
            .url(db.jdbcUrl())
            .username(db.user())
            .password(db.password())
            .build();
    }
}
