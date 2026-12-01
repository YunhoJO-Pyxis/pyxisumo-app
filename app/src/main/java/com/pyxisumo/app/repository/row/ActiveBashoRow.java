package com.pyxisumo.app.repository.row;

/**
 * 지금 열리는 대회 — 번호와 며칠째인지 (BashoRepository.findActive).
 * <br>開催中の場所 — 番号と何日目か。
 */
public interface ActiveBashoRow {

    /** 대회 번호 (YYYYMM) / 場所番号 */
    String getId();

    /** 며칠째 (초일 전날이면 0) / 何日目（初日の前日なら 0） */
    Integer getDay();
}
