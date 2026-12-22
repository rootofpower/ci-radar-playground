# ci-radar-playground

> ⚠️ **CI in this repository fails on purpose.**

This is the companion repository of [**ci-radar**](https://github.com/rootofpower/ci-radar),
a CI reliability service that classifies GitHub Actions failures as *system*, *flaky*,
*regression* or *config*. ci-radar needs real, varied CI history to work on, so this
repository produces it: every hour its workflows fail in different, controlled ways.

## Failure scenarios

| ci-radar class | Where | Mechanism | Rate per attempt |
|---|---|---|---|
| `flaky` | `python/` (pytest), `js/` (Jest), `java/` (Maven Surefire) | Three tests per stack fail at random, with different rates per test | 10%, 5%, 2% |
| `flaky` (in-job) | `java/` | Surefire re-runs a failed test once in the same job, producing `<flakyFailure>` / `<flakyError>` or `<rerunFailure>` / `<rerunError>` in the report | — |
| `system` (OOM) | job *Integration (memory-heavy)* | A container limited to 64 MiB reads `/dev/zero` until the kernel OOM killer stops it: **exit 137** | 15% |
| `system` (timeout) | job *Integration (slow external service)* | Waits for a service that never comes up and hits `timeout-minutes: 1` | 15% |
| `config` | workflow *Config check* (daily) | A deploy preflight requires a secret, `PLAYGROUND_DEPLOY_TOKEN`, that this repository does not have | 100% |
| `regression` | occasional pull requests | A PR introduces a real bug; its tests fail on every attempt | by hand |
| deployments (DORA) | — | Added with ci-radar Milestone 5 | — |

The three per-test rates are chosen around ci-radar's flip-rate threshold (0.1). A test
that fails at random with probability *p* has an expected flip rate of 2·*p*·(1−*p*):
about 0.18, 0.095 and 0.04 here. So the detector meets tests that are clearly above,
right at, and below the threshold.

With these rates, roughly a third of first attempts fail. After the automatic re-run, most
runs end green.

## How the randomness works

Each flaky test asks `should_flake(test_id, rate)` (see `python/src/playground/chaos.py`,
`java/src/test/.../Chaos.java`, `js/test/chaos.js`). The answer is random but
**reproducible**: it is derived from `GITHUB_RUN_ID`, `GITHUB_RUN_ATTEMPT` and the test ID.

- A **re-run** is a new attempt, so it rolls again and can pass. This is exactly the
  "failed, then passed on the same commit" signal that ci-radar uses to detect flaky tests.
- **Locally** (outside GitHub Actions) every rate is 0, so all tests pass.
- Set `FLAKE_RATE=1` to make every flaky test fail, or any value from 0.0 to 1.0 to override the rates.

The Java version hashes the seed text before seeding the random generator. Seeding
`java.util.Random` with `String.hashCode()` directly made re-runs repeat the first
result 99.9% of the time, because neighbouring seeds produce nearly identical first values.

## Automation

- **Schedule.** `CI` runs every hour at minute 17 (the top of the hour is GitHub's busiest
  time, so scheduled runs there start late). `Config check` runs daily.
- **Auto re-run.** When `CI` or `Config check` fails on its first attempt, the
  `Auto re-run` workflow re-runs the failed jobs once, as a developer would.
- **JUnit reports** are uploaded as artifacts (`junit-python`, `junit-java`, `junit-js`)
  and kept for 30 days. ci-radar downloads them.
- **Note:** GitHub disables scheduled workflows in public repositories after 60 days
  without activity. If the history stops, re-enable the workflows in the Actions tab.

## Run the tests locally

```bash
cd python && uv run pytest                       # Python 3.13 + uv
cd js && npm ci && npm test                      # Node.js 24
cd java && mvn verify                            # Java 21 + Maven
FLAKE_RATE=1 uv run pytest                       # see the flaky tests fail
```

## License

[Apache-2.0](LICENSE)
