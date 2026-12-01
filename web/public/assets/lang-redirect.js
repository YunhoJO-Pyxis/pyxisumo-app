/* 첫 주소(/)에서 브라우저 언어에 맞는 쪽으로 넘겨 준다. 고른 적이 있으면 그 언어로.
   最初のアドレス（/）でブラウザの言語に合うページへ移動する。選んだことがあればその言語へ。 */
(function () {
  'use strict';
  var base = location.pathname.replace(/\/(index\.html)?$/, '');
  var want = 'ko';
  try {
    var langs = (navigator.languages && navigator.languages.length) ? navigator.languages : [navigator.language || ''];
    for (var k = 0; k < langs.length; k++) {
      var l = String(langs[k]).toLowerCase();
      if (l.indexOf('ko') === 0) { want = 'ko'; break; }
      if (l.indexOf('ja') === 0) { want = 'ja'; break; }
      if (l.indexOf('en') === 0) { want = 'en'; break; }
    }
  } catch (err) { /* 기본은 한국어 / 既定は韓国語 */ }
  location.replace(base + '/' + want + '/');
})();
