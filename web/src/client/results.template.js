/* 오늘의 대전 — '최신 결과 받기' 단추.

   **누를 때만** 돈다. 타이머도 자동 새로고침도 없다 (tests/check_site.py 가 지킨다).
   누르면 Sumo-API 에서 이 화면에 있는 날·단의 대진표를 읽어, 아직 '예정' 인
   대전 중 결과가 나온 것만 그 자리에서 승·패·결정수로 바꾼다. 페이지를 다시
   불러오지 않으므로 보던 자리가 움직이지 않는다.

   화면의 대전 줄은 사이트를 만들 때 API 번호를 달아 두었다:
     data-div  단 (Makuuchi / Juryo)    data-ea / data-wa  동·서 선수의 API 번호
     data-ew / data-ww  두 사람의 역대 전적 (동 기준) — 한 판 끝나면 하나 더한다
   글자는 textContent 로만 넣는다 (API 가 준 문자열을 HTML 로 해석하지 않는다). */
(function () {
  'use strict';
  var bar = document.querySelector('.tb-refresh');
  if (!bar) return;
  var btn = bar.querySelector('.tb-refresh-btn');
  var msg = bar.querySelector('.tb-refresh-msg');
  var basho = bar.getAttribute('data-basho');
  var api = bar.getAttribute('data-api');
  var kim = {};
  try { kim = JSON.parse(document.getElementById('kim-data').textContent) || {}; } catch (e) { kim = {}; }
  var T_WIN = __TXT_WIN__, T_LOSE = __TXT_LOSE__, T_FUSEN = __TXT_FUSEN__;
  var T_LOADING = __TXT_LOADING__, T_FAIL = __TXT_FAIL__;
  var T_NEW = __TXT_NEW__, T_NONE = __TXT_NONE__, T_ALL = __TXT_ALL__, T_REC = __TXT_REC__;
  var T_DONE_SOME = __TXT_DONE_SOME__, T_DONE_ALL = __TXT_DONE_ALL__;

  function pendingRows(box) {
    return [].slice.call(box.querySelectorAll('.tb-row[data-ea]')).filter(function (r) {
      return !!r.querySelector('.bt-pending');
    });
  }

  function mark(row, winKey, how, fusen) {
    ['e', 'w'].forEach(function (k) {
      var side = row.querySelector('.tb-side.' + k);
      if (!side) return;
      var top = side.querySelector('.tb-top');
      var old = top && top.querySelector('.bt-win, .bt-lose');
      if (old) old.parentNode.removeChild(old);
      var s = document.createElement('span');
      s.className = k === winKey ? 'bt-win' : 'bt-lose';
      s.textContent = k === winKey ? T_WIN : T_LOSE;
      if (top) top.appendChild(s);
      if (k === winKey) side.classList.add('is-win');
    });
    var pend = row.querySelector('.bt-pending');
    if (pend) {
      var m = document.createElement('span');
      m.className = 'tb-kim';
      m.textContent = fusen ? T_FUSEN : how;
      pend.parentNode.replaceChild(m, pend);
    }
    // 역대 전적에 이번 판을 더한다 (부전은 기록에 들어가므로 같이 센다)
    var ew = parseInt(row.getAttribute('data-ew'), 10) || 0;
    var ww = parseInt(row.getAttribute('data-ww'), 10) || 0;
    if (winKey === 'e') ew++; else ww++;
    var rec = row.querySelector('.tb-rec a') || row.querySelector('.tb-rec');
    if (rec) rec.textContent = T_REC.replace('{a}', ew).replace('{b}', ww);
    row.classList.add('is-fresh');
    row.removeAttribute('data-ea');
  }

  function apply(day, list) {
    var box = document.querySelector('.tb-day[data-day="' + day + '"]');
    if (!box) return 0;
    var n = 0;
    (list || []).forEach(function (b) {
      var e = String(b.eastId), w = String(b.westId), win = String(b.winnerId || '');
      if (!win || win === '0' || (win !== e && win !== w)) return;
      var raw = String(b.kimarite || '').toLowerCase();
      var fusen = raw.indexOf('fusen') === 0;
      var how = kim[raw] || raw;
      // 같은 대전이 '주목할 대전' 칸에도 한 번 더 있다 — 줄은 둘 다 바꾸고 경기는 한 번만 센다
      var hit = false;
      pendingRows(box).forEach(function (row) {
        var ea = row.getAttribute('data-ea'), wa = row.getAttribute('data-wa');
        if (ea === e && wa === w) { mark(row, win === e ? 'e' : 'w', how, fusen); hit = true; }
        else if (ea === w && wa === e) { mark(row, win === w ? 'e' : 'w', how, fusen); hit = true; }
      });
      if (hit) n++;
    });
    if (n) recount(box);
    return n;
  }

  // 날 제목 옆의 '12경기 중 6경기 끝남' 도 맞춰 둔다 ('주목할 대전' 칸은 세지 않는다)
  function recount(box) {
    var cnt = box.querySelector('h2 .tb-count');
    if (!cnt) return;
    var rows = box.querySelectorAll('.tb-list:not(.tb-feat) .tb-row');
    var left = box.querySelectorAll('.tb-list:not(.tb-feat) .tb-row .bt-pending').length;
    var done = rows.length - left;
    cnt.textContent = (left === 0 ? T_DONE_ALL : T_DONE_SOME)
      .replace('{n}', rows.length).replace('{done}', done);
  }

  btn.addEventListener('click', function () {
    var jobs = [];
    [].slice.call(document.querySelectorAll('.tb-day[data-day]')).forEach(function (box) {
      var day = box.getAttribute('data-day');
      var divs = {};
      pendingRows(box).forEach(function (r) { divs[r.getAttribute('data-div')] = true; });
      Object.keys(divs).forEach(function (dv) {
        var url = api + '/api/basho/' + encodeURIComponent(basho) + '/torikumi/' +
                  encodeURIComponent(dv) + '/' + encodeURIComponent(day);
        jobs.push(fetch(url, { cache: 'no-store' }).then(function (r) {
          if (!r.ok) throw new Error('HTTP ' + r.status);
          return r.json();
        }).then(function (j) { return apply(day, j && j.torikumi); }));
      });
    });
    var now = new Date();
    var hm = ('0' + now.getHours()).slice(-2) + ':' + ('0' + now.getMinutes()).slice(-2);
    if (!jobs.length) { msg.textContent = T_ALL.replace('{t}', hm); return; }
    btn.disabled = true;
    msg.textContent = T_LOADING;
    Promise.all(jobs).then(function (counts) {
      var n = counts.reduce(function (a, b) { return a + b; }, 0);
      var left = document.querySelectorAll('.tb-row[data-ea] .bt-pending').length;
      msg.textContent = (left === 0 ? T_ALL : n ? T_NEW : T_NONE)
        .replace('{t}', hm).replace('{n}', n);
    }).catch(function () {
      msg.textContent = T_FAIL;
    }).then(function () { btn.disabled = false; });
  });
})();
