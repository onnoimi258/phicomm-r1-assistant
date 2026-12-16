'use strict';
const assert = require('node:assert/strict');
const { parseReminderCommand } = require('../src/reminder-parser');

const now = new Date('2026-12-16T01:00:00+07:00');

assert.deepEqual(parseReminderCommand('7 giờ 30 sáng hằng ngày nhắc uống thuốc', now), {
  time: '07:30', text: 'Uống thuốc', repeat: 'daily', date: null, source: 'voice'
});
assert.equal(parseReminderCommand('Bảy giờ rưỡi tối nhắc chuẩn bị đồ đi dạy', now).time, '19:30');
assert.equal(parseReminderCommand('Sau 10 phút nhắc uống nước', now).text, 'Uống nước');
assert.equal(parseReminderCommand('Ngày mai 6 giờ sáng nhắc dậy sớm', now).time, '06:00');
assert.equal(parseReminderCommand('nhắc uống thuốc', now), null);

console.log('reminder-parser: OK');
