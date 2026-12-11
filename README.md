# SkarbowkaNotifier

PaperMC plugin that detects a pillager patrol spawn and scares every nearby player with a coordinated
jumpscare. "Skarbówka" is the house name for those patrols. The plugin also tells you where the patrol
is, so you can go kill the captain for the ominous bottle / Bad Omen.

Requires **Paper 26.3** and **Java 25**. Not Folia-compatible.

## Install

```sh
./gradlew build
```

Copy `build/libs/skarbowka-notifier-<version>-all.jar` into the server's `plugins/` folder and start the
server. Edit `plugins/SkarbowkaNotifier/config.yml`, then run `/skarbowka reload`.

## Commands

| Command | Permission | Description |
| --- | --- | --- |
| `/skarbowka reload` | `skarbowka.reload` (op) | Reload `config.yml` |
| `/skarbowka test` | `skarbowka.test` (op) | Fire the jumpscare at your location, without waiting for a patrol |
| `/skarbowka toggle` | `skarbowka.toggle` (op) | Enable or disable all notifications globally |
| `/skarbowka version` | `skarbowka.use` (everyone) | Print the plugin version |

`skarbowka.notify` defaults to true. Set it to false for a player to opt out of notifications.

## What happens on a patrol

`CreatureSpawnEvent` with `SpawnReason.PATROL` fires once per patrol member, so the plugin collapses
those events into one alert (`suppress-seconds`, `suppress-radius`) and sends:

- `EVENT_RAID_HORN` at the configured volume and pitch, in `SoundCategory.HOSTILE`.
- A MiniMessage title, subtitle, action bar, chat message and a red notched boss bar. The chat message
  is clickable and copies the patrol coordinates.
- `showElderGuardian(false)`: the vanilla elder guardian ghost and its curse sound, slightly delayed.
- A second stinger sound (`block.sculk_shrieker.shriek` by default).
- `DARKNESS` on nearby players, and fake lightning plus ominous particles at the patrol.
- `GLOWING` on every spawned raider, so the patrol and its captain are easy to find.

Text uses MiniMessage tags such as `<bold>` and `<gradient:#ff2020:#600000>`, with placeholders
`{coords}`, `{world}`, `{distance}`, `{count}`. Sounds are registry keys like `event.raid.horn` or
`minecraft:event.raid.horn`. Particles are registry keys such as `ominous_spawning`; an empty value
disables particles. Every effect is toggleable in `config.yml`.

## Config

`config.yml` is versioned with `config-version`. Unknown sound keys, particle keys, sound categories
and out-of-range numbers fall back to defaults with a warning in the server log. Invalid MiniMessage
markup falls back to plain text. Set `debug: true` to log detected patrols and player counts.
`enabled` is the global switch, persisted by `/skarbowka toggle`; saving the config drops hand-written
comments in that file.

## Development

```sh
./gradlew build      # compile, test, build the shaded jar
./gradlew test       # JUnit 5 tests for the patrol deduplication logic
./gradlew runServer  # Paper 26.3 test server with the plugin loaded
```

The version lives in `gradle.properties` and is expanded into `plugin.yml` at build time. Releases
follow semantic versioning; see `CHANGELOG.md`.

## CI and releasing

`.github/workflows/build.yml` runs `./gradlew build` on every push and pull request with Java 25, then
uploads the shaded jar as a build artifact. It starts working as soon as the repo is pushed to GitHub
with Actions enabled. No secrets or manual setup are needed.

`.github/workflows/release.yml` runs when a `v*` tag is pushed. It verifies that the tag matches the
version in `gradle.properties`, builds the jar and creates a GitHub Release with the jar attached and
release notes generated from commit messages.

To release a new version:

1. Merge the changes with Conventional Commits messages.
2. Set `version=X.Y.Z` in `gradle.properties` and add a `CHANGELOG.md` section, then commit as
   `chore(release): bump version to X.Y.Z`.
3. Push the commits, then run `git tag vX.Y.Z` and `git push origin vX.Y.Z`.

The tag must equal `v` plus the `gradle.properties` version, or the release workflow fails.
