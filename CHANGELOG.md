# Changelog

All notable changes to Spring Check are listed here. The project uses [semantic versioning](https://semver.org/); before 1.0, a minor version can add rules that find new problems in code that passed before.

## [0.2.0] - 2026-12-24

### Added

- `private-async`: `@Async` on a private method, which Spring ignores (#38, #42 by @mathadmkr).
- `missing-valid`: `@RequestBody` without `@Valid` or `@Validated` (#7, #18 by @JulianAscenzi).
- `request-mapping-any-method`: `@RequestMapping` on a method without `method`, which accepts every HTTP method (#24, #44 by @aaditya755).
- `open-requests`: `.anyRequest().permitAll()` leaving unmatched endpoints open (#12, #19 by @JulianAscenzi).
- `error-stacktrace`: `server.error.include-stacktrace=always` in properties or YAML (#25, #45 by @aaditya755).
- `spring-check:ignore` in a comment skips a line (#10, #20 by @JulianAscenzi).
- `--list-rules` prints every rule in alphabetical order without scanning (#28, #41 by @PiyushNile1509).
- The output shows the number of problems for each rule before the total (#21 by @almiyp).

### Fixed

- `system-out` now finds a print anywhere on a line, not only at the start, and ignores prints inside strings and comments (#8, #43 by @aaditya755).

## [0.1.0] - 2026-12-22

First release, with the `hardcoded-secret`, `field-injection`, `private-transactional`, `system-out` and `empty-catch` rules, and a GitHub Action.

[0.2.0]: https://github.com/Siddardha-CH/spring-check/compare/v0.1.0...v0.2.0
[0.1.0]: https://github.com/Siddardha-CH/spring-check/releases/tag/v0.1.0
