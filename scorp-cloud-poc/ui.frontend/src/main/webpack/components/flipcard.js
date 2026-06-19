(function () {
  'use strict';

  var SELECTOR = '.cmp-flipcard[data-cmp-flip-trigger="click"]';

  function toggle(inner) {
    var flipped = inner.classList.toggle('is-flipped');
    inner.setAttribute('aria-pressed', flipped ? 'true' : 'false');
  }

  function bind(card) {
    var inner = card.querySelector('.cmp-flipcard__inner');
    if (!inner || inner.dataset.cmpFlipBound) {
      return;
    }
    inner.dataset.cmpFlipBound = 'true';

    inner.addEventListener('click', function (event) {
      // Let real links inside the back face work normally.
      if (event.target.closest('a')) {
        return;
      }
      toggle(inner);
    });

    inner.addEventListener('keydown', function (event) {
      if (event.key === 'Enter' || event.key === ' ' || event.key === 'Spacebar') {
        event.preventDefault();
        toggle(inner);
      }
    });
  }

  function init() {
    document.querySelectorAll(SELECTOR).forEach(bind);
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
  } else {
    init();
  }
})();
