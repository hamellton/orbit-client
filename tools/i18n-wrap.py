import re,sys,json
lit=re.compile(r'(?<![\w.])"((?:[^"\\]|\\.)*)"')
cyr=re.compile('[\u0410-\u042f\u0430-\u044f\u0401\u0451]')
SKIP=re.compile(r'log\.(info|warn|error|debug|trace)|\.store\(|\.equals\(|case "|\.startsWith\(|\.contains\(|\.endsWith\(|\.matches\(|Pattern\.compile|@|I18n\.')
found=[]
for p in sys.argv[1:]:
    out=[]; inc=False
    for l in open(p,encoding='utf-8'):
        s=l.strip()
        if s.startswith('/*'): inc=True
        if inc or s.startswith('//') or s.startswith('*'):
            if '*/' in s: inc=False
            out.append(l); continue
        code, sep, com = l.partition(' // ')
        if SKIP.search(code) or not cyr.search(code):
            out.append(l); continue
        def rep(m):
            t=m.group(1)
            if not cyr.search(t): return m.group(0)
            found.append(t)
            return 'orbit.app.I18n.t("'+t+'")'
        out.append(lit.sub(rep, code)+sep+com)
    open(p,'w',encoding='utf-8').write(''.join(out))
json.dump(sorted(set(found)), open(sys.argv[0]+'.found.json','w'), ensure_ascii=False, indent=0)
print(len(found), len(set(found)))
