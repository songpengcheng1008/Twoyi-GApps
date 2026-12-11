#!/usr/bin/env python3
"""Build the source-only upgrade helper; no Google payloads."""
from pathlib import Path
import hashlib, zipfile, re
root=Path(__file__).resolve().parent
up=root/'upgrade'
for sha,name in re.findall(r'^([0-9a-f]{64}) (\S+)$',(up/'action.sh').read_text().split("<<'NEW'\n",1)[1].split('\nNEW',1)[0],re.M):
    assert hashlib.sha256((up/'new'/name).read_bytes()).hexdigest()==sha
    assert (up/'new'/name).read_bytes()==(root/'core'/name).read_bytes()
output=Path('Twoyi-GApps-v1.0.1-Upgrade.zip')
with zipfile.ZipFile(output,'x',compression=zipfile.ZIP_DEFLATED) as z:
    for p in sorted(up.rglob('*')):
        if p.is_file(): z.write(p,p.relative_to(up))
with zipfile.ZipFile(output) as z: assert z.testzip() is None
print(output)
