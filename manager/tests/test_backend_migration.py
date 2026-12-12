"""Run generated live migration against disposable Linux fixtures only.
Android-specific probes, labels and sync mocked; no production paths used.
"""
from pathlib import Path
import tempfile, zipfile, shutil, hashlib, subprocess, os, fcntl
R=Path(__file__).resolve().parents[1]
assert os.geteuid()==0
count=0
for shell in [['dash'],['busybox','sh']]:
 with tempfile.TemporaryDirectory() as td:
  t=Path(td).resolve();lab=t/'manager';core=t/'core';updates=t/'updates'
  with zipfile.ZipFile(R/'fixtures/Beta2-Manager.zip') as z:z.extractall(lab);old=z.read('module.prop')
  with zipfile.ZipFile(R/'fixtures/Backend-v1.1.0-candidate.zip') as z:new=z.read('module.prop')
  lab.chmod(0o700);shutil.copytree(lab/'candidates/rc1',core)
  work=core/'stage';work.mkdir();(work/'enabled').write_text('enabled\n');(work/'fingerprint').write_text('test\n');(work/'gsf_id.sha256').write_text(hashlib.sha256(b'123456789').hexdigest()+'\n')
  (lab/'archive').mkdir();(lab/'archive/backup.tar').write_bytes(b'preserve me');j=lab/'.live-transaction';j.mkdir(mode=0o700);tx=j/'txn';tx.mkdir(mode=0o700);state=tx/'state';state.write_text('ROLLED_BACK\n');state.chmod(0o600)
  prop=lab/'module.prop';backup=lab/'.backend-migration-v1/original.prop'
  code=(R/'tools/migration-live.sh').read_text().replace('/data/adb/modules/twoyi_gapps_manager',str(lab)).replace('/data/adb/modules/twoyi_gapps_core',str(core)).replace('/data/adb/modules_update/',str(updates)+'/')
  pre='''getprop() { case "$1" in ro.product.device) echo twoyi_arm64;; ro.build.version.sdk) echo 33;; ro.product.cpu.abi) echo arm64-v8a;; sys.boot_completed) echo 1;; *) echo test;; esac; }\n'''
  mock='''check_device() { return 0; }; mounts_ok() { return 0; }; packages_ok() { return 0; }; core_check() { return 0; }; read_gsf() { echo 123456789; }; sync() { :; }; label() { echo u:object_r:system_file:s0; };\n'''
  def snapshot():
   return {str(p.relative_to(t)):(p.stat().st_mode,p.stat().st_uid,p.stat().st_gid,hashlib.sha256(p.read_bytes()).hexdigest()) for p in t.rglob('*') if p.is_file() and not p.is_symlink() and not any(n.startswith(('.manager-lock','.backend-migration')) for n in p.parts) and p!=prop}
  def run(name,op,expected,success=True,extra='',rewrite=None,target=None):
   global count
   before=snapshot();old_prop=prop.read_bytes();meta=prop.stat();before_backup=backup.read_bytes() if backup.exists() else None
   body=code.replace('. "$LAB/manager.sh"\n','. "$LAB/manager.sh"\n'+mock+extra+'\n')
   if rewrite:body=rewrite(body)
   res=subprocess.run(shell+['-c',pre+'OP='+op+'\n'+body],capture_output=True,text=True,timeout=25)
   assert (res.returncode==0)==success and expected in res.stdout,(shell,name,res.stdout,res.stderr)
   assert ('MIGRATION LIVE: PASS' in res.stdout)==success and '123456789' not in res.stdout
   assert before==snapshot(),(name,'unexpected file changes')
   assert prop.read_bytes()==(old_prop if target is None else target),(name,'unexpected prop')
   assert (prop.stat().st_mode,prop.stat().st_uid,prop.stat().st_gid)==(meta.st_mode,meta.st_uid,meta.st_gid)
   if before_backup is not None:assert backup.read_bytes()==before_backup
   assert not list(lab.glob('.backend-migration-stage.*')),(name,'scratch not cleaned')
   if success:assert len(res.stdout.strip().splitlines())==19,res.stdout
   count+=1;print('PASS',shell[0],name,flush=True)
  a,v,b='MIGRATE_BACKEND','VERIFY_BACKEND','ROLLBACK_BACKEND'
  run('verify without backup',v,'backup not verified',False)
  run('rollback without migration',b,'rollback requires',False)
  state.write_text('PREPARED\n');run('active Core transaction',a,'active Core transaction',False);state.write_text('ROLLED_BACK\n')
  run('health failure',a,'migration health failed',False,'mounts_ok() { return 1; }')
  run('missing label',a,'label unknown',False,'label() { :; }')
  with (lab/'.manager-lock/lock').open('a') as lock:
   fcntl.flock(lock,fcntl.LOCK_EX|fcntl.LOCK_NB);run('lock collision',a,'manager busy',False)
  run('rename failure before backup',a,'backup publication failed',False,'mv() { return 1; }');assert not backup.exists()
  run('corrupt candidate',a,'candidate failed',False,rewrite=lambda s:s.replace('description=Local GApps diagnostics','description=bad diagnostics'));assert backup.read_bytes()==old
  run('precommit failure',a,'migration commit unconfirmed',False,'mv() { return 1; }')
  run('migrate',a,'MIGRATION RESULT: FORMAL',target=new);assert backup.read_bytes()==old
  run('verify migrated',v,'MIGRATION RESULT: FORMAL');run('repeat migrate denied',a,'requires legacy',False)
  p=lab/'action.sh';original=p.read_bytes();p.write_bytes(original+b'bad');run('formal action tamper',b,'action unsafe',False);p.write_bytes(original)
  backup.write_bytes(old+b'bad');run('damaged backup rollback denied',b,'backup not verified',False);backup.write_bytes(old)
  run('rollback',b,'MIGRATION RESULT: LEGACY',target=old);run('verify rollback',v,'MIGRATION RESULT: LEGACY')
  run('repeat rollback denied',b,'rollback requires',False)
  run('postcommit simulated interruption',a,'migration commit unconfirmed',False,'mv() { command mv "$@"; return 1; }',target=new)
  run('recover by verifying committed bytes',v,'MIGRATION RESULT: FORMAL');run('rollback after interruption',b,'MIGRATION RESULT: LEGACY',target=old)
  # Kill the shell exactly before/after the live rename. No EXIT trap runs.
  # The private staging directory is intentionally retained for inspection.
  for after in (False,True):
   before=snapshot();meta=prop.stat();body=code.replace('. "$LAB/manager.sh"\n','. "$LAB/manager.sh"\n'+mock+'\n')
   hook='mv() { '+('command mv "$@" || return 1; ' if after else '')+'kill -KILL $$; }'
   body=body.replace('mv -f "$S" "$T" && sync',hook+'\nmv -f "$S" "$T" && sync')
   res=subprocess.run(shell+['-c',pre+'OP='+a+'\n'+body],capture_output=True,text=True,timeout=25)
   assert res.returncode==-9,(shell,after,res.returncode,res.stdout,res.stderr)
   assert prop.read_bytes()==(new if after else old) and backup.read_bytes()==old and before==snapshot()
   assert (prop.stat().st_mode,prop.stat().st_uid,prop.stat().st_gid)==(meta.st_mode,meta.st_uid,meta.st_gid)
   leftovers=list(lab.glob('.backend-migration-stage.*'));assert len(leftovers)==1
   # Removing fixture scratch here is not part of the product's recovery algorithm.
   shutil.rmtree(leftovers[0]);count+=1;print('PASS',shell[0],'SIGKILL '+('after' if after else 'before')+' live rename',flush=True)
   run('verify after SIGKILL',v,'MIGRATION RESULT: '+('FORMAL' if after else 'LEGACY'))
   if after:run('rollback after SIGKILL',b,'MIGRATION RESULT: LEGACY',target=old)
  # Native named install without our migration record cannot be rolled back.
  shutil.rmtree(backup.parent);prop.write_bytes(new);run('named install no backup',b,'rollback requires',False)
print(f'{count}/{count} backend migration shell checks PASS')
