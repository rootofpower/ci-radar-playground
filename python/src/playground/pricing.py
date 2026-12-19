"""Money helpers. Amounts are integer cents to avoid float rounding."""


def apply_discount(price_cents: int, percent: int) -> int:
    """Return the price after a percentage discount, rounded down to a cent."""
    if not 0 <= percent <= 100:
        raise ValueError(f"discount must be between 0 and 100, got {percent}")
    return price_cents * (100 - percent) // 100


def split_bill(total_cents: int, people: int) -> list[int]:
    """Split a bill so that shares differ by at most one cent and sum to the total."""
    if people <= 0:
        raise ValueError("people must be positive")
    base, remainder = divmod(total_cents, people)
    return [base + 1 if i < remainder else base for i in range(people)]
