"""Deliberately flaky tests with different failure rates per attempt (10%, 5%, 2%).

The failure messages imitate common real-world causes of flakiness:
a timing budget, a race condition, and a network call inside a test.
"""

from playground.chaos import should_flake


def test_cache_warmup_is_fast():
    elapsed = 2.31 if should_flake("python.cache_warmup", 0.10) else 0.42
    assert elapsed < 2.0, f"cache warm-up took {elapsed:.2f}s, budget is 2.00s"


def test_worker_results_are_ordered():
    results = [1, 3, 2, 4] if should_flake("python.worker_order", 0.05) else [1, 2, 3, 4]
    assert results == sorted(results), "workers finished out of order"


def test_exchange_rate_client():
    if should_flake("python.exchange_rate", 0.02):
        raise ConnectionResetError(104, "Connection reset by peer")
