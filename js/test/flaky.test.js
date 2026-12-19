'use strict';

// Deliberately flaky tests with different failure rates per attempt (10%, 5%, 2%).
const { shouldFlake } = require('./chaos');

describe('checkout (flaky on purpose)', () => {
  test('price service answers within budget', () => {
    const elapsedMs = shouldFlake('js.price_service_latency', 0.10) ? 1240 : 85;
    expect(elapsedMs).toBeLessThan(1000);
  });

  test('stock update events arrive in order', () => {
    const events = shouldFlake('js.event_order', 0.05) ? [1, 3, 2] : [1, 2, 3];
    expect(events).toEqual([1, 2, 3]);
  });

  test('payment sandbox is reachable', () => {
    if (shouldFlake('js.payment_sandbox', 0.02)) {
      const error = new Error('connect ECONNREFUSED 127.0.0.1:4010');
      error.code = 'ECONNREFUSED';
      throw error;
    }
  });
});
