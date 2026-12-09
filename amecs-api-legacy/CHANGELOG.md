# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.9.1] - 2026-12-09

### Fixed

- When using scrolling up or down for a key mapping, partial scroll amounts will now accumulate until they reach a full line.
  Previously every partial scroll amount would immediately trigger the key mapping, causing issues especially in Minecraft 26.3+.


## [1.9.0] - 2026-10-25

### Added

- Implement a config file `amecs_legacy_deprecation.properties` that is generated on the first warning
  and allows to set the reporting level.


## [1.8.3] - 2026-03-25

### Fixed

- Fixed Fabric API key mapping dependency on Minecraft 26.1.


## [1.8.2] - 2026-03-24

### Added

- Support for Minecraft 26.1


## [1.8.0] - 2026-01-25

### Deprecated

- This whole module is deprecated and has been split into separate modules.
  See [the migration doc](MIGRATION.md) for more information.
