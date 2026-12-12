"""Run generated rehearsal in temporary Linux fixtures, mocking Android probes/SELinux only."""
from pathlib import Path
import tempfile, zipfile, shutil, hashlib, subprocess, os, fcntl
R=Path(__file__).resolve().parents[1]
assert os.geteuid()==0
count=0
for shell in [['dash'],['busybox','sh']]:
 with tempfile.TemporaryDirectory() as td:
  t=Path(td).resolve();lab=t/'manager';core=t/'core';updates=t/'updates'
  with zipfile.ZipFile(R/'fixtures/Beta2-Manager.zip') as z:z.extractall(lab)
  lab.chmod(0o700);shutil.copytree(lab/'candidates/rc1',core)
  work=core/'stage';work.mkdir();(work/'enabled').write_text('enabled\n');(work/'fingerprint').write_text('test\n');(work/'gsf_id.sha256').write_text(hashlib.sha256(b'123456789').hexdigest()+'\n')
  (lab/'archive').mkdir();(lab/'archive/backup.tar').write_bytes(b'preserve me');j=lab/'.live-transaction';j.mkdir(mode=0o700);tx=j/'txn';tx.mkdir(mode=0o700);state=tx/'state';state.write_text('ROLLED_BACK\n');state.chmod(0o600)
  code=(R/'tools/migration-drill.sh').read_text().replace('/data/adb/modules/twoyi_gapps_manager',str(lab)).replace('/data/adb/modules/twoyi_gapps_core',str(core)).replace('/data/adb/modules_update/',str(updates)+'/')
  pre='''getprop() { case "$1" in ro.product.device) echo twoyi_arm64;; ro.build.version.sdk) echo 33;; ro.product.cpu.abi) echo arm64-v8a;; sys.boot_completed) echo 1;; *) echo test;; esac; }\n'''
  mock='''check_device() { return 0; }; mounts_ok() { return 0; }; packages_ok() { return 0; }; core_check() { return 0; }; read_gsf() { echo 123456789; }; sync() { :; }; label() { echo u:object_r:system_file:s0; };\n'''
  def snapshot():
   return {str(p.relative_to(t)):(p.stat().st_mode,p.stat().st_uid,p.stat().st_gid,hashlib.sha256(p.read_bytes()).hexdigest()) for p in t.rglob('*') if p.is_file() and not p.is_symlink() and '.manager-lock' not in p.parts}
  def run(name,expected,success=True,extra='',rewrite=None):
   global count
   before=snapshot();body=code.replace('. "$LAB/manager.sh"\n','. "$LAB/manager.sh"\n'+mock+extra+'\n')
   if rewrite:body=rewrite(body)
   res=subprocess.run(shell+['-c',pre+body],capture_output=True,text=True,timeout=20)
   assert (res.returncode==0)==success and expected in res.stdout,(shell,name,res.stdout,res.stderr)
   assert ('MIGRATION DRILL: PASS' in res.stdout)==success and '123456789' not in res.stdout
   assert before==snapshot(),(name,'file changes');assert not list(lab.glob('.migration-drill.*'))
   if success:assert len(res.stdout.strip().splitlines())==24,res.stdout
   count+=1;print('PASS',shell[0],name,flush=True)
  run('rolled back','MIGRATION DRILL: PASS');run('repeat','MIGRATION DRILL: PASS')
  state.unlink();tx.rmdir();run('no active transaction','MIGRATION DRILL: PASS');tx.mkdir(mode=0o700);state.write_text('PREPARED\n');state.chmod(0o600)
  run('active transaction','preflight blocked',False);state.write_text('ROLLED_BACK\n')
  run('health GSF unavailable','health check failed',False,'read_gsf() { return 1; }')
  run('health mount failure','health check failed',False,'mounts_ok() { return 1; }')
  run('label missing','label unknown',False,'label() { :; }')
  run('rename failure','normal drill failed',False,'mv() { return 1; }')
  run('candidate corrupt','candidate failed',False,rewrite=lambda s:s.replace('description=Local GApps diagnostics','description=bad diagnostics'))
  for f in ['action.sh','module.prop']:
   p=lab/f;old=p.read_bytes();p.write_bytes(old+b'bad');run('tampered '+f,'preflight blocked' if f=='action.sh' else 'backend hash mismatch',False);p.write_bytes(old)
  with (lab/'.manager-lock/lock').open('a') as lock:
   fcntl.flock(lock,fcntl.LOCK_EX|fcntl.LOCK_NB);run('manager busy','manager busy',False)
  (lab/'customize.sh').unlink();run('installer removed','MIGRATION DRILL: PASS')
  # The normal named backend must not be changed by this legacy-only drill.
  with zipfile.ZipFile(R/'fixtures/Backend-v1.1.0-candidate.zip') as z:(lab/'module.prop').write_bytes(z.read('module.prop'))
  run('already named','preflight blocked',False)
print(f'{count}/{count} migration drill shell checks PASS')
