# The pinned status check and common transaction lock are already held.
# Emit only known Core scripts, never Google data. Java verifies all bytes again.
if check_version "$MODDIR" "$LAB/manifest-rc1.sha256"; then v=rc1
elif check_version "$MODDIR" "$LAB/manifest-final.sha256"; then v=final
else stop 'Core version unknown'; fi
names='action.sh boot-completed.sh common.sh gsf.sh module.prop post-fs-data.sh prepare.sh recover.sh service.sh verify.sh'
# Installer hook is intentionally not included; it is not a runtime script.
printf 'TWY-BACKUP/1\nversion=%s\n' "$v" >&3
for f in $names; do
  plain_file "$MODDIR/$f" && trusted "$MODDIR/$f" || stop 'unsafe backup source'
  [ "$(stat -c %s "$MODDIR/$f")" -le 65536 ] || stop 'backup source too large'
  encoded=$(base64 < "$MODDIR/$f") || stop 'backup encoding failed'
  encoded=$(printf '%s' "$encoded" | tr -d '\r\n') || stop 'backup encoding failed'
  printf '%s=%s\n' "$f" "$encoded" >&3
  unset encoded
done
check_version "$MODDIR" "$LAB/manifest-$v.sha256" || stop 'Core changed during backup'
printf 'END\n' >&3
