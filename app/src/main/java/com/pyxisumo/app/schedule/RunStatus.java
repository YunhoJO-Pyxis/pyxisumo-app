package com.pyxisumo.app.schedule;

import java.time.ZonedDateTime;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.stereotype.Component;

/**
 * 서버 모드에서 마지막으로 무엇을 언제 했는지 (REST API /api/status 가 보여 준다).
 * <br>サーバーモードで最後に何をいつ行ったか（REST API /api/status が表示する）。
 */
@Component
public class RunStatus {

    /** 한 번의 실행 기록 / 一回の実行記録 */
    public record Run(String job, ZonedDateTime at, boolean ok, String note) {}

    private final AtomicReference<Run> last = new AtomicReference<>();
    private final AtomicReference<Run> lastError = new AtomicReference<>();

    public void ok(String job, String note) {
        last.set(new Run(job, ZonedDateTime.now(), true, note));
    }

    public void fail(String job, String note) {
        Run r = new Run(job, ZonedDateTime.now(), false, note);
        last.set(r);
        lastError.set(r);
    }

    public Run last() {
        return last.get();
    }

    public Run lastError() {
        return lastError.get();
    }
}
