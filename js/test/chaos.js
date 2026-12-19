'use strict';

/**
 * Seeded, reproducible flakiness (same idea as python/src/playground/chaos.py).
 * The roll depends on the GitHub run ID, run attempt and test ID, so a re-run rolls again.
 * Each test passes its own rate. Outside GitHub Actions the rate is 0; FLAKE_RATE, if set,
 * overrides every test's rate.
 */

// FNV-1a string hash -> 32-bit seed, then one step of mulberry32 -> [0, 1).
function seededRandom(text) {
  let h = 0x811c9dc5;
  for (let i = 0; i < text.length; i += 1) {
    h ^= text.charCodeAt(i);
    h = Math.imul(h, 0x01000193);
  }
  let t = (h + 0x6d2b79f5) >>> 0;
  t = Math.imul(t ^ (t >>> 15), t | 1);
  t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
  return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
}

function effectiveRate(rate) {
  if (process.env.FLAKE_RATE !== undefined) {
    return Number.parseFloat(process.env.FLAKE_RATE);
  }
  return process.env.GITHUB_ACTIONS === 'true' ? rate : 0;
}

function shouldFlake(testId, rate) {
  const runId = process.env.GITHUB_RUN_ID ?? 'local';
  const attempt = process.env.GITHUB_RUN_ATTEMPT ?? '1';
  return seededRandom(`${runId}:${attempt}:${testId}`) < effectiveRate(rate);
}

module.exports = { shouldFlake };
