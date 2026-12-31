import glob, json, re
base = 'src/client/java/com/cyanite/client/mixin/'
cfg = json.load(open('src/client/resources/cyanite_client.client.mixins.json'))
out = set()
for m in cfg['client']:
    s = open(base + m.replace('.', '/') + '.java').read()
    imports = {n.split('.')[-1]: n for n in re.findall(r'^import ([\w.]+);', s, re.M)}
    ann = re.search(r'^@Mixin\((.*?)\)\s*$', s, re.M | re.S).group(1)
    out.update(re.findall(r'"([\w.$]+)"', ann))
    for c in re.findall(r'([\w.]+)\.class', ann):
        head, *rest = c.split('.')
        if head in imports: out.add('$'.join([imports[head]] + rest))
out.update(open(".github/mixin-extra.txt").read().split())
print('\n'.join(sorted(out)))
