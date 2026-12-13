# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).


## [Unreleased]

### Fixed

- Fixed some key mappings not working when they share a key or mouse button with other key mappings.


## [1.6.7] - 2026-12-09

### Fixed

- When using scrolling up or down for a key mapping, partial scroll amounts will now accumulate until they reach a full line.
  Previously every partial scroll amount would immediately trigger the key mapping, causing issues especially in Minecraft 26.3+.


## [1.6.6] - 2026-10-25

### Fixed

- Fixed sort order of key bindings being messed up due to sorting issues. (#127)
- Fixed search bar not being centered when resizing the window. (#126)
- Fixed an issue with key mappings being released earlier than they are supposed to when tapping other modifiers. (#125)
- Re-enabled support for Controlling on Minecraft 26.1+.
- Fixed compatibility issues with JEI by introducing key mapping scopes.


## [1.6.5] - 2026-03-25

### Fixed

- Fixed another crash on Minecraft 26.1 because of a broken mixin.


## [1.6.4] - 2026-03-25

### Fixed

- Fixed Fabric API key mapping dependency on Minecraft 26.1.


## [1.6.3] - 2026-03-24

### Added

- Support for Minecraft 26.1

### Fixed

- Fixed a crash when comparing key modifier combinations with different internal lengths. (#112)


## [1.6.2] - 2026-03-16

### Fixed

- Fixed saved key modifiers not being read in correctly (issue #111).
  This caused key modifiers to revert back to the defaults on game restart.


## [1.6.1] - 2026-02-08

### Fixed

- Fixed some dependency issues

### Added

- Support for Minecraft 1.14.4 and 1.15.2 (carried over from 1.6.0)


## [1.6.0] - 2026-01-25

### Added

- Support for Minecraft 1.14.4 and 1.15.2

### Changed

- Refactored project structure
