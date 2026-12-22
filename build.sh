#!/bin/sh
# Builds the current branch into the runnable folder (default: ../anathema 5.2.0-java21).
# Jars that this build does not produce (left by other branches) are moved to lib_other_branches/, never deleted.
# Usage: ./build.sh [target-folder]
set -e
ROOT="$(cd "$(dirname "$0")" && pwd)"
TARGET="${1:-$ROOT/../anathema 5.2.0-java21}"
GRADLE="${GRADLE:-$(command -v gradle || echo "$HOME/.sdkman/candidates/gradle/current/bin/gradle")}"
STAGE="$(mktemp -d)"
trap 'rm -rf "$STAGE"' EXIT

cd "$ROOT"
"$GRADLE" :Anathema:dist -PdistDir="$STAGE" --offline -q

mkdir -p "$TARGET/lib"
for jar in "$TARGET"/lib/*.jar; do
  [ -e "$jar" ] || continue
  if [ ! -e "$STAGE/lib/$(basename "$jar")" ]; then
    mkdir -p "$TARGET/lib_other_branches"
    mv "$jar" "$TARGET/lib_other_branches/"
    echo "moved aside: $(basename "$jar")"
  fi
done
cp -f "$STAGE"/lib/*.jar "$TARGET/lib/"
[ -e "$TARGET/run.sh" ] || printf '#!/bin/sh\ncd "$(dirname "$0")" && exec java -cp "lib/*" net.sf.anathema.AnathemaBootLoader "$@"\n' > "$TARGET/run.sh" && chmod +x "$TARGET/run.sh"
echo "Built $(git -C "$ROOT" branch --show-current) into $TARGET"
