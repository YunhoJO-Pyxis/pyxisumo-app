/**
 * pyxisumo-cron — Cloudflare Worker (예약 실행 / 定期実行)
 *
 * GitHub 의 자체 예약(schedule)은 바쁜 시간에 늦어지거나 빠진다. 그래서 Cloudflare 가 정확한 시각에
 * GitHub Actions 의 '자동 갱신' 을 대신 부른다 (workflow_dispatch).
 * GitHub の schedule は混雑時に遅れたり抜けたりする。そこで Cloudflare が正確な時刻に代わりに呼ぶ。
 *
 *   예약 / Cron triggers (Cloudflare 대시보드 → Workers → pyxisumo-cron → Settings)
 *     *\/10 * * * *   10분마다 → mode=tick
 *     40 20 * * *     매일 20:40 UTC = 05:40 JST/KST → mode=daily
 *   비밀값 / Secret:  GH_TOKEN — GitHub fine-grained token (pyxisumo-app 의 Actions: Read and write 만)
 *
 * 이 파일은 기록용이다. 실제 코드는 Cloudflare 대시보드의 편집기에 한 줄로 들어가 있다 (2026-12-05).
 * このファイルは記録用。実際のコードは Cloudflare ダッシュボードのエディタに一行で入っている。
 */
export default {
  async scheduled(e, env, ctx) {
    const mode = e.cron === "40 20 * * *" ? "daily" : "tick";
    const r = await fetch("https://api.github.com/repos/YunhoJO-Pyxis/pyxisumo-app/actions/workflows/auto.yml/dispatches", {
      method: "POST",
      headers: {
        "Authorization": "Bearer " + env.GH_TOKEN,
        "Accept": "application/vnd.github+json",
        "User-Agent": "pyxisumo-cron",
        "X-GitHub-Api-Version": "2022-11-28",
      },
      body: JSON.stringify({ ref: "main", inputs: { mode: mode, force: "false" } }),
    });
    if (!r.ok) throw new Error("GitHub " + r.status + ": " + (await r.text()));
    console.log("dispatched " + mode);
  },
  async fetch() {
    return new Response("pyxisumo cron: 10분마다 GitHub Actions 자동 갱신을 부른다");
  },
};
