/* 화면 밝기 고르기 — 시스템 → 밝게 → 어둡게 → 시스템 …

   기본값은 '보는 사람의 기기 설정을 따라간다' 이다. 그래서 다크모드 PC 로
   들어오면 어둡게 보인다. 이 단추는 그 기본값을 **사람이 덮어쓰게** 한다.

   CSS 쪽은 이미 세 상태를 알고 있다 (site/theme.py):
     표시 없음                 기기 설정을 따라감
     <html data-theme="light"> 무조건 밝게
     <html data-theme="dark">  무조건 어둡게
   그래서 여기서는 그 글자 하나만 갈아 끼우면 된다. 새로 그리지도, 다시
   불러오지도 않는다.

   이 파일은 <head> 에서 **본문보다 먼저** 돈다. 저장해 둔 값을 본문이
   그려지기 전에 적용해야, '밝게' 로 고정해 둔 사람이 페이지를 열 때마다
   어두운 화면을 한 번씩 보지 않는다.

   타이머(setInterval/setTimeout)도 새로고침(location.reload)도 쓰지
   않는다 — 화면은 **사람이 누를 때만** 바뀐다. 이 원칙은
   tests/check_site.py 가 지킨다.

   저장은 localStorage 에 한다. 사생활 보호 모드나 저장 공간이 꽉 찬
   브라우저에서는 읽기·쓰기가 예외를 던지므로 전부 try 로 감싼다. 실패해도
   단추는 그대로 동작하고, 다음에 올 때 기본값으로 돌아갈 뿐이다. */
(function () {
  'use strict';
  var KEY = 'pyxisumo-theme';
  var ORDER = ['system', 'light', 'dark'];
  var root = document.documentElement;
  var mode = 'system';

  try {
    var saved = window.localStorage.getItem(KEY);
    if (ORDER.indexOf(saved) >= 0) { mode = saved; }
  } catch (err) { /* 저장 공간을 못 쓰는 브라우저 — 기본값으로 간다 */ }

  function apply(m) {
    if (m === 'system') { root.removeAttribute('data-theme'); }
    else { root.setAttribute('data-theme', m); }
  }

  apply(mode);
  /* 단추는 이 표시가 붙어야 보인다. 자바스크립트가 꺼져 있으면 눌러도
     아무 일이 없는 단추가 남는데, 그건 고장으로 보이기 때문이다. */
  root.className += (root.className ? ' ' : '') + 'has-js';

  function wire() {
    var btn = document.getElementById('theme-switch');
    if (!btn) { return; }

    /* 문구는 HTML 이 들고 있다 (data-l-*, data-a-*). 이 파일이 세 언어
       트리에 똑같이 들어가도 되도록, 여기서는 말을 하나도 적지 않는다. */
    function label() {
      btn.textContent = btn.getAttribute('data-l-' + mode) || '';
      btn.setAttribute('aria-label', btn.getAttribute('data-a-' + mode) || '');
      btn.setAttribute('title', btn.getAttribute('data-a-' + mode) || '');
    }

    label();
    btn.addEventListener('click', function () {
      mode = ORDER[(ORDER.indexOf(mode) + 1) % ORDER.length];
      apply(mode);
      try { window.localStorage.setItem(KEY, mode); } catch (err) { /* 위와 같다 */ }
      label();
    });
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', wire);
  } else {
    wire();
  }
})();
