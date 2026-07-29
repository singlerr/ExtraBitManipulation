#!/usr/bin/env bash
set -euo pipefail

bump="${1:-patch}"
branch="$(git branch --show-current)"

[[ "$bump" =~ ^(major|minor|patch)$ ]] || {
	echo "Usage: $0 [major|minor|patch]" >&2
	exit 1
}

[[ -n "$branch" ]] || {
	echo "Release must be created from a branch." >&2
	exit 1
}

[[ -z "$(git status --porcelain)" ]] || {
	echo "Working tree must be clean before releasing." >&2
	exit 1
}

current="$(sed -n 's/^mod_version=//p' gradle.properties)"
[[ "$current" =~ ^([0-9]+)\.([0-9]+)\.([0-9]+)(-[0-9A-Za-z.-]+)?$ ]] || {
	echo "Current mod_version is not semantic: $current" >&2
	exit 1
}

major="${BASH_REMATCH[1]}"
minor="${BASH_REMATCH[2]}"
patch="${BASH_REMATCH[3]}"

case "$bump" in
	major) version="$((major + 1)).0.0" ;;
	minor) version="${major}.$((minor + 1)).0" ;;
	patch) version="${major}.${minor}.$((patch + 1))" ;;
esac

tag="v${version}"

if git rev-parse --verify --quiet "refs/tags/$tag" >/dev/null ||
	git ls-remote --exit-code --tags origin "refs/tags/$tag" >/dev/null 2>&1; then
	echo "Tag already exists: $tag" >&2
	exit 1
fi

sed -i "s/^mod_version=.*/mod_version=${version}/" gradle.properties
git add gradle.properties
git commit -m "chore: release ${tag}"
git tag "$tag"
git push --atomic --set-upstream origin "HEAD:refs/heads/${branch}" "refs/tags/${tag}"

echo "Release workflow triggered for ${tag}."
