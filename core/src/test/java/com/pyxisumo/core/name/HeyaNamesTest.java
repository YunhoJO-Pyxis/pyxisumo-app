package com.pyxisumo.core.name;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

/** 헤야 한자 표 — 파이썬 heya_names.py 의 결과와 맞춘다 / Python heya_names.py の結果と照合する */
class HeyaNamesTest {

    @Test
    void japaneseFor() {
        assertEquals(55, HeyaNames.HEYA_JA.size());
        assertEquals("伊勢ヶ濱", HeyaNames.japaneseFor("Isegahama"));
        assertEquals("伊勢ヶ濱", HeyaNames.japaneseFor("isegahama-beya"));
        assertEquals("二所ノ関", HeyaNames.japaneseFor("Nishonoseki Beya"));
        assertEquals("大嶽", HeyaNames.japaneseFor("Otake"));
        assertEquals("出羽海", HeyaNames.japaneseFor("Dewanoumi"));
        assertNull(HeyaNames.japaneseFor("Unknownbeya"));
        assertNull(HeyaNames.japaneseFor(""));
    }

    @Test
    void romajiForJa() {
        assertEquals("otake", HeyaNames.romajiForJa("大嶽"));
        assertEquals("isegahama", HeyaNames.romajiForJa("伊勢ヶ濱"));
        assertEquals("arashio", HeyaNames.romajiForJa("荒汐 "));
        assertNull(HeyaNames.romajiForJa("不明"));
    }
}
