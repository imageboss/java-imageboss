#!/usr/bin/env bash
set -euo pipefail

if [ $# -ne 1 ]; then
  echo "Usage: $0 <patch|minor|major>"
  exit 1
fi

BUMPTYPE="$1"

if ! git diff --quiet || ! git diff --cached --quiet; then
  echo "Working tree is not clean. Commit or stash changes before releasing."
  exit 1
fi

if [ ! -f build.gradle.kts ]; then
  echo "build.gradle.kts not found. Run from the project root."
  exit 1
fi

CURRENT_VERSION=$(grep '^version\s*=' build.gradle.kts | sed -E 's/version\s*=\s*"(.*)"/\1/')
BASE_VERSION="${CURRENT_VERSION%-SNAPSHOT}"

IFS='.' read -r MAJOR MINOR PATCH <<< "$BASE_VERSION"

case "$BUMPTYPE" in
  patch)
    PATCH=$((PATCH + 1))
    ;;
  minor)
    MINOR=$((MINOR + 1))
    PATCH=0
    ;;
  major)
    MAJOR=$((MAJOR + 1))
    MINOR=0
    PATCH=0
    ;;
  *)
    echo "Unknown bump type: $BUMPTYPE (expected patch|minor|major)"
    exit 1
    ;;
esac

NEW_VERSION="${MAJOR}.${MINOR}.${PATCH}"

echo "Current version: $CURRENT_VERSION"
echo "New version:     $NEW_VERSION"

sed -i.bak -E "s/version\s*=\s*\"[^\"]+\"/version = \"$NEW_VERSION\"/" build.gradle.kts
rm build.gradle.kts.bak

# Keep README dependency snippet in sync with the new version, if it references the old one.
if [ -f README.md ]; then
  sed -i.bak -E "s/${CURRENT_VERSION//./\\.}/${NEW_VERSION//./\\.}/g" README.md || true
  rm README.md.bak
fi

git add build.gradle.kts
git add README.md 2>/dev/null || true
git commit -m "release: v${NEW_VERSION}"
git tag "v${NEW_VERSION}"

git push origin HEAD
git push origin "v${NEW_VERSION}"

if [ -x "./gradlew" ]; then
  ./gradlew publishAggregationToCentralPortal
else
  gradle publishAggregationToCentralPortal
fi

if command -v gh >/dev/null 2>&1; then
  gh release create "v${NEW_VERSION}" --generate-notes || true
fi

echo "Release v${NEW_VERSION} completed."

