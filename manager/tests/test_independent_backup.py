"""Generated bridge, disposable fixtures. Android health checks mocked, not real device."""
from pathlib import Path
import base64, hashlib, os, shutil, subprocess, tempfile, zipfile, fcntl
R=Path(__file__).resolve().parents[1]
assert os.geteuid()==0
count=0
for shell in [['dash'],['busybox','sh']]:
 with tempfile.TemporaryDirectory() as td:
  t=Path(td).resolve(); lab=t/'manager'; core=t/'core'; dl=t/'Download'; dl.mkdir()
  with zipfile.ZipFile(R/'fixtures/Backend-v1.1.0-candidate.zip') as z:z.extractall(lab)
  lab.chmod(0o700);shutil.copytree(lab/'candidates/rc1',core)
  work=core/'stage';work.mkdir();(work/'enabled').write_text('enabled\n');(work/'fingerprint').write_text('test\n');(work/'gsf_id.sha256').write_text(hashlib.sha256(b'123456789').hexdigest()+'\n')
  names=sorted(p.name for p in (lab/'candidates/rc1').iterdir())
  def tree():return {str(p.relative_to(core)):p.read_bytes() for p in core.rglob('*') if p.is_file()}
  def run(extra=''):
   code=(R/'tools/backup-independent.sh').read_text().replace('/data/adb/modules/twoyi_gapps_manager',str(lab)).replace('/data/adb/modules/twoyi_gapps_core',str(core)).replace('/data/adb/modules_update/',str(t/'updates')+'/')
   pre='getprop() { case "$1" in ro.product.device) echo twoyi_arm64;; ro.build.version.sdk) echo 33;; ro.product.cpu.abi) echo arm64-v8a;; sys.boot_completed) echo 1;; *) echo test;; esac; }\n'
   mock='check_device() { return 0; }; mounts_ok() { return 0; }; packages_ok() { return 0; }; core_check() { return 0; }; read_gsf() { echo 123456789; }; sync() { :; };\n'
   code=code.replace('. "$LAB/manager.sh"\n','. "$LAB/manager.sh"\n'+mock+extra+'\n')
   before=tree();r=subprocess.run(shell+['-c',pre+code],capture_output=True,text=True,timeout=30)
   assert before==tree() and not list(dl.iterdir()),'core or shared data changed'
   return r
  def success(label,v):
   global count
   r=run();assert r.returncode==0,(r.stdout[:100],r.stderr)
   l=r.stdout.splitlines();assert l[:2]==['TWY-BACKUP/1','version='+v] and l[-1]=='END' and len(l)==len(names)+3
   assert [x.split('=',1)[0] for x in l[2:-1]]==names
   for line in l[2:-1]:
    name,encoded=line.split('=',1);assert base64.b64decode(encoded,validate=True)==(core/name).read_bytes()
   assert '123456789' not in r.stdout and not r.stderr
   count+=1;print('PASS',shell[0],label,flush=True)
  def failure(label,extra=''):
   global count
   r=run(extra);assert r.returncode!=0 and not r.stdout.endswith('END\n'),(label,r.stdout[:100],r.stderr)
   count+=1;print('PASS',shell[0],label,flush=True)
  success('RC1 backup exact bytes','rc1')
  success('repeat backup exact bytes','rc1')
  j=lab/'.live-transaction';j.mkdir(mode=0o700);tx=j/'txn';tx.mkdir(mode=0o700);(tx/'state').write_text('APPLYING\n');failure('unfinished transaction rejected');(tx/'state').write_text('ROLLED_BACK\n');success('rolled-back state backup','rc1')
  failure('GSF mismatch blocks capture','read_gsf() { echo 999; }')
  failure('mount namespace failure','check_device() { return 1; }')
  failure('encoding failure rejects partial','base64() { return 1; }')
  f=core/'action.sh';orig=f.read_bytes();f.write_bytes(b'bad');failure('untrusted core rejected');f.write_bytes(orig)
  f.chmod(0o666);failure('writable core rejected');f.chmod(0o644)
  f.unlink();f.symlink_to(lab/'candidates/rc1/action.sh');failure('symlink rejected');f.unlink();f.write_bytes(orig)
  with open(lab/'.manager-lock/lock','a') as lock:
   fcntl.flock(lock,fcntl.LOCK_EX|fcntl.LOCK_NB);failure('lock contention')
  for name in names:shutil.copyfile(lab/'candidates/final'/name,core/name)
  success('final backup exact bytes','final')
  f=lab/'manager.sh';f.write_bytes(f.read_bytes()+b'\n# changed');failure('tampered backend rejected')
print(f'{count}/{count} independent shell backup checks PASS')
