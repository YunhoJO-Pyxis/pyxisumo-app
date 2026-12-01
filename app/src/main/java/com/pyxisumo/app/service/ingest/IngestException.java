package com.pyxisumo.app.service.ingest;

/**
 * 수집 결과가 명백히 잘못됐을 때 (행은 받았는데 한 건도 해석하지 못함 = API 모양이 바뀜).
 * 조용히 넘어가면 빈 DB 를 정상으로 착각하므로 멈춘다.
 * <br>収集結果が明らかにおかしいとき（行は受け取ったが一件も解釈できない ＝ API の形が変わった）。
 * 黙って進むと空の DB を正常と誤解するので止める。
 */
public class IngestException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public IngestException(String message) {
        super(message);
    }
}
