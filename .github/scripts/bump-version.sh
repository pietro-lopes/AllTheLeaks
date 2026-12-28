#!/usr/bin/env bash
# Usage: bump-version.sh <minecraft version> <major|minor|patch|none>
# Raises the mod version in gradle.properties and turns the "## [Unreleased]" section of the changelog into the section
# of that version, with a new empty "## [Unreleased]" above it. With none both files stay as they are.
# Writes the section of the version to changelog.md and prints the version, without the part after the +.
set -euo pipefail

properties="versions/$1/gradle.properties"
changelog="versions/$1/CHANGELOG.md"
bump="$2"

fail() {
  echo "::error::$1" >&2
  exit 1
}

# Prints the text under a "## " heading
section() {
  awk -v heading="## $1" '
    { sub(/\r$/, "") }
    /^## / { found = ($0 == heading); next }
    found
  ' "$changelog"
}

version=$(sed -n 's/^mod_\{0,1\}[vV]ersion=\([^+[:space:]]*\).*/\1/p' "$properties")
[[ "$version" =~ ^([0-9]+)\.([0-9]+)\.([0-9]+)$ ]] || fail "The mod version \"$version\" in $properties is not like 1.2.3"
major=${BASH_REMATCH[1]} minor=${BASH_REMATCH[2]} patch=${BASH_REMATCH[3]}

case "$bump" in
  major) new="$((major + 1)).0.0" ;;
  minor) new="$major.$((minor + 1)).0" ;;
  patch) new="$major.$minor.$((patch + 1))" ;;
  none) new="$version" ;;
  *) fail "Unknown bump \"$bump\", use major, minor, patch or none" ;;
esac

if [ "$bump" != none ]; then
  section "[Unreleased]" | grep '[^[:space:]]' > /dev/null || fail "$changelog has no text under \"## [Unreleased]\""
  ! grep -qxF "## $new" "$changelog" || fail "$changelog already has \"## $new\""
  sed -i "s/^\(mod_\{0,1\}[vV]ersion=\)[^+[:space:]]*/\1$new/" "$properties"
  sed -i "s/^## \[Unreleased\]\$/## [Unreleased]\n\n## $new/" "$changelog"
fi

section "$new" > changelog.md
grep -q '[^[:space:]]' changelog.md || fail "$changelog has no text under \"## $new\""
echo "$new"
