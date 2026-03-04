# Releasing imageboss-java

This document describes how to cut and publish a new release of `imageboss-java`.

## Prerequisites

- Java 17+ installed (recommended via [`asdf`](https://asdf-vm.com)):
  - `asdf plugin add java`
  - `asdf install java <vendor-version>`
  - `asdf local java <vendor-version>`
- Gradle (or Gradle wrapper) available.
- Git configured with access to the repository.
- Accounts and credentials:
  - Sonatype OSSRH account (`OSSRH_USERNAME`, `OSSRH_PASSWORD`).
  - GPG key for signing artifacts (`SIGNING_KEY`, `SIGNING_PASSWORD` exported as environment variables, ASCII-armored key for `SIGNING_KEY`).
  - GitHub CLI (`gh`) authenticated (`gh auth login`).

## One-command release

Use the `scripts/release.sh` script to bump the version, tag, push, and publish:

```bash
./scripts/release.sh patch   # or minor / major
```

What it does:

1. Verifies that the working tree is clean.
2. Computes the new version from the existing one in `build.gradle.kts` and the bump type.
3. Updates the version in `build.gradle.kts`.
4. Commits the change with a message like `release: vX.Y.Z`.
5. Creates a git tag `vX.Y.Z`.
6. Pushes the commit and tag.
7. Runs `./gradlew publish` to deploy to Maven Central (OSSRH).
8. Creates a GitHub Release `vX.Y.Z` with basic notes.

If any step fails, the script exits with a non-zero status so you can investigate before retrying.

## Manual release (optional)

If you prefer to perform the steps manually:

1. Edit `version` in `build.gradle.kts` to the new value (e.g. `0.2.0`).
2. Commit the change:

   ```bash
   git commit -am "release: v0.2.0"
   git tag v0.2.0
   git push origin main --tags
   ```

3. Publish artifacts:

   ```bash
   ./gradlew publish
   ```

4. Create a GitHub Release:

   ```bash
   gh release create v0.2.0 --generate-notes
   ```

## Notes

- The script and steps above assume `main` is the default branch.
- Make sure there are no references to previous versions left in docs before releasing.
- Always run tests locally before releasing:

  ```bash
  ./gradlew test
  ```

