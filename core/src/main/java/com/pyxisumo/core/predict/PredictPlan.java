package com.pyxisumo.core.predict;

/**
 * 예상 반즈케를 <b>지금</b> 만들지 판단하는 순서 (센슈라쿠 저녁 · 다음 날 아침).
 * <br>予想番付を「いつ」作るかの判断順序（千秋楽の夜・翌朝）。
 * 파이썬 원본: tools/predict_plan.py 의 plan_evening · plan_morning
 *
 * <p>DB 에서 숫자를 세는 부분(조회문)은 파이썬 쪽 그대로이고, 여기서는 그 숫자를 받아
 * '만든다 / 기다린다' 를 정하는 순서만 옮겼다. 예측은 대회 하나에 <b>한 번만</b> 만든다.
 *
 * <pre>
 *  저녁 (센슈라쿠, 장중 갱신이 돌 때마다)
 *    1. 이미 만들었다                       → 안 만든다
 *    2. 마지막 날 관취 대전이 덜 끝났다        → 기다린다
 *    3. 관취 성적(15판)이 덜 들어왔다          → 기다린다
 *    4. 마쿠우치 우승자가 아직 없다            → 기다린다
 *    5. 마쿠시타~조노구치 성적(7판)이 덜 들어온 사람이 LOWER_SLACK 명보다 많다 → 기다린다
 *    6. 그 밖                              → 만든다
 *  아침 (매일 07:00 — 저녁에 놓쳤을 때의 안전망)
 *    · 하위 단이 덜 됐으면 하루 더 기다리되, 끝나고 이틀째 아침에는 그래도 만든다
 * </pre>
 * LOWER_SLACK: 실제 자료(2025~2026)를 보면 대회가 끝나고도 하위 단 0~2명은 7판이 안 된 채
 * 남는다 (대회 중 은퇴 등). 그래서 5명까지는 봐준다.
 */
public final class PredictPlan {

    public static final int LOWER_SLACK = 5;

    public record Decision(String action, String why) {}

    public static Decision evening(boolean already, int lastDayBouts, int lastDayDecided,
                                   int sekitoriBehind, boolean hasYusho, int lowerBehind) {
        if (already) return new Decision("none", "이미 있습니다");
        if (lastDayBouts == 0) return new Decision("none", "마지막 날 대진이 아직 없습니다");
        if (lastDayDecided < lastDayBouts)
            return new Decision("none", "마지막 날 " + lastDayBouts + "판 중 " + lastDayDecided + "판 끝남");
        if (sekitoriBehind > 0) return new Decision("none", "성적이 덜 들어온 관취 " + sekitoriBehind + "명");
        if (!hasYusho) return new Decision("none", "마쿠우치 우승자가 아직 없습니다");
        if (lowerBehind > LOWER_SLACK)
            return new Decision("none", "마쿠시타~조노구치 성적이 덜 들어온 선수 " + lowerBehind + "명");
        return new Decision("predict", "다 들어왔습니다 — 지금 만듭니다");
    }

    /** 아침: 끝난 대회가 있고 아직 예측이 없을 때 (발표일 · 다음 반즈케 확인은 생략) */
    public static Decision morning(boolean already, int lowerBehind, int daysSinceEnd) {
        if (already) return new Decision("none", "이미 있습니다");
        if (lowerBehind > LOWER_SLACK && daysSinceEnd < 2)
            return new Decision("none", "하위 단 " + lowerBehind + "명 미완 — 내일 아침 다시 봅니다");
        return new Decision("predict", "지금 만듭니다");
    }
}
