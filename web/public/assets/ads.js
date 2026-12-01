/* AdSense 광고 단위 채우기 — 페이지에 있는 <ins class="adsbygoogle"> 마다 한 번씩 요청한다.
   AdSense 広告ユニットを埋める — ページにある <ins class="adsbygoogle"> ごとに一度ずつ要求する。
   (AdSense 안내의 인라인 스크립트와 같은 일을 한다. 보안 설정 때문에 파일로 뺐다.)
   （AdSense 案内のインラインスクリプトと同じ処理。セキュリティ設定のためファイルにした。） */
(function () {
  'use strict';
  var q = (window.adsbygoogle = window.adsbygoogle || []);
  var units = document.querySelectorAll('ins.adsbygoogle');
  for (var i = 0; i < units.length; i++) {
    try { q.push({}); } catch (e) { /* 광고가 막혀도 화면은 그대로 / 広告が止められても画面はそのまま */ }
  }
})();
