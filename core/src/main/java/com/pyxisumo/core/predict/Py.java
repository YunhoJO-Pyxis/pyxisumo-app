package com.pyxisumo.core.predict;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * 파이썬판과 계산 결과를 한 자리까지 맞추기 위한 작은 도구들.
 * <br>Python 版と計算結果を一桁まで合わせるための小さな道具。
 *
 * <ul>
 *   <li>round — 파이썬 round(x, n) 은 double 의 정확한 값을 '짝수 쪽 반올림' 한다
 *       <br>Python の round(x, n) は double の正確な値を「偶数丸め」する</li>
 *   <li>median — 짝수 개면 가운데 두 값의 평균 (statistics.median)
 *       <br>偶数個なら中央二つの平均</li>
 *   <li>cmp — 파이썬의 float 비교 (-0.0 과 0.0 을 같게 본다. Double.compare 는 다르게 본다)
 *       <br>Python の float 比較（-0.0 と 0.0 を同じとみなす）</li>
 * </ul>
 */
final class Py {

    private Py() {}

    /** 파이썬 round(x, n) / Python の round(x, n) */
    static double round(double x, int n) {
        return new BigDecimal(x).setScale(n, RoundingMode.HALF_EVEN).doubleValue();
    }

    /** 파이썬 statistics.median / Python の statistics.median */
    static double median(List<Double> values) {
        List<Double> s = new ArrayList<>(values);
        s.sort(Py::cmp);
        int n = s.size();
        int i = n / 2;
        if (n % 2 == 1) return s.get(i);
        return (s.get(i - 1) + s.get(i)) / 2;
    }

    /** 파이썬의 a < b, a > b 와 같은 비교 / Python の大小比較と同じ */
    static int cmp(double a, double b) {
        return a < b ? -1 : a > b ? 1 : 0;
    }

    /** bisect.bisect_left — 정렬된 배열에서 v 보다 작은 값의 개수 / 整列済み配列で v より小さい値の個数 */
    static int bisectLeft(int[] sorted, int v) {
        int lo = 0, hi = sorted.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (sorted[mid] < v) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    /**
     * 가중 단조 증가 맞춤 (pool-adjacent-violators). '더 많이 이기면 덜 올라간다' 같은
     * 표본 부족의 역전을 이웃과 평균 내어 없앤다.
     * <br>重み付き単調増加フィット（PAV）。「多く勝つと上がりが少ない」のような標本不足の逆転を隣と平均して消す。
     *
     * <p>파이썬 원본: pyxisumo/history.py 의 _isotonic (계산 순서까지 같게)
     */
    static List<Double> isotonic(List<Double> ys, List<Double> ws) {
        List<double[]> blocks = new ArrayList<>();          // [합, 무게, 개수] / [和, 重み, 個数]
        for (int k = 0; k < ys.size(); k++) {
            double y = ys.get(k), w = ws.get(k);
            blocks.add(new double[]{y * w, w, 1});
            while (blocks.size() > 1) {
                double[] a = blocks.get(blocks.size() - 2), b = blocks.get(blocks.size() - 1);
                if (!(a[0] / a[1] > b[0] / b[1])) break;
                blocks.remove(blocks.size() - 1);
                a[0] += b[0];
                a[1] += b[1];
                a[2] += b[2];
            }
        }
        List<Double> out = new ArrayList<>();
        for (double[] b : blocks) {
            double v = b[0] / b[1];
            for (int c = 0; c < (int) b[2]; c++) out.add(v);
        }
        return out;
    }
}
