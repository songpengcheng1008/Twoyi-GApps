#!/usr/bin/env python3
"""Build an unofficial Twoyi GApps ZIP from your own LiteGapps 20261204 archive."""
import argparse, hashlib, io, re, tarfile, zipfile
from pathlib import Path
p=argparse.ArgumentParser(); p.add_argument("upstream",type=Path); p.add_argument("-o","--output",type=Path,default=Path("Twoyi-GApps-Android13-arm64-v1.0.1.zip")); args=p.parse_args()
root=Path(__file__).resolve().parent
hashes={name:(sha,int(size)) for sha,size,name in re.findall(r"^([0-9a-f]{64}) (\d+) (\S+)$",(root/"common.sh").read_text(),re.M)}
assert len(hashes)==6
files={}
with zipfile.ZipFile(args.upstream) as upstream:
    with upstream.open("files/files.tar.xz") as raw, tarfile.open(fileobj=raw,mode="r|xz") as tar:
        for item in tar:
            prefix="arm64/33/system/"
            if not item.name.startswith(prefix): continue
            name=item.name[len(prefix):]
            if name not in hashes: continue
            sha,size=hashes[name]
            if not item.isfile() or item.size!=size or name in files: raise ValueError("Unexpected member: "+name)
            data=tar.extractfile(item).read()
            if len(data)!=size or hashlib.sha256(data).hexdigest()!=sha: raise ValueError("Hash mismatch: "+name)
            files[name]=data
if files.keys()!=hashes.keys(): raise ValueError("Missing expected payload")
if args.output.exists(): raise FileExistsError(args.output)
with zipfile.ZipFile(args.output,"x",compression=zipfile.ZIP_DEFLATED,compresslevel=6) as out:
    for name in ("LICENSE-LiteGapps","README.txt","module.prop","action.sh","boot-completed.sh","common.sh","customize.sh","post-fs-data.sh","prepare.sh","service.sh","verify.sh","recover.sh","gsf.sh"):
        out.write(root/name,name)
    for name in sorted(files): out.writestr("payload/"+name,files[name])
with zipfile.ZipFile(args.output) as out:
    if out.testzip() is not None: raise ValueError("ZIP CRC failure")
print(args.output, hashlib.file_digest(args.output.open("rb"),"sha256").hexdigest())
