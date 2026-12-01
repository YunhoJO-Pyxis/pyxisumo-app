package com.pyxisumo.app.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;

/** 서버 모드에서만 정해진 시각 실행을 켠다 / サーバーモードでのみ定時実行を有効にする */
@Configuration
@Profile("server")
@EnableScheduling
public class SchedulingConfig {
}
