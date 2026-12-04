/* 첫 주소(/)에서 브라우저 언어에 맞는 언어 카드를 눈에 띄게 하고 맨 앞으로 옮긴다. 다른 페이지로 넘기지는 않는다.
   最初のアドレス（/）でブラウザの言語に合う言語カードを目立たせ、先頭に移す。別のページへは移動しない。
   (src/lib/i18n.ts 의 LANGS 와 맞출 것 / src/lib/i18n.ts の LANGS と合わせること) */
(function () {
  'use strict';
  var have = ['ko', 'ja', 'en', 'fr', 'es', 'de', 'zh', 'mn', 'uk'];
  var want = '';
  try {
    var langs = (navigator.languages && navigator.languages.length) ? navigator.languages : [navigator.language || ''];
    for (var k = 0; k < langs.length; k++) {
      var l = String(langs[k]).toLowerCase().split('-')[0];
      if (have.indexOf(l) >= 0) { want = l; break; }
    }
  } catch (err) { return; }
  if (!want) return;
  var card = document.querySelector('.card[data-lang="' + want + '"]');
  if (!card) return;
  card.classList.add('is-suggest');
  if (card.parentNode && card.parentNode.firstChild !== card) card.parentNode.insertBefore(card, card.parentNode.firstChild);
})();
