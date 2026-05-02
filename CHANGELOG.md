## 0.1.0-SNAPSHOT - 2026-05-03

Initial project snapshot for the Java-based `ENGINE-X` chess engine prototype.

### Added

- Added console gameplay with SAN input

- Added a basic automated tests for rules, move generation, and edge cases.

### Notes

- Search evaluation is currently a placeholder random score inside `MinimaxSearchEngine`; ML-backed evaluation service integration is not implemented yet.
- The API specification remains a stub in `specs/ApiSpec.md`.
