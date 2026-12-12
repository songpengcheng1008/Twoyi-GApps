"""Isolated capability preflight test; no live Android paths."""
from pathlib import Path
import os, subprocess, tempfile, zipfile, fcntl, hashlib, sys
R=Path(__file__).resolve().parents[1]
assert os.geteuid()==0
n=0
for shell in [['dash'],['busybox','sh']]:
 for fixture in ['Beta2-Manager.zip','Backend-v1.1.0-candidate.zip']:
  if len(sys.argv)>1 and shell[0]!=sys.argv[1]: continue
  named=fixture.startswith('Backend')
  with tempfile.TemporaryDirectory() as td:
   t=Path(td).resolve(); lab=t/'manager'; core=t/'core'; tx=lab/'.live-transaction/txn'; updates=t/'updates'
   with zipfile.ZipFile(R/'fixtures'/fixture) as z:z.extractall(lab)
   lab.chmod(0o700);core.mkdir(mode=0o700);(core/'module.prop').write_bytes((lab/'candidates/rc1/module.prop').read_bytes())
   (core/'stage').mkdir();(lab/'archive').mkdir();(lab/'archive/backup.tar').write_bytes(b'preserve me')
   code=(R/'tools/capability.sh').read_text().replace('/data/adb/modules/twoyi_gapps_manager',str(lab)).replace('/data/adb/modules/twoyi_gapps_core',str(core)).replace('/data/adb/modules_update/',str(updates)+'/')
   pre='''getprop() { case "$1" in ro.product.device) echo twoyi_arm64;; ro.build.version.sdk) echo 33;; ro.product.cpu.abi) echo arm64-v8a;; sys.boot_completed) echo 1;; esac; }\n'''
   def snap():
    return {str(p.relative_to(t)):(p.stat().st_mode,hashlib.sha256(p.read_bytes()).hexdigest()) for p in t.rglob('*') if p.is_file() and not p.is_symlink() and '.manager-lock' not in p.parts}
   def check(expected,success=True):
    global n
    before=snap();r=subprocess.run(shell+['-c',pre+code],capture_output=True,text=True,timeout=15)
    assert (r.returncode==0)==success and expected in r.stdout,(shell,fixture,r.stdout,r.stderr)
    assert ('CAPABILITY QUERY: PASS' in r.stdout)==success
    assert before==snap(), 'unexpected file change'
    n+=1;print('PASS',shell[0],fixture,expected,flush=True)
   def review(value):check('MIGRATION PREFLIGHT: '+('ALREADY_NAMED' if named else value))
   review('REVIEW_ONLY');(lab/'customize.sh').unlink();review('REVIEW_ONLY')
   tx.mkdir(parents=True,mode=0o700);tx.parent.chmod(0o700);f=tx/'state'
   for state in ['PREPARED','APPLYING','COMMITTED','DONE','ROLLBACK_READY','ROLLING_BACK','ROLLED_BACK']:
    f.write_text(state+'\n');f.chmod(0o600);review('REVIEW_ONLY' if state=='ROLLED_BACK' else 'BLOCKED')
   f.write_text('SECRET\n');check('STOP: unexpected transaction state',False);f.write_text('ROLLED_BACK\n')
   f.chmod(0o666);check('STOP: transaction journal unsafe',False);f.chmod(0o600)
   for flag in ['disable','stage/pending','stage/blocked']:
    marker=core/flag;marker.touch();review('BLOCKED');marker.unlink()
   updates.mkdir();(updates/'twoyi_gapps_core').mkdir();review('BLOCKED');(updates/'twoyi_gapps_core').rmdir()
   for name in ['action.sh','module.prop','live-entry.sh']:
    q=lab/name;original=q.read_bytes();q.write_bytes(original+b'\n# tamper')
    if name=='action.sh':review('BLOCKED')
    else:check('STOP: backend hash mismatch',False)
    q.write_bytes(original)
   prop=core/'module.prop';original=prop.read_bytes();prop.write_bytes(b'unknown');review('BLOCKED');prop.write_bytes(original)
   lock=lab/'.manager-lock/lock'
   with lock.open('a') as handle:
    fcntl.flock(handle,fcntl.LOCK_EX|fcntl.LOCK_NB);check('STOP: manager busy',False)
   (lab/'disable').touch();check('STOP: Beta2 backend disabled or pending update',False)
print(f'{n}/{n} capability shell checks PASS')
