package com.pyxisumo.app.client.sumoapi;

import java.util.List;

/**
 * 논리 필드(예: rikishi_id)를 실제 응답에서 찾지 못했다. 실제로 온 키를 함께 보여 준다
 * — 고칠 곳(Fields.ALIASES)이 한 군데로 모인다.
 * <br>論理フィールド（例: rikishi_id）を実際のレスポンスで見つけられなかった。実際に来たキーも表示する
 * — 直す場所（Fields.ALIASES）が一か所にまとまる。
 */
public class FieldResolveException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public FieldResolveException(String logical, List<String> observed, List<String> tried) {
        super("'" + logical + "' 을(를) 응답에서 찾지 못했습니다.\n"
            + "  시도한 키 / 試したキー : " + tried + "\n"
            + "  실제 키   / 実際のキー : " + observed.stream().sorted().toList() + "\n"
            + "  → Fields.ALIASES 의 '" + logical + "' 에 실제 키를 추가하세요 / 実際のキーを追加してください");
    }
}
