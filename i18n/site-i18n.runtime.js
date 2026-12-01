/*
 * Jazyk webu mongecad.cz: čeština (výchozí obsah stránek), slovenština a angličtina.
 *
 * Stránky jsou napsané česky; skript při načtení najde textové bloky, jejichž český obsah
 * je ve slovníku, a vymění je za překlad. Přepínač v hlavičce mění jazyk bez obnovení
 * stránky. Volba se ukládá do localStorage pod klíčem "mongecad-lang" – stejný klíč čte
 * i MongeCAD Web, takže aplikace mluví stejným jazykem jako web.
 */
(function () {
  'use strict';

  var STORAGE_KEY = 'mongecad-lang';
  var LANGS = ['cs', 'sk', 'en'];
  var LABELS = { cs: 'CZ', sk: 'SK', en: 'EN' };
  var NAMES = { cs: 'Čeština', sk: 'Slovenčina', en: 'English' };
  var COLUMN = { en: 0, sk: 1 };

  /*@@DICTIONARIES@@*/

  var SVG_RE = /<svg[\s\S]*?<\/svg>/gi;
  var PLACEHOLDER = '<svg></svg>';
  var SKIP_TAGS = { SCRIPT: 1, STYLE: 1, SVG: 1, NOSCRIPT: 1, TEMPLATE: 1, CANVAS: 1 };
  var ATTRS = ['alt', 'title', 'aria-label'];

  function storedLanguage() {
    try {
      var s = localStorage.getItem(STORAGE_KEY);
      if (LANGS.indexOf(s) >= 0) return s;
    } catch (e) { /* localStorage může být zakázaný */ }
    return null;
  }

  function browserLanguage() {
    var list = (navigator.languages && navigator.languages.length) ? navigator.languages : [navigator.language || 'cs'];
    for (var i = 0; i < list.length; i++) {
      var code = String(list[i] || '').toLowerCase().slice(0, 2);
      if (code === 'cs' || code === 'sk') return code;
      if (code === 'en') return 'en';
    }
    return 'en';
  }

  function normalize(html) {
    return html.replace(SVG_RE, PLACEHOLDER).replace(/\s+/g, ' ').trim();
  }

  function normalizeText(text) {
    return String(text).replace(/\s+/g, ' ').trim();
  }

  // Klíče slovníku projdou stejnou serializací prohlížeče jako obsah stránky
  // (entity, uvozovky u atributů…), aby se porovnávalo jablko s jablkem.
  var canonical = null;
  function canonicalDict() {
    if (canonical) return canonical;
    canonical = {};
    var tpl = document.createElement('template');
    for (var key in DICT) {
      if (!Object.prototype.hasOwnProperty.call(DICT, key)) continue;
      tpl.innerHTML = key;
      canonical[normalize(tpl.innerHTML)] = DICT[key];
    }
    return canonical;
  }

  var attrDict = null;
  function canonicalAttrs() {
    if (attrDict) return attrDict;
    attrDict = {};
    for (var key in ATTR) {
      if (Object.prototype.hasOwnProperty.call(ATTR, key)) attrDict[normalizeText(key)] = ATTR[key];
    }
    return attrDict;
  }

  // Jednotky se hledají jen jednou, nad původním českým obsahem.
  var blocks = null;
  var titleUnit = null;
  var descriptionUnit = null;

  function collect() {
    if (blocks) return;
    blocks = [];
    var dict = canonicalDict();

    (function walk(el) {
      var children = el.children;
      for (var i = 0; i < children.length; i++) {
        var child = children[i];
        if (SKIP_TAGS[child.tagName.toUpperCase()] || child.hasAttribute('data-no-i18n')) continue;
        var html = child.innerHTML;
        var hit = html && dict[normalize(html)];
        if (hit) {
          blocks.push({ el: child, cs: html, svgs: html.match(SVG_RE) || [], tr: hit });
        } else {
          walk(child);
        }
      }
    })(document.body);

    var title = normalizeText(document.title);
    if (dict[title]) titleUnit = { cs: document.title, tr: dict[title] };
    var meta = document.querySelector('meta[name="description"]');
    var adict = canonicalAttrs();
    if (meta && adict[normalizeText(meta.content)]) {
      descriptionUnit = { el: meta, cs: meta.content, tr: adict[normalizeText(meta.content)] };
    }
  }

  function translated(unit, lang) {
    return lang === 'cs' ? unit.cs : unit.tr[COLUMN[lang]];
  }

  function withSvgs(html, svgs) {
    var i = 0;
    return html.replace(/<svg><\/svg>/g, function () { return svgs[i++] || ''; });
  }

  var current = 'cs';

  function apply(lang) {
    if (LANGS.indexOf(lang) < 0) lang = 'cs';
    collect();
    // Stránka je napsaná česky – při prvním použití češtiny není co vyměňovat.
    var untouched = current === 'cs' && lang === 'cs';
    for (var i = 0; !untouched && i < blocks.length; i++) {
      var b = blocks[i];
      // Prvky po přeložení nahradíme novými – uvnitř bloku se proto znovu zapojí odkazy.
      b.el.innerHTML = lang === 'cs' ? b.cs : withSvgs(translated(b, lang), b.svgs);
    }
    // Atributy uvnitř přeložených bloků se po výměně innerHTML vrátí do češtiny,
    // proto se aktualizují i na nově vytvořených prvcích.
    var adict = canonicalAttrs();
    var all = untouched ? [] : document.querySelectorAll('[alt],[title],[aria-label]');
    for (var j = 0; j < all.length; j++) {
      if (all[j].closest('[data-no-i18n]')) continue;
      for (var a = 0; a < ATTRS.length; a++) {
        var el = all[j];
        var name = ATTRS[a];
        var value = el.getAttribute(name);
        if (!value) continue;
        var origKey = 'data-i18n-cs-' + name;
        var cs = el.getAttribute(origKey) || value;
        var hit = adict[normalizeText(cs)];
        if (!hit) continue;
        if (!el.hasAttribute(origKey)) el.setAttribute(origKey, cs);
        el.setAttribute(name, lang === 'cs' ? cs : hit[COLUMN[lang]]);
      }
    }
    if (titleUnit) document.title = translated(titleUnit, lang);
    if (descriptionUnit) descriptionUnit.el.setAttribute('content', translated(descriptionUnit, lang));
    document.documentElement.setAttribute('lang', lang);
    current = lang;
    updateSwitcher();
    try {
      window.dispatchEvent(new CustomEvent('mongecad-lang', { detail: lang }));
    } catch (e) { /* starší prohlížeče */ }
  }

  function setLanguage(lang) {
    try { localStorage.setItem(STORAGE_KEY, lang); } catch (e) { /* bez úložiště jen pro tuto stránku */ }
    apply(lang);
  }

  var switcher = null;

  function buildSwitcher() {
    var host = document.querySelector('.site-top');
    if (!host) return;
    switcher = document.createElement('div');
    switcher.className = 'lang-switch';
    switcher.setAttribute('role', 'group');
    switcher.setAttribute('data-no-i18n', '');
    switcher.setAttribute('aria-label', 'Jazyk / Language');
    LANGS.forEach(function (lang) {
      var button = document.createElement('button');
      button.type = 'button';
      button.textContent = LABELS[lang];
      button.title = NAMES[lang];
      button.lang = lang;
      button.setAttribute('data-lang', lang);
      button.addEventListener('click', function () { setLanguage(lang); });
      switcher.appendChild(button);
    });
    var anchor = host.querySelector('.github-link');
    host.insertBefore(switcher, anchor || null);
  }

  function updateSwitcher() {
    if (!switcher) return;
    var buttons = switcher.querySelectorAll('button');
    for (var i = 0; i < buttons.length; i++) {
      var active = buttons[i].getAttribute('data-lang') === current;
      buttons[i].classList.toggle('active', active);
      buttons[i].setAttribute('aria-pressed', active ? 'true' : 'false');
    }
  }

  /** Překlad textů skládaných ve skriptech stránek: mcT("Stahuji… {0}", hodnota). */
  window.mcT = function (cs) {
    var text = cs;
    if (current !== 'cs' && JS[cs]) text = JS[cs][COLUMN[current]];
    for (var i = 1; i < arguments.length; i++) text = text.split('{' + (i - 1) + '}').join(String(arguments[i]));
    return text;
  };
  window.mcLanguage = function () { return current; };
  /** Volá MongeCAD Web, když uživatel změní jazyk v nastavení aplikace. */
  window.mcSetLanguage = function (lang) {
    if (LANGS.indexOf(lang) >= 0 && lang !== current) setLanguage(lang);
  };

  // Přeložené jsou jen stránky; tlačítka aplikace (MongeCAD Web) si jazyk řídí samy.
  buildSwitcher();
  // Roboti vyhledávačů (Googlebot vykresluje JS s anglickým prohlížečem) mají indexovat
  // původní český obsah stránky, ne automatický překlad podle jazyka prohlížeče.
  var isCrawler = /bot|crawl|spider|slurp|seznam|lighthouse|headlesschrome/i.test(navigator.userAgent || '');
  apply(isCrawler ? 'cs' : (storedLanguage() || browserLanguage()));
})();
