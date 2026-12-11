"""Host-side shell state-machine tests; never mount or access Android data."""
from pathlib import Path
import tempfile, subprocess
root=Path(__file__).resolve().parent
post=(root/'core/post-fs-data.sh').read_text()
guard=post[post.index('[ -f "$WORK/enabled" ]'):post.index('exec > "$WORK/boot.log"')]
verify=(root/'core/verify.sh').read_text()
with tempfile.TemporaryDirectory() as tmp:
    tmp=Path(tmp)
    def run(script,work):
        return subprocess.run(['busybox','sh','-c',script],env={'PATH':'/usr/bin:/bin','WORK':str(work)},capture_output=True,text=True)
    for name,pending,blocked,retry,log,expected in [
        ('clean',False,False,False,'old', 'start'),
        ('one_retry',True,False,False,'BOOT MOUNT PASS; awaiting Android package scan.','retry'),
        ('second_interruption',True,False,True,'BOOT MOUNT PASS; awaiting Android package scan.','block'),
        ('incomplete_mount',True,False,False,'MOUNT PASS: /system/product/etc/permissions','block'),
        ('explicit_failure',True,True,False,'MOUNT PASS: partial','block'),
        ('stale_pass',True,False,False,'','block')]:
        w=tmp/name; w.mkdir(); (w/'enabled').write_text('enabled'); (w/'boot.log').write_text(log+'\n'); (w/'completed.log').write_text('OLD PASS\n')
        for f,yes in [('pending',pending),('blocked',blocked),('retry_used',retry)]:
            if yes: (w/f).write_text(f)
        result=run(guard+'\necho STARTED\n',w)
        assert result.returncode==0,(name,result)
        if expected=='block': assert (w/'blocked').exists() and 'STARTED' not in result.stdout,name
        else:
            assert 'STARTED' in result.stdout and (w/'pending').exists() and not (w/'blocked').exists(),name
            assert not (w/'boot.log').exists() and not (w/'completed.log').exists() and (w/'completed.log.previous').exists(),name
            assert (w/'retry_used').exists()==(expected=='retry'),name
        print('PASS guard:',name)
    for name,ready,mounted,packages,expected in [('healthy','1',True,True,True),('not_booted','0',True,True,False),('mount_missing','1',False,True,False),('gsf_missing','1',True,False,False)]:
        w=tmp/name; w.mkdir();
        for f in ('enabled','pending','retry_used'): (w/f).write_text(f)
        (w/'boot.log').write_text('BOOT MOUNT PASS; awaiting Android package scan.\n')
        # Override external dependencies, retain real confirmation logic.
        script=verify+f'\nMODDIR="$WORK"\ngetprop() {{ echo {ready}; }}\nmounts_ok() {{ return {int(not mounted)}; }}\npackages_ok() {{ return {int(not packages)}; }}\nconfirm_worker 1\n'
        result=run(script,w)
        assert (result.returncode==0)==expected,(name,result)
        assert (w/'pending').exists()!=expected,name
        assert (w/'retry_used').exists()!=expected,name
        assert not (w/'confirm.lock').exists(),name
        print('PASS confirm:',name)
    w=tmp/'deferred_success';w.mkdir()
    for f in ('enabled','pending','retry_used'): (w/f).write_text(f)
    (w/'boot.log').write_text('BOOT MOUNT PASS; awaiting Android package scan.\n')
    script=verify+'''\nMODDIR="$WORK"
getprop() { echo 1; }
mounts_ok() { return 0; }
packages_ok() { [ -f "$WORK/ready" ]; }
sleep() { touch "$WORK/ready"; }
confirm_worker 3
'''
    result=run(script,w);assert result.returncode==0 and not (w/'pending').exists(),result
    assert 'Attempt 2' in (w/'completed.log').read_text()
    print('PASS confirm: retry after temporary package unavailability')
