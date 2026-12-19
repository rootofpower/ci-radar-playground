'use strict';

const { cartTotal } = require('../src/cart');

describe('cartTotal', () => {
  test('sums price times quantity', () => {
    expect(cartTotal([
      { priceCents: 250, quantity: 2 },
      { priceCents: 100, quantity: 1 },
    ])).toBe(600);
  });

  test('empty cart is zero', () => {
    expect(cartTotal([])).toBe(0);
  });

  test('rejects a non-positive quantity', () => {
    expect(() => cartTotal([{ priceCents: 100, quantity: 0 }])).toThrow(RangeError);
  });
});
