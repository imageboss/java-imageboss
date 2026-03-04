# Releasing imageboss-java

This document describes how to cut and publish a new release of `imageboss-java`.

## Prerequisites

- **Java 17+** installed (recommended via [`asdf`](https://asdf-vm.com)):
  - `asdf plugin add java`
  - `asdf install java <vendor-version>`
  - `asdf local java <vendor-version>`
- Gradle or the Gradle wrapper available.
- Git configured with access to the repository.
- **Sonatype Central Portal**:
  - Central Portal account and verified `me.imageboss` namespace (see [Central Portal registration docs](https://central.sonatype.org/register/central-portal/)).
  - A Portal publishing token (username + password) created in the Central Portal UI.
- GPG key for signing artifacts (`SIGNING_KEY`, `SIGNING_PASSWORD` exported as environment variables, ASCII-armored key for `SIGNING_KEY`). See [GPG requirements](https://central.sonatype.org/publish/requirements/gpg/).
- GitHub CLI (`gh`) authenticated (`gh auth login`).

### Required environment variables

Before running a release, export:

```bash
export CENTRAL_PORTAL_USERNAME='your-portal-token-username'
export CENTRAL_PORTAL_PASSWORD='your-portal-token-password'
export SIGNING_KEY='-----BEGIN PGP PRIVATE KEY BLOCK-----...'
export SIGNING_PASSWORD='your-gpg-passphrase'
```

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
7. Runs `./gradlew publishAggregationToCentralPortal` to upload a deployment to the Sonatype Central Portal using the configured token.
8. Creates a GitHub Release `vX.Y.Z` with basic notes.
9. You then complete the publishing step in the Central Portal UI (because `publishingType = USER_MANAGED`).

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

3. Publish artifacts via the Central Portal:

   ```bash
   ./gradlew publishAggregationToCentralPortal
   # then go to https://central.sonatype.com/ and publish the deployment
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

