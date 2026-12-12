#!/usr/bin/env python3
"""Build the deterministic, pinned Preview5 validation fixture; not a KSU module."""
from pathlib import Path
import hashlib, zipfile
ROOT=Path(__file__).resolve().parents[1]
sha=lambda b:hashlib.sha256(b).hexdigest()
FILES=['action.sh','module.prop','prepare.sh']
with zipfile.ZipFile(ROOT/'fixtures/Backend-v1.1.0-candidate.zip') as source:
    old={n:source.read('candidates/rc1/'+n) for n in FILES}
    new={n:source.read('candidates/final/'+n) for n in FILES}
manifest='TWY-UPGRADE/1\ncomponent=core\nfrom=v1.0.1-RC1\nto=v1.0.1\n'+''.join(f'file={n}\t{len(new[n])}\t{sha(old[n])}\t{sha(new[n])}\n' for n in FILES)
def write(path, items):
    with zipfile.ZipFile(path,'w',compression=zipfile.ZIP_STORED) as z:
        for name,data in items:
            info=zipfile.ZipInfo(name,date_time=(2020,1,1,0,0,0));info.create_system=3;info.external_attr=0o100644<<16
            z.writestr(info,data)
items=[('manifest.txt',manifest.encode('ascii'))]+[('payload/'+n,new[n]) for n in FILES]
path=ROOT/'fixtures/upgrade-v1-rc1-to-final.zip';write(path,items)
write(ROOT/'fixtures/upgrade-v1-invalid.zip',[(name,(data+b'\n' if name=='payload/module.prop' else data)) for name,data in items])
print(sha(path.read_bytes()))
