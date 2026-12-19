'use strict';

/** Cart total in integer cents. The interesting part is the tests, not the code. */
function cartTotal(items) {
  return items.reduce((sum, { priceCents, quantity }) => {
    if (!Number.isInteger(quantity) || quantity <= 0) {
      throw new RangeError(`invalid quantity: ${quantity}`);
    }
    return sum + priceCents * quantity;
  }, 0);
}

module.exports = { cartTotal };
