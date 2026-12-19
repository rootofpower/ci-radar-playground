"""Seeded, reproducible flakiness.

A "flaky" test calls `should_flake(test_id, rate)`. The answer is random but
reproducible: it depends only on the GitHub run ID, the run attempt and the test ID.
A re-run of the same commit (new attempt) rolls again and can pass, which is exactly
the signal ci-radar uses to detect flakiness.

Each test has its own rate, so the flip-rate detector sees tests well above, near and
below its threshold. Outside GitHub Actions the rate is 0, so local runs are green.
FLAKE_RATE (0.0-1.0), if set, overrides every test's rate.
"""

import os
import random


def effective_rate(rate: float) -> float:
    override = os.environ.get("FLAKE_RATE")
    if override is not None:
        return float(override)
    return rate if os.environ.get("GITHUB_ACTIONS") == "true" else 0.0


def should_flake(test_id: str, rate: float) -> bool:
    run_id = os.environ.get("GITHUB_RUN_ID", "local")
    attempt = os.environ.get("GITHUB_RUN_ATTEMPT", "1")
    rng = random.Random(f"{run_id}:{attempt}:{test_id}")  # noqa: S311 - not crypto
    return rng.random() < effective_rate(rate)
