#!/usr/bin/env bash
#
# setup.sh — turn this template into your app (run once, on macOS or Linux).
#
# Usage: ./setup.sh --name "My App" --id com.example.myapp
#
# Changes the display name, the namespace and application id, the project, theme and
# Application class names, and moves the source packages. The Syzygy library names stay.

set -euo pipefail
export LC_ALL=C

OLD_ID="com.syzygyhub.base"
OLD_PATH="com/syzygyhub/base"
OLD_NAME="SyzygyBase"

usage() {
    echo "Usage: $0 --name \"My App\" --id com.example.myapp" >&2
    exit 1
}

fail() {
    echo "Error: $1" >&2
    exit 1
}

NAME=""
ID=""
while [[ $# -gt 0 ]]; do
    case "$1" in
        --name) [[ $# -ge 2 ]] || usage; NAME="$2"; shift 2 ;;
        --id) [[ $# -ge 2 ]] || usage; ID="$2"; shift 2 ;;
        *) usage ;;
    esac
done
[[ -n "$NAME" && -n "$ID" ]] || usage

NAME_RE='^[A-Za-z][A-Za-z0-9 ]{0,39}$'
ID_RE='^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$'
[[ "$NAME" =~ $NAME_RE && "$NAME" != *" " ]] ||
    fail "--name must start with a letter and use only letters, digits and spaces (40 at most)."
[[ "$ID" =~ $ID_RE ]] || fail "--id must look like com.example.myapp (lower case, at least two parts)."
[[ ".$ID." != *.syzygy.* && ".$ID." != *.syzygyhub.* ]] || fail "--id must not use a Syzygy package."
[[ "$ID" != *syzygybase* ]] || fail "--id must not contain the template's name."

KEYWORDS=" abstract as assert boolean break byte case catch char class const continue default do double else
 enum extends false final finally float for fun goto if implements import in instanceof int interface is long
 native new null object package private protected public return short static strictfp super switch synchronized
 this throw throws transient true try typealias typeof val var void volatile when while "
KEYWORDS="${KEYWORDS//$'\n'/}"
IFS=. read -r -a PARTS <<< "$ID"
for PART in "${PARTS[@]}"; do
    [[ "$KEYWORDS" != *" $PART "* ]] || fail "--id part '$PART' is a Java or Kotlin keyword."
done

# "my app" -> "MyApp", for class, theme and project names.
PASCAL="$(echo "$NAME" | awk '{ for (i = 1; i <= NF; i++) printf "%s%s", toupper(substr($i, 1, 1)), substr($i, 2) }')"
LOWER="$(echo "$PASCAL" | tr '[:upper:]' '[:lower:]')"
[[ "$LOWER" != *syzygybase* ]] || fail "--name must differ from the template's."
PACKAGE_RE='^syzygy(foundation|core|services|ui|ai)(android)?(testing)?$'
[[ ! "$LOWER" =~ $PACKAGE_RE ]] || fail "--name \"$NAME\" collides with a Syzygy package"

cd "$(dirname "${BASH_SOURCE[0]}")"

[[ -d "app/src/main/java/$OLD_PATH" ]] ||
    fail "app/src/main/java/$OLD_PATH not found. setup.sh has already been run, or the layout changed."

# Check every expected pattern before changing anything.
expect() {
    grep -qF -- "$2" "$1" 2>/dev/null || fail "expected '$2' in $1. Nothing was changed."
}
MAIN="app/src/main"
APP_CLASS="$MAIN/java/$OLD_PATH/${OLD_NAME}Application.kt"
expect app/build.gradle.kts "namespace = \"$OLD_ID\""
expect app/build.gradle.kts "applicationId = \"$OLD_ID\""
expect settings.gradle.kts "rootProject.name = \"$OLD_NAME\""
expect "$MAIN/res/values/strings.xml" "<string name=\"app_name\">$OLD_NAME</string>"
expect "$MAIN/res/values/themes.xml" "Theme.$OLD_NAME"
expect "$MAIN/res/values-night/themes.xml" "Theme.$OLD_NAME"
expect "$MAIN/AndroidManifest.xml" ".${OLD_NAME}Application"
expect "$MAIN/AndroidManifest.xml" "@style/Theme.$OLD_NAME"
expect "$APP_CLASS" "class ${OLD_NAME}Application"

# Portable in-place edit: BSD and GNU sed disagree about -i.
edit() {
    local file="$1"
    shift
    local tmp
    tmp="$(mktemp)"
    sed "$@" "$file" > "$tmp"
    cat "$tmp" > "$file"
    rm -f "$tmp"
}

# Keeps imports in ktlint's order after the package name changes.
sort_imports() {
    local tmp
    tmp="$(mktemp)"
    awk '
        function key(line,    path) {
            path = substr(line, 8)
            if (path ~ /^java\./) return "1" path
            if (path ~ /^javax\./) return "2" path
            if (path ~ /^kotlin\./) return "3" path
            return "0" path
        }
        function flush(    i, j, line) {
            for (i = 2; i <= n; i++) {
                line = block[i]
                for (j = i - 1; j >= 1 && key(block[j]) > key(line); j--) block[j + 1] = block[j]
                block[j + 1] = line
            }
            for (i = 1; i <= n; i++) print block[i]
            n = 0
        }
        /^import / { block[++n] = $0; next }
        { flush(); print }
        END { flush() }
    ' "$1" > "$tmp"
    cat "$tmp" > "$1"
    rm -f "$tmp"
}

ID_PATTERN="${OLD_ID//./\\.}"

edit settings.gradle.kts -e "s/rootProject.name = \"$OLD_NAME\"/rootProject.name = \"$PASCAL\"/"
edit app/build.gradle.kts -e "s/$ID_PATTERN/$ID/g"
edit "$MAIN/res/values/strings.xml" -e "s|<string name=\"app_name\">$OLD_NAME</string>|<string name=\"app_name\">$NAME</string>|"

while IFS= read -r FILE; do
    edit "$FILE" \
        -e "s/$ID_PATTERN/$ID/g" \
        -e "s/${OLD_NAME}Application/${PASCAL}Application/g" \
        -e "s/Theme\.$OLD_NAME/Theme.$PASCAL/g"
    case "$FILE" in *.kt) sort_imports "$FILE" ;; esac
done < <(find app/src -type f \( -name '*.kt' -o -name '*.xml' \))

mv "$APP_CLASS" "$MAIN/java/$OLD_PATH/${PASCAL}Application.kt"

NEW_PATH="${ID//.//}"
for ROOT in app/src/*/java; do
    [[ -d "$ROOT/$OLD_PATH" ]] || continue
    mkdir -p "$ROOT/$NEW_PATH"
    cp -R "$ROOT/$OLD_PATH/." "$ROOT/$NEW_PATH/"
    rm -rf "${ROOT:?}/$OLD_PATH"
    rmdir "$ROOT/com/syzygyhub" "$ROOT/com" 2>/dev/null || true
done

if grep -rniE "$OLD_NAME|$ID_PATTERN" app/src app/build.gradle.kts settings.gradle.kts; then
    fail "old names remain (listed above)."
fi

echo "Done: \"$NAME\" ($ID). Next: ./gradlew build"
