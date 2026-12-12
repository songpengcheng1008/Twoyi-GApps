"""Read-only journal query on disposable fixture directories; no real Android paths."""
from pathlib import Path
import os, subprocess, tempfile, zipfile, fcntl
R=Path(__file__).resolve().parents[1]
assert os.geteuid()==0
n=0
for shell in [['dash'],['busybox','sh']]:
 with tempfile.TemporaryDirectory() as td:
  t=Path(td).resolve(); lab=t/'manager'; core=t/'core'; tx=lab/'.live-transaction/txn'
  with zipfile.ZipFile(R/('fixtures/'+os.environ.get('BACKEND_FIXTURE','Beta2-Manager.zip'))) as z:z.extractall(lab)
  lab.chmod(0o700)
  code=(R/'tools/journal.sh').read_text().replace('/data/adb/modules/twoyi_gapps_manager',str(lab)).replace('/data/adb/modules/twoyi_gapps_core',str(core)).replace('/data/adb/modules_update/',str(t/'updates')+'/')
  pre='''getprop() { case "$1" in ro.product.device) echo twoyi_arm64;; ro.build.version.sdk) echo 33;; ro.product.cpu.abi) echo arm64-v8a;; sys.boot_completed) echo 1;; esac; }\n'''
  def check(expected,success=True):
   global n
   r=subprocess.run(shell+['-c',pre+code],capture_output=True,text=True,timeout=15)
   assert (r.returncode==0)==success and expected in r.stdout,(shell,r.stdout,r.stderr)
   assert ('JOURNAL QUERY: PASS' in r.stdout)==success
   assert not core.exists()
   n+=1; print('PASS',shell[0],expected,flush=True)
  check('JOURNAL STATE: NONE'); tx.mkdir(parents=True,mode=0o700);tx.parent.chmod(0o700)
  for state in ['PREPARED','APPLYING','COMMITTED','DONE','ROLLBACK_READY','ROLLING_BACK','ROLLED_BACK']:
   f=tx/'state';f.write_text(state+'\n');f.chmod(0o600);check('JOURNAL STATE: '+state);assert f.read_text()==state+'\n'
  f.write_text('NONE\n');check('STOP: unexpected transaction state',False)
  f.write_text('SECRET-UNRECOGNIZED\n');check('STOP: unexpected transaction state',False)
  f.unlink();check('STOP: transaction journal unsafe',False)
  f.symlink_to(lab/'module.prop');check('STOP: transaction journal unsafe',False);f.unlink()
  f.write_text('DONE\n');f.chmod(0o666);check('STOP: transaction journal unsafe',False);f.chmod(0o600)
  lock=lab/'.manager-lock/lock'
  with lock.open('a') as handle:
   fcntl.flock(handle,fcntl.LOCK_EX|fcntl.LOCK_NB);check('STOP: manager busy',False)
  prop=lab/'module.prop'; original=prop.read_bytes(); prop.write_bytes(original+b'\n# tamper');check('STOP: backend hash mismatch',False);prop.write_bytes(original)
  p=lab/'live-entry.sh';p.write_bytes(p.read_bytes()+b'\n# changed');check('STOP: backend hash mismatch',False)
print(f'{n}/{n} journal shell checks PASS')
