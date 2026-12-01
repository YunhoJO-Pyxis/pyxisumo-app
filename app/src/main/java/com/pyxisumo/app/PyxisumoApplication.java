package com.pyxisumo.app;

import com.pyxisumo.app.config.EnvFile;
import java.nio.file.Path;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * PyxiSUMO Java 판의 시작점.
 * <br>PyxiSUMO Java 版のエントリーポイント。
 *
 * <pre>
 * 두 가지로 실행된다 / 2 通りで実行される:
 *   batch  (기본 / 既定)  명령 하나를 실행하고 끝난다 — 지금의 GitHub Actions, .bat 파일
 *                        コマンドを一つ実行して終わる — 今の GitHub Actions、.bat ファイル
 *     java -jar pyxisumo.jar ingest-live --basho 202611 --days 13-14
 *   server              계속 켜져 있으며 정해진 시각에 스스로 실행 + REST API — 나중의 미니 PC
 *                        起動し続け、決まった時刻に自ら実行＋REST API — 将来のミニ PC
 *     java -jar pyxisumo.jar --spring.profiles.active=server
 * </pre>
 */
@SpringBootApplication
public class PyxisumoApplication {

    public static void main(String[] args) {
        // 파이썬판의 .env(DATABASE_URL)를 먼저 읽는다 / Python 版の .env を先に読む
        Path env = EnvFile.load();
        if (env != null) System.out.println("[설정 / 設定] " + env.toAbsolutePath() + " 를 읽었습니다");

        ConfigurableApplicationContext ctx = SpringApplication.run(PyxisumoApplication.class, args);
        // batch 는 명령이 끝나면 종료 코드를 남기고 끝낸다 (실패 = 1)
        // batch はコマンドが終わったら終了コードを返して終える（失敗 = 1）
        if (!ctx.getEnvironment().matchesProfiles("server")) {
            System.exit(SpringApplication.exit(ctx));
        }
    }
}
