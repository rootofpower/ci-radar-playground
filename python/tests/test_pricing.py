import pytest

from playground.pricing import apply_discount, split_bill


def test_discount_rounds_down_to_a_cent():
    assert apply_discount(999, 15) == 849


def test_zero_and_full_discount():
    assert apply_discount(1000, 0) == 1000
    assert apply_discount(1000, 100) == 0


def test_discount_out_of_range_is_rejected():
    with pytest.raises(ValueError, match="between 0 and 100"):
        apply_discount(1000, 101)


def test_split_bill_sums_to_total():
    shares = split_bill(1000, 3)
    assert shares == [334, 333, 333]
    assert sum(shares) == 1000


def test_split_bill_needs_people():
    with pytest.raises(ValueError, match="positive"):
        split_bill(1000, 0)
