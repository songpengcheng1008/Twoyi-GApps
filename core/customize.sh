ui_print 'Twoyi GApps Core v1.0: prepare before reboot; no live mount changes.'
set_perm "$MODPATH/prepare.sh" 0 0 0755
set_perm "$MODPATH/action.sh" 0 0 0755
set_perm "$MODPATH/post-fs-data.sh" 0 0 0755
set_perm "$MODPATH/boot-completed.sh" 0 0 0755
set_perm "$MODPATH/common.sh" 0 0 0644
/system/bin/sh "$MODPATH/prepare.sh" "$MODPATH" || abort 'Preparation failed. Keep existing working modules; do not reboot for this upgrade.'
ui_print 'PREPARE PASS: guarded automatic mount enabled for next boot.'
