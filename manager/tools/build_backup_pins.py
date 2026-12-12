from pathlib import Path
import zipfile,hashlib
root=Path(__file__).resolve().parents[1]
with zipfile.ZipFile(root/'fixtures/Beta2-Manager.zip') as z:
    names=sorted(n.rsplit('/',1)[1] for n in z.namelist() if n.startswith('candidates/rc1/'))
    lines=['package com.twoyigapps.probe;','/** Generated from pinned backend candidates; never from imported data. */','final class BackupPins {', '    static final String[] NAMES={'+','.join('"'+n+'"' for n in names)+'};']
    for v in ['rc1','final']:
        lines+=['    static final String[] '+v.upper()+'={'+','.join('"'+hashlib.sha256(z.read('candidates/'+v+'/'+n)).hexdigest()+'"' for n in names)+'};']
    lines+=['    static final String[] PREPARE={'+','.join('"'+h+'"' for h in z.read('allowed-prepare.sh.sha256').decode().split())+'};','}']
(root/'app/src/main/java/com/twoyigapps/probe/BackupPins.java').write_text('\n'.join(lines)+'\n')
