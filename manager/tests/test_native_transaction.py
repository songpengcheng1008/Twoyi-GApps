"""Actual transaction logic on disposable host files; Android queries, labels and sync mocked. Requires root in an isolated Linux container."""
from pathlib import Path
import hashlib, os, shutil, subprocess, tempfile, zipfile
R=Path(__file__).resolve().parents[1]; assert os.geteuid()==0
count=0
for shell in [['dash'],['busybox','sh']]:
 if os.environ.get('TX_SHELL') and shell[0]!=os.environ['TX_SHELL']: continue
 with tempfile.TemporaryDirectory() as td:
  t=Path(td).resolve(); lab=t/'manager'; core=t/'core'; old=t/'old'
  with zipfile.ZipFile(R/('fixtures/'+os.environ.get('BACKEND_FIXTURE','Backend-v1.1.0-candidate.zip'))) as z: z.extractall(lab)
  lab.chmod(0o700); shutil.copytree(lab/'candidates/rc1',core)
  work=core/'stage'; work.mkdir(); (work/'enabled').write_text('enabled\n'); (work/'fingerprint').write_text('test\n'); (work/'gsf_id.sha256').write_text(hashlib.sha256(b'123456789').hexdigest()+'\n')
  j=lab/'.live-transaction'; tx=j/'txn'; files=list((lab/'candidates/rc1').iterdir())
  def matches(ver): return all((core/p.name).read_bytes()==(lab/'candidates'/ver/p.name).read_bytes() for p in files)
  def run(op,plan="CORE_RC1_TO_FINAL"):
   code=(R/'tools/transaction.sh').read_text().replace('/data/adb/modules/twoyi_gapps_manager',str(lab)).replace('/data/adb/modules/twoyi_gapps_core',str(core)).replace('/data/adb/modules_update/',str(t/'updates')+'/')
   pre='''getprop() { case "$1" in ro.product.device) echo twoyi_arm64;; ro.build.version.sdk) echo 33;; ro.product.cpu.abi) echo arm64-v8a;; sys.boot_completed) echo 1;; *) echo test;; esac; }\n'''
   mock='''check_device() { return 0; }; mounts_ok() { return 0; }; packages_ok() { return 0; }; core_check() { return 0; }; read_gsf() { echo 123456789; }; sync() { :; }; label() { echo u:object_r:system_file:s0; }\n'''
   entry=(lab/'live-entry.sh').read_text().replace('/data/adb/modules/twoyi_gapps_lab31',str(old)).replace('absent /data/adb/modules_update/twoyi_gapps_core','absent '+str(t/'updates'/'core'))
   code=code.replace('. "$LAB/manager.sh"\n','. "$LAB/manager.sh"\n'+mock+'\n').replace('. "$LAB/live-entry.sh"\n',entry+'\n')
   return subprocess.run(shell+['-c',pre+'OP='+op+'\nPACKAGE_PLAN='+plan+'\n'+code],capture_output=True,text=True,timeout=30)
  def query(expected):
   global count
   code=(R/'tools/journal.sh').read_text().replace('/data/adb/modules/twoyi_gapps_manager',str(lab)).replace('/data/adb/modules/twoyi_gapps_core',str(core)).replace('/data/adb/modules_update/',str(t/'updates')+'/')
   pre='getprop() { case "$1" in ro.product.device) echo twoyi_arm64;; ro.build.version.sdk) echo 33;; ro.product.cpu.abi) echo arm64-v8a;; sys.boot_completed) echo 1;; *) echo test;; esac; }\n'
   r=subprocess.run(shell+['-c',pre+code],capture_output=True,text=True,timeout=30)
   assert r.returncode==0 and ('JOURNAL STATE: '+expected+'\n') in r.stdout,(shell,r.stdout,r.stderr)
   count+=1; print('PASS',shell[0],'journal '+expected,flush=True)
  def ck(name,op,expected,version=None,success=True,plan="CORE_RC1_TO_FINAL"):
   global count
   r=run(op,plan); assert (r.returncode==0)==success and expected in r.stdout,(shell,name,r.stdout,r.stderr)
   if success: assert r.stdout.rstrip().endswith('NATIVE TRANSACTION: PASS'),r.stdout
   if version: assert matches(version),name
   assert '123456789' not in r.stdout
   count+=1; print('PASS',shell[0],name,flush=True)
  ck('no transaction apply rejected','APPLY_UPGRADE','transaction refused','rc1',False)
  ck('missing plan rejected','PREPARE_UPGRADE','upgrade plan missing or unsupported','rc1',False,plan='')
  ck('unknown plan rejected','PREPARE_UPGRADE','upgrade plan missing or unsupported','rc1',False,plan='UNKNOWN')
  assert not j.exists()
  wrong=core/'prepare.sh'; oldbytes=wrong.read_bytes(); wrong.write_bytes((lab/'candidates/final/prepare.sh').read_bytes())
  ck('wrong source prepare rejected','PREPARE_UPGRADE','upgrade source mismatch',success=False)
  assert not j.exists(); wrong.write_bytes(oldbytes)
  ck('prepare','PREPARE_UPGRADE','NATIVE JOURNAL: PREPARED','rc1')
  ck('prepare repeat','PREPARE_UPGRADE','no further changes','rc1')
  ck('early rollback denied','ROLLBACK','operation not permitted','rc1',False)
  ck('apply','APPLY_UPGRADE','NATIVE JOURNAL: DONE','final')
  ck('apply repeat','APPLY_UPGRADE','already upgraded','final')
  ck('verify','VERIFY_UPGRADE','NATIVE JOURNAL: ROLLBACK_READY','final')
  ck('rollback','ROLLBACK','NATIVE JOURNAL: ROLLED_BACK','rc1')
  query('ROLLED_BACK')
  ck('new cycle before verification denied','PREPARE_UPGRADE','rollback verification required','rc1',False)
  ck('verify rollback','VERIFY_ROLLBACK','ROLLBACK VERIFICATION: RECORDED','rc1')
  query('ROLLBACK_VERIFIED'); query('ROLLBACK_VERIFIED')
  receipt=tx/'rollback-verified.v1'; saved=receipt.read_bytes()
  receipt.write_text('corrupt');query('ROLLED_BACK')
  receipt.unlink();receipt.symlink_to(tx/'state');query('ROLLED_BACK')
  ck('unsafe receipt rejected','VERIFY_ROLLBACK','rollback receipt unsafe','rc1',False)
  assert receipt.is_symlink();receipt.unlink()
  receipt.write_bytes(saved);receipt.chmod(0o666);query('ROLLED_BACK');receipt.chmod(0o600)
  query('ROLLBACK_VERIFIED')
  prev={str(p.relative_to(tx)):p.read_bytes() for p in tx.rglob('*') if p.is_file()}
  ck('new cycle archives verified prior journal','PREPARE_UPGRADE','PREVIOUS TRANSACTION: ARCHIVED','rc1')
  query('PREPARED');assert not (tx/'rollback-verified.v1').exists()
  histories=list(j.glob('history.*/txn')); assert len(histories)==1 and prev=={str(p.relative_to(histories[0])):p.read_bytes() for p in histories[0].rglob('*') if p.is_file()}
  old.mkdir();ck('legacy module enabled blocks','APPLY_UPGRADE','DISABLE ALPHA3.1 FIRST','rc1',False);(old/'disable').touch()
  (tx/'state').write_text('APPLYING\n'); shutil.copyfile(lab/'candidates/final/action.sh',core/'action.sh')
  ck('recover mixed upgrade','RECOVER_INTERRUPTED','NATIVE JOURNAL: ROLLED_BACK','rc1')
  query('ROLLED_BACK')
  ck('verify recovered rollback','VERIFY_ROLLBACK','ROLLBACK VERIFICATION: RECORDED','rc1')
  ck('prepare third cycle','PREPARE_UPGRADE','NATIVE JOURNAL: PREPARED','rc1')
  ck('apply third cycle','APPLY_UPGRADE','NATIVE JOURNAL: DONE','final')
  (tx/'state').write_text('COMMITTED\n');ck('recover committed','RECOVER_INTERRUPTED','NATIVE JOURNAL: DONE','final')
  ck('verify third cycle','VERIFY_UPGRADE','NATIVE JOURNAL: ROLLBACK_READY','final')
  ck('rollback third cycle','ROLLBACK','NATIVE JOURNAL: ROLLED_BACK','rc1')
  (tx/'backup/action.sh').write_text('bad'); ck('corrupt prior journal not archived','PREPARE_UPGRADE','previous transaction verification failed','rc1',False); assert (tx/'state').read_text().strip()=='ROLLED_BACK'
  f=lab/'live-entry.sh'; f.write_bytes(f.read_bytes()+b'\n# tamper');ck('live backend tamper rejects','PREPARE_UPGRADE','backend hash mismatch','rc1',False)
print(f'{count}/{count} native transaction checks PASS')
