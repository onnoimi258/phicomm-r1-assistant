'use strict';
// Cách dùng:
// node tools/make-release-manifest.js <file.apk> <versionName> <versionCode> <apkUrl> [ghi chú...]
const fs = require('node:fs');
const crypto = require('node:crypto');

const [apkPath, versionName, versionCodeText, apkUrl, ...notes] = process.argv.slice(2);
if (!apkPath || !versionName || !versionCodeText || !apkUrl) {
  console.error('Thiếu thông tin. Ví dụ: node tools/make-release-manifest.js app.apk 0.2.0 2 https://.../app.apk "Thêm nhắc việc"');
  process.exit(1);
}

const sha256 = crypto.createHash('sha256').update(fs.readFileSync(apkPath)).digest('hex');
const manifest = {
  version_code: Number(versionCodeText),
  version_name: versionName,
  apk_url: apkUrl,
  sha256,
  size: fs.statSync(apkPath).size,
  notes: notes.length ? notes.join('; ') : `Cập nhật lên bản ${versionName}`
};

fs.writeFileSync('update.json', JSON.stringify(manifest, null, 2) + '\n');
console.log('Đã tạo update.json cho bản', versionName);
console.log('SHA-256:', sha256);
