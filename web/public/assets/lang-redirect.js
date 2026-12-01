/* 첫 주소(/)에서 브라우저 언어에 맞는 쪽으로 넘겨 준다. 모르는 언어는 영어로.
   最初のアドレス（/）でブラウザの言語に合うページへ移動する。不明な言語は英語へ。
   (src/lib/i18n.ts 의 LANGS 와 맞출 것 / src/lib/i18n.ts の LANGS と合わせること) */
(function () {
  'use strict';
  var base = location.pathname.replace(/\/(index\.html)?$/, '');
  var have = ['ko', 'ja', 'en', 'fr', 'es', 'de', 'zh', 'mn', 'uk'];
  var want = 'en';
  try {
    var langs = (navigator.languages && navigator.languages.length) ? navigator.languages : [navigator.language || ''];
    for (var k = 0; k < langs.length; k++) {
      var l = String(langs[k]).toLowerCase().split('-')[0];
      if (have.indexOf(l) >= 0) { want = l; break; }
    }
  } catch (err) { /* 기본은 영어 / 既定は英語 */ }
  location.replace(base + '/' + want + '/');
})();
