package com.pyxisumo.app.service.ingest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.fasterxml.jackson.databind.node.DoubleNode;
import com.fasterxml.jackson.databind.node.LongNode;
import com.fasterxml.jackson.databind.node.TextNode;
import org.junit.jupiter.api.Test;

/** 값 바꾸기의 경계 동작 / 値の変換の境界動作 */
class ValuesTest {

    @Test
    void dateWithTimeIsReadInJst() {
        // UTC 9/12 15:00 = 일본 9/13 0:00 — 앞 10글자만 자르면 하루 이르게 된다 / 先頭10文字だと一日早くなる
        assertEquals("2026-09-13", Values.asDate(TextNode.valueOf("2026-09-12T15:00:00Z")));
        assertEquals("2026-09-13", Values.asDate(TextNode.valueOf("2026-09-13")));
        assertEquals("2001-01-01", Values.asDate(TextNode.valueOf("2001-01-01T10:00:00")));
        assertNull(Values.asDate(TextNode.valueOf("")));
    }

    @Test
    void zeroIdMeansNone() {
        assertNull(Values.asId(LongNode.valueOf(0)));
        assertEquals(Long.valueOf(8850), Values.asId(LongNode.valueOf(8850)));
        assertNull(Values.asInt(DoubleNode.valueOf(3.0), null));      // 파이썬 int("3.0") 은 오류 / Python では失敗
        assertEquals(Long.valueOf(3), Values.asInt(TextNode.valueOf(" 3 "), null));
    }

    @Test
    void bashoIdAndTitle() {
        assertEquals("202305", Values.asBashoId(TextNode.valueOf("2023.05")));
        assertEquals("Okuri Hikiotoshi", Values.title("okuri hikiotoshi"));
        // 파이썬판과 같게 'Ō' 는 'o' + 장음 기호로 갈라져 'o-shima' 가 된다 (이미 DB 에 이 이름으로 들어 있다)
        // Python 版と同じく 'Ō' は 'o' と長音記号に分かれて 'o-shima' になる（既に DB にこの名前で入っている）
        assertEquals("o-shima-beya", Values.slugify("Ōshima Beya"));
        assertEquals("unknown", Values.slugify(""));
    }
}
