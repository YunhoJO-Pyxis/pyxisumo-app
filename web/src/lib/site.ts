/**
 * 사이트 전체가 함께 쓰는 값 — 파이썬판 build_site() 의 앞부분과 SITE_OPTS.
 * サイト全体で共有する値 — Python 版 build_site() の前半と SITE_OPTS。
 *
 * 한 번 계산하면 기억해 둔다 (빌드 한 번 동안 자료는 바뀌지 않는다).
 * 一度計算したら覚えておく（ビルド中にデータは変わらない）。
 */
import { Api, type BashoSummaryDto } from "./api";
import { readManifest } from "./db";
import { bashoLabel, defaultVenue } from "./format";
import { isCore, t, type Lang } from "./i18n";
import { href } from "./paths";
import { i } from "./util";

let bashoCache: BashoSummaryDto[] | null = null;

/**
 * 대회 목록 (최신순). 개최지가 비면 달로 채우고, 센슈라쿠가 다 끝났으면 '종료' 로 본다.
 * 場所一覧（新しい順）。開催地が空なら月で埋め、千秋楽が全部終わっていれば「終了」とみなす。
 */
export function bashoList(): BashoSummaryDto[] {
  if (bashoCache) return bashoCache;
  const rows = Api.findBashoList();
  if (!rows.length) {
    throw new Error("반즈케가 들어 있는 대회가 없습니다 / 番付が入っている場所がありません");
  }
  bashoCache = rows.map((r) => {
    const b = { ...r };
    if (!String(b.venue ?? "").trim()) b.venue = defaultVenue(b.id);
    if (b.status === "ongoing") {
      // 센슈라쿠 관취 대전이 모두 끝났으면 '종료' / 千秋楽の関取の取組が全部終われば「終了」
      const done = Api.findLastDayDone(String(b.id));
      if (done && i(done.n) > 0 && i(done.n) === i(done.decided)) b.status = "finished";
    }
    return b;
  });
  return bashoCache;
}

/** 지금 대회 / 現在の場所 */
export function currentBasho(): BashoSummaryDto {
  return bashoList()[0];
}

let hasPage: Set<string> | null = null;
/** 선수 페이지가 있는 id (마쿠시타까지 반즈케에 오른 적 있는 사람) / 力士ページがある id */
export function hasPageSet(): Set<string> {
  if (!hasPage) hasPage = new Set(Api.findIdsWithPage().map((r) => String(r.id)));
  return hasPage;
}

let extraPage: Set<string> | null = null;
/**
 * 그 언어에 선수 페이지가 있는 id.
 * その言語に力士ページがある id。
 *   기본 세 언어: 위와 같다 / 基本三言語: 上と同じ
 *   더한 언어: 세키토리(쥬료 이상)를 지낸 선수만 — Cloudflare Pages 무료판의 파일 수 한도(2만 개) 안에 두려고
 *   追加言語: 関取（十両以上）経験者のみ — Cloudflare Pages 無料版のファイル数上限（2万）に収めるため
 */
export function hasPageIn(lg: Lang): Set<string> {
  if (isCore(lg)) return hasPageSet();
  if (!extraPage) {
    const all = hasPageSet();
    extraPage = new Set(Api.findProfiles()
      .filter((p) => p.bestDivision === "Makuuchi" || p.bestDivision === "Juryo")
      .map((p) => String(p.id)).filter((id) => all.has(id)));
  }
  return extraPage;
}

/**
 * 선수 페이지 주소 — 그 언어에 없으면 영어 페이지로, 아예 없으면 null.
 * 力士ページのアドレス — その言語になければ英語ページへ、まったくなければ null。
 */
export function rikishiHref(lg: Lang, id: unknown): string | null {
  const rid = String(id);
  if (hasPageIn(lg).has(rid)) return href(lg, `rikishi/${rid}`);
  if (hasPageSet().has(rid)) return href("en", `rikishi/${rid}`);
  return null;
}

/** 생성 시각 — Java 가 자료를 내보낸 시각 / 生成時刻 — Java がデータを書き出した時刻 */
export function genTime(): string {
  return readManifest().gen_time;
}

/** '생성 2026-09-27 18:10 JST' */
export function genLine(lg: Lang): string {
  return t("생성 {when}", lg, { when: genTime() });
}

/** 예측 대상 대회 (없으면 '') / 予想の対象場所（なければ ''） */
export function yosouTarget(): string {
  const run = Api.findLatest();
  return run && run.targetBashoId ? String(run.targetBashoId) : "";
}

/** 탭 이름 '2026년 9월 바쇼' / タブ名 */
export function liveLabel(lg: Lang): string {
  return t("{when} 바쇼", lg, { when: bashoLabel(currentBasho().id, lg) });
}

/** 탭 이름 '반즈케 예측 (2026년 11월 바쇼)' / タブ名 */
export function yosouLabel(lg: Lang): string {
  const tg = yosouTarget();
  return tg ? t("반즈케 예측 ({basho})", lg, { basho: t("{when} 바쇼", lg, { when: bashoLabel(tg, lg) }) }) : t("반즈케 예측", lg);
}

/**
 * 공개 도메인 (예: pyxisumo.win) — 빌드할 때 PYXISUMO_DOMAIN 으로 정한다. 없으면 ''.
 * 있으면 검색엔진용 정보(canonical·hreflang·sitemap.xml)를 만든다 (scripts/finalize.mjs).
 * 公開ドメイン — ビルド時に PYXISUMO_DOMAIN で指定。あれば検索エンジン用の情報を作る。
 */
export function siteDomain(): string {
  const d = String(process.env.PYXISUMO_DOMAIN || "").trim().toLowerCase()
    .replace(/^https?:\/\//, "").replace(/\/+$/, "");
  return /^(?=.{4,253}$)([a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\.)+[a-z]{2,63}$/.test(d) ? d : "";
}

/**
 * AdSense 게시자 번호 'ca-pub-…' (PYXISUMO_ADSENSE_PUB). 형식이 틀리면 ''.
 * AdSense のサイト運営者 ID（PYXISUMO_ADSENSE_PUB）。形式が違えば ''。
 */
export function adsenseClient(): string {
  const pub = String(process.env.PYXISUMO_ADSENSE_PUB || "").trim().toLowerCase().replace(/^ca-/, "");
  return /^pub-\d{10,20}$/.test(pub) ? `ca-${pub}` : "";
}

/**
 * 네이버 서치어드바이저 소유 확인 값 (PYXISUMO_NAVER_VERIFY) — <meta name="naver-site-verification" content="이 값">. 형식이 틀리면 ''.
 * NAVER サーチアドバイザーの所有確認の値。形式が違えば ''。
 */
export function naverVerify(): string {
  const v = String(process.env.PYXISUMO_NAVER_VERIFY || "").trim();
  return /^[A-Za-z0-9_-]{10,100}$/.test(v) ? v : "";
}

/**
 * 방문 통계(Cloudflare Web Analytics, 쿠키 없음)를 쓰는가 — PYXISUMO_ANALYTICS=cloudflare.
 * 개인정보 처리방침의 외부 송신 목록과 '접속 기록과 분석' 문장이 이 값을 따른다. 보안 설정은 scripts/finalize.mjs.
 * 訪問統計（Cloudflare Web Analytics、Cookie なし）を使うか。プライバシーポリシーの外部送信の一覧と文がこの値に従う。
 */
export function webAnalytics(): boolean {
  return String(process.env.PYXISUMO_ANALYTICS || "").trim().toLowerCase() === "cloudflare";
}

/**
 * 광고 단위 번호 (AdSense 화면에서 만든 '디스플레이 광고' 의 data-ad-slot 숫자). 없으면 '' — 그때는 자동 광고만.
 * 広告ユニット番号（AdSense で作った「ディスプレイ広告」の data-ad-slot の数字）。なければ '' — 自動広告のみ。
 *   PYXISUMO_ADSENSE_SLOT_TOP · PYXISUMO_ADSENSE_SLOT_BOTTOM
 */
export function adsenseSlot(slot: "top" | "bottom"): string {
  const v = String(process.env[`PYXISUMO_ADSENSE_SLOT_${slot.toUpperCase()}`] || "").trim();
  return /^\d{5,20}$/.test(v) ? v : "";
}

/**
 * 광고 방식 — 빌드할 때 PYXISUMO_ADS 로 정한다.
 * 広告のモード — ビルド時に PYXISUMO_ADS で決める。
 *   off          광고 없음 (기본) / 広告なし（既定）
 *   placeholder  자리만 점선 상자로 (위치 확인용) / 枠だけ点線で（位置確認用）
 *   adsense      진짜 AdSense — PYXISUMO_ADSENSE_PUB 가 있어야 켜진다 / 本物の AdSense — PUB が必要
 */
export function adsMode(): "off" | "placeholder" | "adsense" {
  const v = String(process.env.PYXISUMO_ADS || "").trim().toLowerCase();
  if (v === "adsense") return adsenseClient() ? "adsense" : "off";
  return v === "placeholder" ? "placeholder" : "off";
}

/**
 * 문의처 — 메일 주소 또는 https:// 로 시작하는 문의 양식 주소 (PYXISUMO_CONTACT). 없으면 ''.
 * 問い合わせ先 — メールアドレスまたは https:// の問い合わせフォーム（PYXISUMO_CONTACT）。なければ ''。
 */
export function contact(): { kind: "mail" | "url"; value: string } | null {
  const v = String(process.env.PYXISUMO_CONTACT || "").trim();
  if (/^[^\s@<>"]+@[^\s@<>"]+\.[a-z]{2,}$/i.test(v)) return { kind: "mail", value: v };
  if (/^https:\/\/[^\s<>"]+$/i.test(v)) return { kind: "url", value: v };
  return null;
}
