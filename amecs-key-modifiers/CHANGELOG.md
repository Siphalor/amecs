# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).


## [Unreleased]

### Fixed

- Fixed key modifier combinations with the same modifiers but different internal lengths not being 
  equal. This could cause bindings to stop working when other mods had key mappings on the same 
  buttons, and caused key mappings without modifiers to be saved as if they were customized.

## [1.0.3] - 2026-10-25

### Fixed

- Re-enabled support for Controlling on Minecraft 26.1+.
- Fix incorrect `AmecsKeyModifierCombination#contains` check.
  This could result in key mappings being released earlier than they are supposed to when tapping other modifiers. (#125)


## [1.0.2] - 2026-03-24

### Added

- Support for Minecraft 26.1

### Fixed

- Fix key modifiers of modded key bindings not saving correctly.
- Fixed a crash when comparing key modifier combinations with different internal lengths.
  This can happen when the modifier combinations are constructed at different times during
  the modifier registration process. (#112)


## [1.0.1] - 2026-03-16

### Fixed

- Fixed persisted key modifiers in the new format not being read in correctly. (#111)
- Fixed legacy dummy mod being exposed as a Maven dependency.


## [1.0.0] - 2026-01-25

### Changed

- Extracted from the old Amecs' API library.
