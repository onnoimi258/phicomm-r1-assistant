'use strict';

function validateManifest(manifest) {
  if (!manifest || typeof manifest !== 'object') return { ok: false, reason: 'missing_manifest' };
  if (!Number.isInteger(manifest.versionCode) || manifest.versionCode <= 0) {
    return { ok: false, reason: 'bad_version_code' };
  }
  if (!manifest.versionName || !manifest.apkUrl) return { ok: false, reason: 'missing_fields' };
  if (!/^[a-f0-9]{64}$/i.test(String(manifest.sha256 || ''))) {
    return { ok: false, reason: 'bad_sha256' };
  }
  return { ok: true };
}

function decideUpdate({ currentVersionCode, manifest, isReminding = false, mode = 'ask' }) {
  const valid = validateManifest(manifest);
  if (!valid.ok) return { action: 'reject', reason: valid.reason };
  if (manifest.versionCode <= currentVersionCode) return { action: 'none', reason: 'already_latest' };
  if (isReminding) return { action: 'wait', reason: 'reminder_in_progress' };
  if (manifest.mandatory) return { action: 'install', reason: 'mandatory' };
  if (mode === 'auto') return { action: 'install', reason: 'auto_mode' };
  if (mode === 'night') return { action: 'schedule_night', reason: 'night_mode' };
  return { action: 'ask', reason: 'ask_user_first' };
}

if (typeof module !== 'undefined' && module.exports) {
  module.exports = { validateManifest, decideUpdate };
}
if (typeof window !== 'undefined') {
  window.validateOtaManifest = validateManifest;
  window.decideOtaUpdate = decideUpdate;
}
