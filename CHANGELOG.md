# Changelog

All notable changes to this project are documented here. Versions follow semantic versioning.

## [Unreleased]

### Added

- GitHub Actions build on every push and pull request, with the shaded jar as a build artifact.
- Tag-driven GitHub Releases that verify the tag matches `gradle.properties`.

## [1.0.0] - 2026-12-11

### Added

- Patrol detection via `CreatureSpawnEvent` with `SpawnReason.PATROL`, deduplicated per patrol.
- Configurable jumpscare: raid horn, MiniMessage title, subtitle, action bar, clickable coordinates,
  red boss bar, delayed elder guardian ghost, sculk shriek stinger, darkness, fake lightning and
  ominous particles.
- `GLOWING` on spawned raiders so the patrol captain is easy to find.
- `config.yml` with validation, `config-version` and MiniMessage placeholders.
- `/skarbowka reload`, `/skarbowka test`, `/skarbowka version` with permissions and tab completion.
- Semantic version in `gradle.properties`, Gradle wrapper, JUnit 5 test and `runServer` task.
