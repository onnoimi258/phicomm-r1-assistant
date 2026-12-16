'use strict';
const assert = require('node:assert/strict');
const { decideUpdate } = require('../src/ota');

const manifest = {
  versionName: '0.2.0',
  versionCode: 2,
  apkUrl: 'https://example.com/app.apk',
  sha256: 'a'.repeat(64),
  notes: ['Bản mới']
};

assert.equal(decideUpdate({ currentVersionCode: 1, manifest }).action, 'ask');
assert.equal(decideUpdate({ currentVersionCode: 2, manifest }).action, 'none');
assert.equal(decideUpdate({ currentVersionCode: 1, manifest, isReminding: true }).action, 'wait');
assert.equal(decideUpdate({ currentVersionCode: 1, manifest, mode: 'night' }).action, 'schedule_night');
assert.equal(decideUpdate({ currentVersionCode: 1, manifest: { ...manifest, sha256: 'sai' } }).action, 'reject');

console.log('ota: OK');
