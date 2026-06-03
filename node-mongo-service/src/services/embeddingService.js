const DIMENSIONS = 96;

const keywordGroups = [
  ['payment', 'card', 'invoice', 'billing', 'refund', 'charged', 'failed', 'transaction'],
  ['login', 'password', 'access', 'signin', 'sign', 'account', 'locked', 'authentication'],
  ['shipping', 'delivery', 'order', 'tracking', 'package', 'address'],
  ['bug', 'error', 'crash', 'broken', 'issue', 'problem'],
  ['subscription', 'plan', 'upgrade', 'renewal', 'cancel'],
];

function hashToken(token) {
  let hash = 2166136261;
  for (let index = 0; index < token.length; index += 1) {
    hash ^= token.charCodeAt(index);
    hash += (hash << 1) + (hash << 4) + (hash << 7) + (hash << 8) + (hash << 24);
  }
  return Math.abs(hash >>> 0);
}

export function createEmbedding(text) {
  const vector = new Array(DIMENSIONS).fill(0);
  const tokens = String(text || '')
    .toLowerCase()
    .replace(/[^a-z0-9\s]/g, ' ')
    .split(/\s+/)
    .filter(Boolean);

  tokens.forEach((token) => {
    vector[hashToken(token) % DIMENSIONS] += 1;
    keywordGroups.forEach((group, groupIndex) => {
      if (group.includes(token)) {
        vector[groupIndex] += 3;
      }
    });
  });

  const magnitude = Math.sqrt(vector.reduce((sum, value) => sum + value * value, 0)) || 1;
  return vector.map((value) => Number((value / magnitude).toFixed(6)));
}

export function cosineSimilarity(a, b) {
  if (!Array.isArray(a) || !Array.isArray(b) || a.length !== b.length) {
    return 0;
  }
  return a.reduce((sum, value, index) => sum + value * b[index], 0);
}
