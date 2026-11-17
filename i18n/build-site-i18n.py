"""Sestaví /site-i18n.js – přepínač jazyka webu (cs / sk / en) a jeho slovník.

Zdroje (vše v této složce):
  site-units.json  – překladové jednotky vytažené ze stránek (český klíč = innerHTML / text atributu)
  site-tr.tsv      – překlady: <český klíč> TAB <en> TAB <sk> (klíč přesně podle site-units.json)
  site-js.tsv      – texty, které stránky skládají v JavaScriptu (mcT("…")): <cs> TAB <en> TAB <sk>

Po změně textu na stránkách:
  py i18n/extract-site-units.py      # přegeneruje site-units.json
  py i18n/build-site-i18n.py         # vypíše jednotky bez překladu a nepoužité překlady, zapíše site-i18n.js
Nový nebo změněný text doplň do site-tr.tsv s klíčem zkopírovaným z výpisu „Bez překladu“.
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)

units = json.load(open(os.path.join(HERE, 'site-units.json'), encoding='utf-8'))

kinds = {u['key']: u['kind'] for u in units}
html_dict, attr_dict, unused = {}, {}, []
for line in open(os.path.join(HERE, 'site-tr.tsv'), encoding='utf-8'):
    line = line.rstrip('\n')
    if not line.strip() or line.startswith('#'):
        continue
    cs, en, sk = line.split('\t')
    if cs not in kinds:
        unused.append(cs)
        continue
    target = html_dict if kinds[cs] == 'html' else attr_dict
    target[cs] = [en, sk]

js_dict = {}
for line in open(os.path.join(HERE, 'site-js.tsv'), encoding='utf-8'):
    line = line.rstrip('\n')
    if not line.strip() or line.startswith('#'):
        continue
    cs, en, sk = line.split('\t')
    js_dict[cs] = [en, sk]

missing = [u['key'] for u in units if u['key'] not in html_dict and u['key'] not in attr_dict]
if missing:
    print('Bez překladu (zůstanou česky):', file=sys.stderr)
    for m in missing:
        print('  ' + m[:100], file=sys.stderr)

if unused:
    print('Nepoužité překlady (text už na stránkách není):', file=sys.stderr)
    for m in unused:
        print('  ' + m[:100], file=sys.stderr)

runtime = open(os.path.join(HERE, 'site-i18n.runtime.js'), encoding='utf-8').read()
data = 'var DICT = %s;\nvar ATTR = %s;\nvar JS = %s;\n' % (
    json.dumps(html_dict, ensure_ascii=False, indent=0),
    json.dumps(attr_dict, ensure_ascii=False, indent=0),
    json.dumps(js_dict, ensure_ascii=False, indent=0),
)
out = runtime.replace('/*@@DICTIONARIES@@*/', data)
header = '/* Vygenerováno skriptem i18n/build-site-i18n.py – needitovat ručně. */\n'
open(os.path.join(ROOT, 'site-i18n.js'), 'w', encoding='utf-8', newline='\n').write(header + out)
print('site-i18n.js: %d bloků, %d atributů, %d JS textů' % (len(html_dict), len(attr_dict), len(js_dict)))
