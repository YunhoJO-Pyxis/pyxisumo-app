package com.pyxisumo.app.client.sumoapi;

/**
 * Sumo-API 호출이 실패했을 때 (망 오류, 5xx 가 계속될 때 등).
 * <br>Sumo-API の呼び出しが失敗したとき（ネットワークエラー、5xx が続いたときなど）。
 */
public class SumoApiException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    /** HTTP 상태 코드 (망 오류면 0) / HTTP ステータスコード（ネットワークエラーなら 0） */
    public final int status;

    public SumoApiException(String message, int status, Throwable cause) {
        super(message, cause);
        this.status = status;
    }
}
