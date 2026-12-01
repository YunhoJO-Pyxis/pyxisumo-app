/**
 * 스모 기초 지식 — DB 를 보지 않는 유일한 페이지. 내용은 src/content/guide.{ko,ja,en}.json.
 * 相撲の基礎知識 — DB を見ない唯一のページ。内容は src/content/guide.{ko,ja,en}.json。
 */
import { Fragment, type ReactNode } from "react";
import ko from "../../content/guide.ko.json";
import ja from "../../content/guide.ja.json";
import en from "../../content/guide.en.json";
import { isCore, t, trDeep, type CoreLang, type Lang } from "../../lib/i18n";
import { Page, type Meta } from "../Chrome";

type Guide = {
  SECTIONS: { id: string; title: string; blocks: [string, unknown][] }[];
  KIMARITE_GROUPS: [string, string, string, [string, string, string, string][]][];
  SOURCES: [string, string][];
};
const GUIDES: Record<CoreLang, Guide> = { ko: ko as unknown as Guide, ja: ja as unknown as Guide, en: en as unknown as Guide };

export function meta(lg: Lang): Meta {
  return {
    title: t("스모 기초 지식", lg),
    description: t("마쿠우치·쥬료·마에가시라 등 스모 반즈케를 읽는 데 필요한 기본 용어 정리", lg),
  };
}

function Block({ g, kind, data, k }: { g: Guide; kind: string; data: unknown; k: number }): ReactNode {
  if (kind === "p") return <p key={k}>{String(data)}</p>;
  if (kind === "note") return <div className="note" key={k}><p>{String(data)}</p></div>;
  if (kind === "table") {
    const d = data as { head: string[]; rows: string[][]; foot?: string };
    return (
      <Fragment key={k}>
        <div className="table-scroll"><table className="g-table">
          <thead><tr>{d.head.map((h, n) => <th key={n}>{h}</th>)}</tr></thead>
          <tbody>{d.rows.map((r, n) => <tr key={n}>{r.map((c, m) => <td key={m}>{c}</td>)}</tr>)}</tbody>
        </table></div>
        {d.foot ? <p className="g-foot">{d.foot}</p> : null}
      </Fragment>
    );
  }
  if (kind === "kimarite") {
    return (
      <Fragment key={k}>
        {g.KIMARITE_GROUPS.map(([gko, gja, why, items], n) => (
          <Fragment key={n}>
            <h3 className="km-h">{gko} <span>{gja}</span></h3>
            <p className="g-foot km-why">{why}</p>
            <div className="km-list">{items.map(([, kKo, kJa, desc], m) => (
              <div className="km" key={m}><div className="km-n">{kKo}<span className="km-ja">{kJa}</span></div>
                <div className="km-d">{desc}</div></div>
            ))}</div>
          </Fragment>
        ))}
      </Fragment>
    );
  }
  if (kind === "dl") {
    const items = data as [string, string, string][];
    return (
      <dl className="g-dl" key={k}>{items.map(([dko, dja, desc], n) => (
        <Fragment key={n}>
          <dt>{dko}{dja && dja !== "—" ? <span className="g-ja">{dja}</span> : null}</dt>
          <dd>{desc}</dd>
        </Fragment>
      ))}</dl>
    );
  }
  throw new Error(`알 수 없는 블록 종류 / 不明なブロック種別: ${kind}`);
}

export default function GuidePage({ lg }: { lg: Lang }) {
  // 더한 언어는 영어판을 번역 (로마자 용어·한자는 그대로) / 追加言語は英語版を翻訳（ローマ字の用語・漢字はそのまま）
  const g = isCore(lg) ? GUIDES[lg] : trDeep(lg, GUIDES.en);
  return (
    <Page lg={lg} path="guide" current="guide">
      <div className="page-head">
        <p className="eyebrow">{t("처음 보는 사람을 위한 안내", lg)}</p>
        <h1>{t("스모 기초 지식", lg)}</h1>
        <p className="sub">{t("마쿠우치·마에가시라·쥬료가 무엇인지, 이 사이트의 표를 읽는 데 필요한 만큼만 정리했습니다.", lg)}</p>
      </div>
      <main>
        <nav className="g-toc" aria-label={t("목차", lg)}>
          {g.SECTIONS.map((s) => <a className="chip" href={`#${s.id}`} key={s.id}>{s.title}</a>)}
        </nav>
        {g.SECTIONS.map((s) => (
          <section className="g-sec" id={s.id} key={s.id}>
            <h2>{s.title}</h2>
            {s.blocks.map(([kind, data], k) => Block({ g, kind, data, k }))}
          </section>
        ))}
        <section className="g-sec" id="sources">
          <h2>{t("출처", lg)}</h2>
          <p>{t("정원과 내규는 아래 자료를 확인하고 적었습니다. 정원은 바뀌는 일이 있으므로 본문에 '언제부터'를 함께 적어 두었습니다.", lg)}</p>
          <ul className="g-src">{g.SOURCES.map(([title, u], n) => (
            <li key={n}><a href={u} target="_blank" rel="noopener">{title}</a></li>
          ))}</ul>
        </section>
      </main>
    </Page>
  );
}
