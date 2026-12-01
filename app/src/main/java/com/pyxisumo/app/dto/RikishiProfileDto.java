package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.RikishiProfileRow;

/**
 * 선수 프로필 (최고 지위·통산 성적 포함).
 * <br>力士プロフィール（最高位・通算成績付き）。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param id 번호 / 番号
 * @param name 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語）
 * @param nameJa 일본어 이름 / 日本語名
 * @param nameEn 영어(로마자) 이름 / 英語（ローマ字）名
 * @param nameKana 가나 읽기 / かな読み
 * @param heya 헤야 이름 (한국어 → …) / 部屋名（韓国語 → …）
 * @param heyaJa 헤야 일본어 이름 / 部屋の日本語名
 * @param heyaEn 헤야 영어 이름 / 部屋の英語名
 * @param heyaSlug 헤야 주소용 이름 / 部屋の URL 用の名前
 * @param shusshin 출신지 / 出身地
 * @param heightCm 키 cm / 身長 cm
 * @param weightKg 몸무게 kg / 体重 kg
 * @param birthDate 생년월일 / 生年月日
 * @param debutBasho 첫 대회 / 初土俵の場所
 * @param retiredBasho 은퇴 대회 / 引退の場所
 * @param careerBasho 반즈케에 오른 대회 수 / 番付に載った場所数
 * @param bestRankValue 최고 지위 서열 숫자 / 最高位の序列の数値
 * @param bestRankLabel 최고 지위 원문 / 最高位の原文
 * @param bestKind 최고 지위 / 最高位
 * @param bestNum 최고 지위 매수 / 最高位の枚数
 * @param bestSide 최고 지위 동서 / 最高位の東西
 * @param bestDivision 최고 지위의 단 / 最高位の段
 * @param totalWins 통산 승 / 通算の勝ち
 * @param totalLosses 통산 패 / 通算の負け
 * @param totalAbsences 통산 휴 / 通算の休み
 * @param lastBasho 가장 최근 대회 / 最新の場所
 */
public record RikishiProfileDto(
        Long id,
        String name,
        String nameJa,
        String nameEn,
        String nameKana,
        String heya,
        String heyaJa,
        String heyaEn,
        String heyaSlug,
        String shusshin,
        String heightCm,
        String weightKg,
        String birthDate,
        String debutBasho,
        String retiredBasho,
        Long careerBasho,
        Integer bestRankValue,
        String bestRankLabel,
        String bestKind,
        Integer bestNum,
        String bestSide,
        String bestDivision,
        Long totalWins,
        Long totalLosses,
        Long totalAbsences,
        String lastBasho) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static RikishiProfileDto from(RikishiProfileRow r) {
        return new RikishiProfileDto(
            r.getId(),
            r.getName(),
            r.getNameJa(),
            r.getNameEn(),
            r.getNameKana(),
            r.getHeya(),
            r.getHeyaJa(),
            r.getHeyaEn(),
            r.getHeyaSlug(),
            r.getShusshin(),
            r.getHeightCm(),
            r.getWeightKg(),
            r.getBirthDate(),
            r.getDebutBasho(),
            r.getRetiredBasho(),
            r.getCareerBasho(),
            r.getBestRankValue(),
            r.getBestRankLabel(),
            r.getBestKind(),
            DtoValues.toInteger(r.getBestNum()),
            r.getBestSide(),
            r.getBestDivision(),
            r.getTotalWins(),
            r.getTotalLosses(),
            r.getTotalAbsences(),
            r.getLastBasho());
    }
}
