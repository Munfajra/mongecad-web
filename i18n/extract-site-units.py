"""Vytáhne překladové jednotky (innerHTML textových bloků + atributy) ze stránek webu.

Jednotka = element, který obsahuje text a nemá blokové potomky. SVG se nahrazuje
zástupcem <svg></svg>. Výstup: site-units.json (seřazený seznam unikátních klíčů s typem).
"""
import json, os, re, sys
from html.parser import HTMLParser

SITE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'site-units.json')
PAGES = ['index.html', 'stazeni.html', 'o-programu.html', 'navody.html', 'aplikace.html',
         'aplikace-spustit.html', 'changelog.html', 'licence.html', 'podporit.html']

INLINE = {'a', 'strong', 'b', 'i', 'em', 'code', 'kbd', 'span', 'br', 'img', 'svg', 'time', 'sup', 'sub', 'small'}
VOID = {'meta', 'link', 'img', 'br', 'input', 'hr', 'source', 'path', 'rect', 'circle', 'line', 'ellipse', 'polyline', 'polygon'}
SKIP = {'script', 'style', 'svg', 'noscript'}
ATTRS = ('alt', 'title', 'aria-label')


class Node:
    def __init__(self, tag, attrs, start, inner_start, parent):
        self.tag, self.attrs, self.start, self.inner_start, self.parent = tag, dict(attrs), start, inner_start, parent
        self.children, self.inner_end, self.end = [], None, None


class P(HTMLParser):
    def __init__(self, src):
        super().__init__(convert_charrefs=False)
        self.src = src
        self.lines = [0]
        for m in re.finditer('\n', src):
            self.lines.append(m.end())
        self.root = Node('#root', [], 0, 0, None)
        self.cur = self.root

    def off(self):
        l, c = self.getpos()
        return self.lines[l - 1] + c

    def handle_starttag(self, tag, attrs):
        s = self.off()
        e = s + len(self.get_starttag_text())
        n = Node(tag, attrs, s, e, self.cur)
        self.cur.children.append(n)
        if tag in VOID or self.get_starttag_text().endswith('/>'):
            n.inner_end = n.end = e
        else:
            self.cur = n

    def handle_endtag(self, tag):
        s = self.off()
        n = self.cur
        while n is not None and n.tag != tag:
            n = n.parent
        if n is None:
            return
        n.inner_end = s
        n.end = s + len('</%s>' % tag)
        self.cur = n.parent


def text_of(html):
    t = re.sub(r'(?s)<svg.*?</svg>', ' ', html)
    t = re.sub(r'<[^>]+>', ' ', t)
    return re.sub(r'\s+', ' ', t).strip()


def norm(html):
    html = re.sub(r'(?s)<svg\b.*?</svg>', '<svg></svg>', html)
    return re.sub(r'\s+', ' ', html).strip()


units = {}


def add(key, kind, page):
    if not re.search('[A-Za-zÀ-ž]', text_of(key) if kind == 'html' else key):
        return
    units.setdefault((kind, key), set()).add(page)


def walk(n, src, page):
    for c in n.children:
        if c.tag in SKIP:
            continue
        for a in ATTRS:
            if c.attrs.get(a):
                add(c.attrs[a], 'attr', page)
        if c.tag == 'meta' and c.attrs.get('name') == 'description':
            add(re.sub(r'\s+', ' ', c.attrs['content']).strip(), 'attr', page)
        if c.inner_end is None or c.inner_end == c.inner_start:
            walk(c, src, page)
            continue
        inner = src[c.inner_start:c.inner_end]
        has_block = any(ch.tag not in INLINE for ch in c.children)
        # jen kontejner několika inline prvků bez vlastního textu (navigace, patička, span+strong) -> rozdělit
        direct = inner
        for ch in sorted(c.children, key=lambda x: -x.start):
            if ch.end is not None:
                direct = direct[:ch.start - c.inner_start] + direct[ch.end - c.inner_start:]
        only_children = not re.sub(r'\s+', '', direct) and len([ch for ch in c.children if ch.tag != 'svg']) >= 2
        if not has_block and not only_children and text_of(inner):
            add(norm(inner), 'html', page)
            # atributy uvnitř jednotky (alt/title) stejně posbírat
            walk_attrs(c, page)
        else:
            walk(c, src, page)


def walk_attrs(n, page):
    for c in n.children:
        for a in ATTRS:
            if c.attrs.get(a):
                add(c.attrs[a], 'attr', page)
        walk_attrs(c, page)


for page in PAGES:
    src = open(os.path.join(SITE, page), encoding='utf-8').read()
    p = P(src)
    p.feed(src)
    walk(p.root, src, page)

out = [{'kind': k, 'key': key, 'pages': sorted(v)} for (k, key), v in units.items()]
json.dump(out, open(OUT, 'w', encoding='utf-8'), ensure_ascii=False, indent=1)
print(len(out))
