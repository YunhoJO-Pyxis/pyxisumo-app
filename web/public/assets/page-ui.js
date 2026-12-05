/* 모든 페이지 공통의 작은 동작 / 全ページ共通の小さな動き
   1) 맨 위로 단추 — 화면 하나 이상 내려가면 오른쪽 아래에 나타나고, 누르면 맨 위로 올라간다.
      ページトップボタン — 1画面以上下がると右下に出て、押すと先頭へ戻る。
   2) 휴대폰에서 한 줄로 가로로 미는 메뉴 — 지금 페이지의 메뉴가 보이도록 처음에 그 자리로 민다.
      スマホで一行の横スクロールメニュー — 今のページのメニューが見える位置へ最初に動かす。
   타이머(setInterval/setTimeout)도 새로고침도 쓰지 않는다. 스크립트가 없어도 단추는 #top 링크로 동작한다.
   タイマーも再読み込みも使わない。スクリプトがなくてもボタンは #top へのリンクとして動く。 */
(function () {
  'use strict';
  var btn = document.getElementById('to-top');
  if (btn) {
    var shown = false;
    var update = function () {
      var want = (window.pageYOffset || document.documentElement.scrollTop) > window.innerHeight * 0.8;
      if (want !== shown) { shown = want; btn.classList.toggle('show', want); }
    };
    window.addEventListener('scroll', update, { passive: true });
    update();
    btn.addEventListener('click', function (e) {
      e.preventDefault();
      var calm = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
      try { window.scrollTo({ top: 0, behavior: calm ? 'auto' : 'smooth' }); } catch (err) { window.scrollTo(0, 0); }
      var head = document.getElementById('top');
      if (head) { head.setAttribute('tabindex', '-1'); head.focus({ preventScroll: true }); }
    });
  }

  var nav = document.querySelector('.site-nav');
  var cur = nav && nav.querySelector('[aria-current="page"]');
  if (nav && cur && nav.scrollWidth > nav.clientWidth) {
    nav.scrollLeft = Math.max(0, cur.offsetLeft - nav.offsetLeft - 24);
  }
})();

/* 3) 남은 날 (D-n) — 사이트는 하루 한 번만 새로 만들어지므로, 날짜 계산은 보는 사람의 브라우저에서 한다 (일본 시각 기준).
      残り日数 — サイトは一日一回しか作り直さないので、日付の計算は閲覧者のブラウザで行う（日本時間）。
      <span class="js-days" data-date="2027-01-10" data-fmt="D-{n}" data-today="오늘"></span> */
(function () {
  'use strict';
  var els = document.querySelectorAll('.js-days[data-date]');
  if (!els.length) return;
  var now = new Date(Date.now() + 9 * 3600 * 1000);   // 일본 시각 / 日本時間
  var today = Date.UTC(now.getUTCFullYear(), now.getUTCMonth(), now.getUTCDate());
  for (var k = 0; k < els.length; k++) {
    var el = els[k];
    var m = /^(\d{4})-(\d{2})-(\d{2})$/.exec(el.getAttribute('data-date') || '');
    if (!m) continue;
    var n = Math.round((Date.UTC(+m[1], +m[2] - 1, +m[3]) - today) / 86400000);
    if (n < 0) { el.hidden = true; continue; }
    el.textContent = n === 0 ? (el.getAttribute('data-today') || '') : (el.getAttribute('data-fmt') || '{n}').replace('{n}', String(n));
    el.hidden = false;
  }
})();
