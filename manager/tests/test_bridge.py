"""Exercise the actual generated shell bridge against temporary fixtures only.
Android-specific functions are mocked AFTER verifying installed backend files.
No device paths are accessed. Run with Python 3 and dash/BusyBox on Linux.
"""
from pathlib import Path
import hashlib, os, shutil, subprocess, tempfile, zipfile
ROOT=Path(__file__).resolve().parents[1]
count=0
for shell in [['dash'],['busybox','sh']]:
 if os.environ.get('BRIDGE_SHELL') and shell[0]!=os.environ['BRIDGE_SHELL']: continue
 with tempfile.TemporaryDirectory() as td:
  t=Path(td).resolve(); lab=t/'manager'; core=t/'core'; dl=t/'Download'; dl.mkdir()
  with zipfile.ZipFile(ROOT/('fixtures/'+os.environ.get('BACKEND_FIXTURE','Beta2-Manager.zip'))) as z: z.extractall(lab)
  lab.chmod(0o700)
  shutil.copytree(lab/'candidates/rc1',core)
  work=core/'stage'; work.mkdir(); (work/'enabled').write_text('enabled\n'); (work/'fingerprint').write_text('test\n'); (work/'gsf_id.sha256').write_text(hashlib.sha256(b'123456789').hexdigest()+'\n')
  original={p.name:p.read_bytes() for p in core.iterdir() if p.is_file()}
  def run(op='status',extra='',env_ok=True):
   code=(ROOT/'tools'/f'{op}.sh').read_text()
   # All production absolute paths in the wrapper are relocated to the fixture.
   code=code.replace('/data/adb/modules/twoyi_gapps_manager',str(lab)).replace('/data/adb/modules/twoyi_gapps_core',str(core)).replace('/data/adb/modules_update/',str(t/'updates')+'/').replace('/sdcard/Download',str(dl))
   # Non-root hosts can use their own UID as the simulated trusted owner.
   code=code.replace('[ "$(id -u)" = 0 ]',f'[ "$(id -u)" = {os.geteuid()} ]').replace("*[0145][0145]' 0'",f"*[0145][0145]' {os.geteuid()}'")
   pre='''getprop() { case "$1" in ro.product.device) echo twoyi_arm64;; ro.build.version.sdk) echo 33;; ro.product.cpu.abi) echo arm64-v8a;; sys.boot_completed) echo 1;; *) echo test;; esac; }\n'''
   if not env_ok: pre=pre.replace('echo twoyi_arm64','echo unknown')
   mock='''check_device() { return 0; }; mounts_ok() { return 0; }; packages_ok() { return 0; }; core_check() { return 0; }; read_gsf() { echo 123456789; }; sync() { :; }; tar() { busybox tar "$@"; }\n'''
   code=code.replace('. "$LAB/manager.sh"\n','. "$LAB/manager.sh"\n'+mock+extra+'\n')
   return subprocess.run(shell+['-c',pre+code],text=True,capture_output=True,timeout=30)
  def ck(name,r,expected,success=True):
   global count
   assert (r.returncode==0)==success and expected in r.stdout,(shell,name,r.stdout,r.stderr)
   assert '123456789' not in r.stdout and original=={p.name:p.read_bytes() for p in core.iterdir() if p.is_file()},name
   count+=1; print('PASS',shell,name)
  r=run(); ck('status',r,'NATIVE STATUS: PASS'); assert ('BACKEND VERSION: '+('v1.1.0' if os.environ.get('BACKEND_FIXTURE')=='Backend-v1.1.0-candidate.zip' else 'legacy')) in r.stdout
  ck('unsupported environment',run(env_ok=False),'unsupported device or boot state',False)
  f=lab/'manager.sh'; old=f.read_bytes(); f.write_bytes(old+b'\n# tamper\n'); ck('modified backend',run(),'backend hash mismatch',False); f.write_bytes(old)
  f.chmod(0o666); ck('writable backend rejected',run(),'backend file missing or unsafe',False); f.chmod(0o644)
  f.unlink(); f.symlink_to(lab/'lab.sh'); ck('symlink rejected',run(),'backend file missing or unsafe',False); f.unlink(); f.write_bytes(old); f.chmod(0o644)
  (lab/'disable').touch(); ck('disabled backend rejected',run(),'disabled or pending update',False); (lab/'disable').unlink()
  j=lab/'.live-transaction'; j.mkdir(mode=0o700); tx=j/'txn';tx.mkdir(mode=0o700); (tx/'state').write_text('APPLYING\n');ck('unfinished transaction refuses',run(),'unfinished transaction',False)
  (tx/'state').write_text('ROLLED_BACK\n');ck('completed journal allows status',run(),'NATIVE STATUS: PASS')
  # The shared selector is intentionally ignored by both APK operations.
  d=dl/'Twoyi-GApps-Beta2-Commands';d.mkdir(); (d/'APPLY_UPGRADE').mkdir()
  ck('explicit status ignores selector',run(),'SHARED COMMAND SELECTORS: IGNORED')
  ck('real backup integration with simulated Android',run('backup'),'NATIVE BACKUP DIAGNOSE: PASS')
  out=dl/'Twoyi-GApps-Beta2-rc1'/'script-backup.tar'; assert out.is_file(); prev=out.read_bytes()
  ck('backup repeat',run('backup'),'EXPORT FILE: EXISTING; NO OVERWRITE'); assert prev==out.read_bytes()
  shutil.copyfile(out,out.parent/'roundtrip.tar'); ck('roundtrip verification',run('backup'),'ROUNDTRIP: PASS')
  (out.parent/'roundtrip.tar').write_bytes(b'bad');ck('bad returned archive refuses',run('backup'),'ROUNDTRIP: REJECTED',False); assert prev==out.read_bytes()
  ck('GSF unavailable health rejects',run(extra='read_gsf() { return 1; }'),'GSF ID: UNAVAILABLE',False)
  ck('mount namespace failure',run(extra='check_device() { return 1; }'),'MOUNT NAMESPACE: NOT VERIFIED',False)
  import fcntl
  with open(lab/'.manager-lock/lock','a') as lock:
   fcntl.flock(lock,fcntl.LOCK_EX|fcntl.LOCK_NB);ck('shared lock contention',run(),'manager busy',False)
print(f'{count}/{count} shell bridge checks PASS')
