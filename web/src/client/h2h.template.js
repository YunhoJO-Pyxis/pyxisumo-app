/* 맞대결 — 선수 둘을 골라 역대 대전을 본다 (h2h.html).

   골라 쓰는 칸(콤보박스)
   ---------------------
   칸을 누르면 지금 반즈케 순서대로 이름이 펼쳐지고, 글자를 치면 이름
   **어디에든** 들어 있으면 남는다 (한국어·한자·로마자·가나 모두).
   '노사' 로 쳐도 오노사토가 나온다.

   목록 항목에 tabindex="-1" 을 주는 것이 요점이다. 휴대폰에서 항목을
   누르는 순간 입력칸의 포커스가 빠지는데, 그때 목록을 닫아 버리면 뒤따라
   오는 click 이 이미 사라진 항목에 떨어져 **아무것도 안 골라진다.** 흔히는
   setTimeout 으로 닫기를 미루지만, 이 사이트는 타이머를 쓰지 않는다
   (화면이 스스로 움직이지 않는다는 원칙 — tests/check_site.py 가 막는다).
   대신 항목이 포커스를 받을 수 있게 해 두면, 포커스가 **목록 안으로**
   옮겨 간 것을 보고 닫지 않을 수 있다.

   자료
   ----
   고를 수 있는 사람과 표기(지위·대회·결정수 이름)는 페이지 안에 있다.
   대전 기록은 누른 뒤에 선수 1 의 파일 하나만 받는다 (h2h/번호.json).
   전부를 페이지에 넣으면 수 MB 가 되어 첫 화면이 느려진다.

   이름은 외부 자료다. innerHTML 로 넣지 않고 textContent 로 만든다. */
(function () {
  // 링크 주소는 이 사이트 안의 경로만 쓴다 (javascript: 같은 주소가 섞여 들어와도 막는다)
  // リンクはサイト内のパスだけ使う（javascript: などが紛れ込んでも防ぐ）
  function safeHref(u) { return typeof u === 'string' && /^\/(?!\/)/.test(u) ? u : ''; }
  'use strict';
  var dataEl = document.getElementById('h2h-data');
  var form = document.getElementById('h2h-form');
  var out = document.getElementById('h2h-out');
  if (!dataEl || !form || !out) { return; }

  var D;
  try { D = JSON.parse(dataEl.textContent || '{}'); } catch (err) { return; }
  var people = D.people || [];
  var byId = {};

  /* 가타카나를 히라가나로 접는다 — 'オオノサト' 로 쳐도 'おおのさと' 를 찾게. */
  function fold(s) {
    return (s || '').toString().toLowerCase().replace(/\s+/g, '')
      .replace(/[\u30a1-\u30f6]/g, function (c) {
        return String.fromCharCode(c.charCodeAt(0) - 0x60);
      });
  }
  people.forEach(function (p) {
    byId[p.i] = p;
    p.d = p.d || p.n;   /* 화면에 보이는 이름 — 한국어 화면은 '오노사토 (大の里)' */
    p._q = fold([p.n, p.s, p.j, p.e, p.k, p.h].join('\u0001'));
  });

  function matches(q) {
    q = fold(q);
    if (!q) { return people; }
    return people.filter(function (p) { return p._q.indexOf(q) >= 0; });
  }

  function el(tag, cls, text) {
    var x = document.createElement(tag);
    if (cls) { x.className = cls; }
    if (text !== undefined && text !== null) { x.textContent = text; }
    return x;
  }

  function Picker(slot) {
    var input = document.getElementById('h2h-' + slot);
    var list = document.getElementById('h2h-' + slot + '-list');
    var box = input.parentNode;
    var me = { id: null, input: input };
    var hits = [];
    var active = -1;

    function isOpen() { return !list.hidden; }
    function open() {
      render();
      list.hidden = false;
      input.setAttribute('aria-expanded', 'true');
    }
    function close() {
      list.hidden = true;
      input.setAttribute('aria-expanded', 'false');
      input.removeAttribute('aria-activedescendant');
      active = -1;
    }
    function label(id) { return byId[id] ? byId[id].d : ''; }

    function render() {
      /* 이미 고른 이름이 칸에 그대로 있으면 다시 누른 것이다 — 전부 보인다. */
      var q = (me.id && input.value === label(me.id)) ? '' : input.value;
      hits = matches(q);
      active = -1;
      list.textContent = '';
      if (!hits.length) {
        var none = el('li', 'h2h-none', __TXT_NO_HIT__);
        none.setAttribute('role', 'presentation');
        list.appendChild(none);
        return;
      }
      hits.forEach(function (p, k) {
        var li = el('li', 'h2h-opt' + (p.i === me.id ? ' is-picked' : ''));
        li.id = 'h2h-' + slot + '-o' + k;
        li.setAttribute('role', 'option');
        li.setAttribute('tabindex', '-1');
        li.setAttribute('aria-selected', p.i === me.id ? 'true' : 'false');
        /* 선수 검색 카드의 세 줄(이름 / 한자·로마자 / 지위·헤야)을 한 줄로 */
        var who = el('span', 'h2h-who');
        who.appendChild(el('span', 'h2h-name', p.d));
        if (p.s) { who.appendChild(el('span', 'h2h-sub', p.s)); }
        li.appendChild(who);
        li.appendChild(el('span', 'h2h-rank', p.r + (p.h ? ' \u00b7 ' + p.h : '')));
        li.addEventListener('click', function () { choose(p); input.focus(); });
        list.appendChild(li);
      });
    }

    function mark(k) {
      var opts = list.querySelectorAll('.h2h-opt');
      if (!opts.length) { return; }
      active = (k + opts.length) % opts.length;
      for (var n = 0; n < opts.length; n++) {
        opts[n].classList.toggle('is-active', n === active);
      }
      input.setAttribute('aria-activedescendant', opts[active].id);
      opts[active].scrollIntoView({ block: 'nearest' });
    }

    function choose(p) {
      me.id = p.i;
      input.value = p.d;
      close();
    }
    me.set = choose;

    /* 칸의 글자로 누구인지 정한다. 목록에서 고르지 않고 이름을 끝까지
       쳤어도, 그 글자에 맞는 사람이 하나뿐이면 그 사람이다. */
    me.resolve = function () {
      if (me.id && input.value === label(me.id)) { return me.id; }
      var v = input.value.trim();
      if (!v) { return null; }
      var found = matches(v);
      var exact = found.filter(function (p) {
        return fold(p.n) === fold(v) || fold(p.d) === fold(v) || fold(p.j) === fold(v) ||
               fold(p.e) === fold(v);
      });
      var pick = found.length === 1 ? found[0] : (exact.length === 1 ? exact[0] : null);
      if (pick) { choose(pick); return pick.i; }
      return null;
    };

    input.addEventListener('click', function () {
      if (isOpen()) { close(); } else { open(); }
    });
    input.addEventListener('input', function () { me.id = null; open(); });
    input.addEventListener('keydown', function (ev) {
      if (ev.key === 'ArrowDown') {
        ev.preventDefault();
        if (!isOpen()) { open(); }
        mark(active + 1);
      } else if (ev.key === 'ArrowUp') {
        ev.preventDefault();
        if (!isOpen()) { open(); }
        mark(active - 1);
      } else if (ev.key === 'Enter') {
        if (isOpen() && active >= 0 && hits[active]) {
          ev.preventDefault();
          choose(hits[active]);
        }
      } else if (ev.key === 'Escape') {
        /* 칸이 type="search" 라서 Esc 는 원래 **글자를 지운다.** 목록만 닫으려고
           누른 사람의 이름까지 지워지면 안 된다 — 목록이 열려 있으면 첫 Esc 는
           닫기만 하고, 닫힌 뒤의 Esc 는 브라우저가 하던 대로 지우게 둔다. */
        if (isOpen()) { ev.preventDefault(); close(); }
      }
    });
    /* 포커스가 이 칸(입력칸·목록) 밖으로 나갔을 때만 닫는다. */
    box.addEventListener('focusout', function (ev) {
      if (!ev.relatedTarget || !box.contains(ev.relatedTarget)) { close(); }
    });
    document.addEventListener('pointerdown', function (ev) {
      if (isOpen() && !box.contains(ev.target)) { close(); }
    });
    return me;
  }

  var A = Picker('a');
  var B = Picker('b');

  function say(text) {
    out.textContent = '';
    out.appendChild(el('p', 'search-empty', text));
  }

  var seq = 0;
  function show(a, b, remember) {
    var mine = ++seq;
    if (remember && window.history && history.replaceState) {
      history.replaceState(null, '', '#' + a + '-' + b);
    }
    say(__TXT_LOADING__);
    fetch(D.src + encodeURIComponent(a) + '.json')
      .then(function (r) { if (!r.ok) { throw new Error(r.status); } return r.json(); })
      .then(function (all) {
        /* 두 번 연달아 눌렀을 때 먼저 보낸 답이 늦게 와서 덮어쓰지 않게 */
        if (mine !== seq) { return; }
        draw(byId[a], byId[b], all[b] || []);
      })
      .catch(function () { if (mine === seq) { say(__TXT_LOAD_FAIL__); } });
  }

  function rankOf(rv) { return (rv !== null && D.rank[rv]) || '\u2014'; }

  function draw(pa, pb, bouts) {
    out.textContent = '';
    var won = 0, lost = 0, fusen = 0, next = null, done = [];
    bouts.forEach(function (x) {
      /* x = [대회, 일차, 결과(1/0/null), 부전(1/0), 결정수, 내 지위, 상대 지위] */
      if (x[2] === 1) { won++; } else if (x[2] === 0) { lost++; }
      if (x[2] !== null && x[3]) { fusen++; }
      if (x[2] === null && x[0] === D.cur) { next = x; }
      if (x[2] !== null) { done.push(x); }
    });

    var head = el('div', 'h2h-head');
    /* 선수 검색 탭의 결과 카드와 **같은 카드**에 승수만 더한다.
       누르면 그 선수 페이지로 간다 (선수 검색 카드와 같이). */
    function side(p, n, cls) {
      var a = el('a', 'card h2h-card ' + cls);
      a.href = safeHref(p.u) || (D.rk + encodeURIComponent(p.i) + '/');   /* 그 언어에 페이지가 없으면 영어 페이지 / なければ英語ページ */
      a.appendChild(el('div', 't', p.d));
      if (p.s) { a.appendChild(el('div', 'ja', p.s)); }
      a.appendChild(el('div', 'm', p.r + (p.h ? ' \u00b7 ' + p.h : '')));
      a.appendChild(el('div', 'h2h-wins', String(n)));
      return a;
    }
    head.appendChild(side(pa, won, 'l' + (won > lost ? ' lead' : '')));
    head.appendChild(el('div', 'h2h-dash', '\u2013'));
    head.appendChild(side(pb, lost, 'r' + (lost > won ? ' lead' : '')));
    out.appendChild(head);

    var notes = [];
    if (done.length) {
      notes.push(__TXT_TOTAL__.replace('{n}', done.length));
      notes.push(__TXT_SPAN__
        .replace('{a}', D.basho[done[done.length - 1][0]] || done[done.length - 1][0])
        .replace('{b}', D.basho[done[0][0]] || done[0][0]));
      if (fusen) { notes.push(__TXT_FUSEN_N__.replace('{n}', fusen)); }
    }
    if (next) {
      notes.push(__TXT_NEXT__.replace('{d}', __TXT_DAY__.replace('{d}', next[1])));
    }
    if (notes.length) { out.appendChild(el('p', 'h2h-sum', notes.join(' \u00b7 '))); }

    if (!done.length && !next) {
      out.appendChild(el('p', 'search-empty', __TXT_NEVER__));
      return;
    }

    var wrap = el('div', 'table-scroll');
    var table = el('table', 'h2h-table');
    var thead = el('thead');
    var tr = el('tr');
    [__TXT_COL_BASHO__, __TXT_COL_DAY__, pa.d, pb.d, __TXT_COL_KIM__].forEach(function (h) {
      tr.appendChild(el('th', '', h));
    });
    thead.appendChild(tr);
    table.appendChild(thead);
    var tbody = el('tbody');

    bouts.forEach(function (x) {
      var row = el('tr', x[2] === null ? 'is-pending' : '');
      row.appendChild(el('td', 'h2h-basho', D.basho[x[0]] || x[0]));
      row.appendChild(el('td', 'num', __TXT_DAY__.replace('{d}', x[1])));
      function cell(rv, win) {
        var td = el('td', 'h2h-cell');
        td.appendChild(el('span', 'h2h-r', rankOf(rv)));
        if (win === true) { td.appendChild(el('span', 'bt-win', __TXT_WIN__)); }
        if (win === false) { td.appendChild(el('span', 'bt-lose', __TXT_LOSS__)); }
        return td;
      }
      var r = x[2];
      row.appendChild(cell(x[5], r === 1 ? true : (r === 0 ? false : null)));
      row.appendChild(cell(x[6], r === 0 ? true : (r === 1 ? false : null)));
      var kim = el('td', 'h2h-kim');
      if (r === null) {
        kim.appendChild(el('span', 'bt-pending',
          x[0] === D.cur ? __TXT_PENDING__ : __TXT_NO_RESULT__));
      } else if (x[3]) {
        kim.textContent = __TXT_FUSEN__;
      } else {
        kim.textContent = (x[4] && D.kim[x[4]]) || '';
      }
      row.appendChild(kim);
      tbody.appendChild(row);
    });
    table.appendChild(tbody);
    wrap.appendChild(table);
    out.appendChild(wrap);
  }

  form.addEventListener('submit', function (ev) {
    ev.preventDefault();
    var a = A.resolve();
    var b = B.resolve();
    if (!a || !b) { say(__TXT_NO_PICK__); return; }
    if (a === b) { say(__TXT_SAME__); return; }
    show(a, b, true);
  });

  /* 주소 끝의 #번호-번호 로 들어오면 그 두 사람을 바로 보여준다.
     결과를 다른 사람에게 보낼 때 주소만 복사하면 되게 하기 위해서다. */
  var m = /^#(\w+)-(\w+)$/.exec(window.location.hash || '');
  if (m && byId[m[1]] && byId[m[2]] && m[1] !== m[2]) {
    A.set(byId[m[1]]);
    B.set(byId[m[2]]);
    show(m[1], m[2], false);
  }
})();
