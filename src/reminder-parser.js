'use strict';

const WORD_NUMBERS = {
  'không': 0, 'một': 1, 'hai': 2, 'ba': 3, 'bốn': 4, 'tư': 4,
  'năm': 5, 'sáu': 6, 'bảy': 7, 'tám': 8, 'chín': 9, 'mười': 10,
  'mười một': 11, 'mười hai': 12, 'mười ba': 13, 'mười bốn': 14,
  'mười lăm': 15, 'mười sáu': 16, 'mười bảy': 17, 'mười tám': 18,
  'mười chín': 19, 'hai mươi': 20, 'hai mốt': 21, 'hai mươi mốt': 21,
  'hai hai': 22, 'hai mươi hai': 22, 'hai ba': 23, 'hai mươi ba': 23
};

function clean(text) {
  return String(text || '').toLowerCase().replace(/[.,!?;:]/g, ' ').replace(/\s+/g, ' ').trim();
}

function toNumber(value) {
  if (value == null) return null;
  const text = String(value).trim();
  if (/^\d+$/.test(text)) return Number(text);
  return Object.prototype.hasOwnProperty.call(WORD_NUMBERS, text) ? WORD_NUMBERS[text] : null;
}

function pad(number) { return String(number).padStart(2, '0'); }

function extractContent(text) {
  let content = text;
  const index = content.indexOf('nhắc');
  if (index >= 0) content = content.slice(index + 4);
  content = content
    .replace(/\b(hằng ngày|hàng ngày|mỗi ngày|ngày mai|hôm nay|sáng|trưa|chiều|tối|đêm)\b/g, ' ')
    .replace(/\b\d{1,2}\s*(giờ|h|:)\s*(\d{1,2}|rưỡi)?\b/g, ' ')
    .replace(/\b(hai mươi mốt|hai mươi hai|hai mươi ba|mười một|mười hai|mười ba|mười bốn|mười lăm|mười sáu|mười bảy|mười tám|mười chín|hai mươi|một|hai|ba|bốn|tư|năm|sáu|bảy|tám|chín|mười)\s+giờ\s*(rưỡi|\d{1,2})?\b/g, ' ')
    .replace(/\b(sau|trong)\s+(\d+|một|hai|ba|bốn|năm|sáu|bảy|tám|chín|mười)\s+(phút|tiếng|giờ)\b/g, ' ')
    .replace(/^\s*(tôi|mình|cho tôi|cho mình|giúp tôi|giúp mình)\b/g, ' ')
    .replace(/\s+/g, ' ')
    .trim();
  if (!content) return '';
  return content.charAt(0).toUpperCase() + content.slice(1);
}

function parseReminderCommand(rawText, now = new Date()) {
  const text = clean(rawText);
  const daily = /(hằng ngày|hàng ngày|mỗi ngày)/.test(text);
  const tomorrow = /ngày mai/.test(text);
  let hour = null;
  let minute = 0;
  let repeat = daily ? 'daily' : 'once';
  let date = null;

  const relative = text.match(/(?:sau|trong)\s+(\d+|một|hai|ba|bốn|năm|sáu|bảy|tám|chín|mười)\s+(phút|tiếng|giờ)/)
    || text.match(/(\d+)\s+phút nữa/);

  if (relative) {
    const amount = toNumber(relative[1]);
    const unit = relative[2] || 'phút';
    const target = new Date(now.getTime() + amount * (unit === 'phút' ? 60000 : 3600000));
    hour = target.getHours();
    minute = target.getMinutes();
    date = target.toISOString().slice(0, 10);
    repeat = 'once';
  } else {
    let match = text.match(/(\d{1,2})\s*(?:giờ|h|:)\s*(\d{1,2}|rưỡi)?/);
    if (!match) {
      match = text.match(/(hai mươi mốt|hai mươi hai|hai mươi ba|mười một|mười hai|mười ba|mười bốn|mười lăm|mười sáu|mười bảy|mười tám|mười chín|hai mươi|một|hai|ba|bốn|tư|năm|sáu|bảy|tám|chín|mười)\s+giờ\s*(rưỡi|\d{1,2})?/);
    }
    if (match) {
      hour = toNumber(match[1]);
      minute = match[2] === 'rưỡi' ? 30 : (match[2] ? Number(match[2]) : 0);
      if (/(chiều|tối|đêm)/.test(text) && hour < 12) hour += 12;
      if (/trưa/.test(text) && hour < 11) hour += 12;
      if (tomorrow) {
        const target = new Date(now);
        target.setDate(target.getDate() + 1);
        date = target.toISOString().slice(0, 10);
      }
    }
  }

  const content = extractContent(text);
  if (hour === null || hour > 23 || minute > 59 || !content) return null;

  return {
    time: `${pad(hour)}:${pad(minute)}`,
    text: content,
    repeat,
    date,
    source: 'voice'
  };
}

if (typeof module !== 'undefined' && module.exports) {
  module.exports = { parseReminderCommand };
}
if (typeof window !== 'undefined') {
  window.parseReminderCommand = parseReminderCommand;
}
