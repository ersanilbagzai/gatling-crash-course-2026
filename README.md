# Gatling Crash Course For Beginners (2026)

Code for the video. Gatling **3.16.1**, Java DSL, Maven wrapper, JDK 21 (11–25 work).
Based on Gatling's official demo [`gatling/gatling-maven-plugin-demo-java`](https://github.com/gatling/gatling-maven-plugin-demo-java) at commit `86b2a92`.

**Cheat sheet:** every command and code pattern from the video on two pages: [docs/gatling_cheat_sheet.pdf](docs/gatling_cheat_sheet.pdf)

## Checkpoints (git tags)

| Tag | Chapter | What changed |
|---|---|---|
| `ch05-setup` | 5 | The official demo as is |
| `ch06-first-run` | 6 | `ShopSimulation.java` (a copy of `BasicSimulation`) |
| `ch09-checks` | 9 | `BasicSimulation`: `status().is(200)` and `jsonPath("$.sessionId").exists()` |
| `ch10-journey` | 10 | Shop journey: Session, Search products, Get product, `pause(1, 3)` |
| `ch11-correlation` | 11 | `saveAs("productId")` and `#{productId}` |
| `ch12-feeder` | 12 | `data/search.csv` feeder, `.circular()` |
| `ch14-injection` | 14 | `constantUsersPerSec(...)` from `-DusersPerSec` / `-Dduration` |
| `ch16-final` | 16 | p95 assertion and a GitHub Actions job (manual trigger) |

Jump to one: `git checkout ch10-journey`

## Run it

You start on `main`, which is the official demo (`ch05-setup`). The finished code is on the `complete` branch and the `ch16-final` tag.

macOS / Linux:

```bash
./mvnw gatling:test -Dgatling.simulationClass=example.BasicSimulation
# from ch14-injection on: the shop journey with a load shape
./mvnw gatling:test -Dgatling.simulationClass=example.ShopSimulation -DusersPerSec=2 -Dduration=60
```

Windows cmd (not tested in the video):

```bat
mvnw.cmd gatling:test -Dgatling.simulationClass=example.ShopSimulation -DusersPerSec=2 -Dduration=60
```

PowerShell (not tested; quote the dotted flag, or Maven says `Unknown lifecycle phase`):

```powershell
.\mvnw.cmd gatling:test "-Dgatling.simulationClass=example.ShopSimulation" "-DusersPerSec=2" "-Dduration=60"
```

The report is in `target/gatling/<simulation>-<timestamp>/index.html`.

## Be kind to the demo API

`https://api-ecomm.gatling.io` is Gatling's public demo.
**Max 2 users/s (open) or 5 at once (closed).** Run stress, spike and soak tests only against an app you own.
