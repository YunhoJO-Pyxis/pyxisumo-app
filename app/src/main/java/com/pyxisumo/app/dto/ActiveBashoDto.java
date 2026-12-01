package com.pyxisumo.app.dto;

/**
 * 지금 열리는 대회와 며칠째인지.
 * <br>開催中の場所と何日目か。
 *
 * @param id  대회 번호 (YYYYMM) / 場所番号
 * @param day 며칠째 1~15 (초일 전날은 1 로 친다) / 何日目 1〜15（初日の前日は 1 とみなす）
 */
public record ActiveBashoDto(String id, int day) {
}
