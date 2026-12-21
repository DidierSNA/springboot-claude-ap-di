#!/usr/bin/env bash
# Generates a Spring Boot project with the official Spring Initializr (https://start.spring.io)
# and extracts it into the target directory (default: current directory = workspace).
#
# Usage: create_project.sh [--jpa] [--web-ui] [--target DIR] [--boot VERSION] [--extra-deps dep1,dep2]
#   --jpa         add persistence (Spring Data JPA + Hibernate + PostgreSQL driver). Only on demand.
#   --web-ui      add Thymeleaf (Spring MVC monolith with server-side views)
#   --target DIR  workspace directory; its name becomes the Maven artifactId (default: $PWD)
#   --boot VER    force a Spring Boot version (default: newest stable >= 4.1.2 from start.spring.io)
#   --extra-deps  extra Initializr dependency ids, comma separated
set -euo pipefail

GROUP_ID="dev.didier.course.cloud.springboot"
JAVA_VERSION="21"
MIN_BOOT="4.1.2"
BASE_DEPS="web,validation,springdoc-openapi,devtools,actuator"
JPA=false
WEB_UI=false
TARGET="$PWD"
BOOT=""
EXTRA=""

while [[ $# -gt 0 ]]; do
  case "$1" in
    --jpa) JPA=true; shift ;;
    --web-ui) WEB_UI=true; shift ;;
    --target) TARGET="$2"; shift 2 ;;
    --boot) BOOT="$2"; shift 2 ;;
    --extra-deps) EXTRA="$2"; shift 2 ;;
    *) echo "Unknown option: $1" >&2; exit 2 ;;
  esac
done

mkdir -p "$TARGET"
TARGET="$(cd "$TARGET" && pwd)"
ARTIFACT_ID="$(basename "$TARGET")"

# Java package segment derived from the artifactId: lowercase, only [a-z0-9],
# prefixed with "_" when it starts with a digit (e.g. 2-spring-di -> _2springdi).
PKG_SEGMENT="$(echo "$ARTIFACT_ID" | tr '[:upper:]' '[:lower:]' | tr -cd 'a-z0-9')"
[[ "$PKG_SEGMENT" =~ ^[0-9] ]] && PKG_SEGMENT="_${PKG_SEGMENT}"
PACKAGE="${GROUP_ID}.${PKG_SEGMENT}.app"

META="$(curl -fsSL -H 'Accept: application/vnd.initializr.v2.2+json' https://start.spring.io)"

if [[ -z "$BOOT" ]]; then
  BOOT="$(python3 -c '
import json, sys
d = json.loads(sys.stdin.read())
minv = tuple(int(x) for x in sys.argv[1].split("."))
def key(v): return tuple(int(x) for x in v.split(".")[:3])
stable = [v["id"] for v in d["bootVersion"]["values"]
          if v["id"].replace(".", "").isdigit()]
ok = sorted((v for v in stable if key(v) >= minv), key=key)
print(ok[-1] if ok else "")
' "$MIN_BOOT" <<<"$META")"
  [[ -n "$BOOT" ]] || { echo "No stable Spring Boot >= $MIN_BOOT on start.spring.io" >&2; exit 1; }
fi

python3 -c '
import json, sys
d = json.loads(sys.stdin.read())
j = [v["id"] for v in d["javaVersion"]["values"]]
if sys.argv[1] not in j: sys.exit("Java %s not offered by start.spring.io (offers %s)" % (sys.argv[1], j))
' "$JAVA_VERSION" <<<"$META"

DEPS="$BASE_DEPS"
$JPA && DEPS="$DEPS,data-jpa,postgresql"
$WEB_UI && DEPS="$DEPS,thymeleaf"
[[ -n "$EXTRA" ]] && DEPS="$DEPS,$EXTRA"

TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT

curl -fsSL -o "$TMP/project.zip" https://start.spring.io/starter.zip \
  -d type=maven-project -d language=java \
  -d bootVersion="$BOOT" -d javaVersion="$JAVA_VERSION" \
  -d packaging=jar -d configurationFileFormat=properties \
  -d groupId="$GROUP_ID" -d artifactId="$ARTIFACT_ID" -d name="$ARTIFACT_ID" \
  -d description="Spring Boot project $ARTIFACT_ID" \
  -d packageName="$PACKAGE" -d dependencies="$DEPS"

mkdir -p "$TMP/x"
unzip -q "$TMP/project.zip" -d "$TMP/x"

# Copy into the workspace without overwriting files that already exist (CLAUDE.md, .claude/, etc.).
( cd "$TMP/x" && find . -type f ) | while read -r f; do
  dest="$TARGET/${f#./}"
  if [[ -e "$dest" ]]; then
    echo "skip (exists): ${f#./}"
  else
    mkdir -p "$(dirname "$dest")"
    cp -p "$TMP/x/$f" "$dest"
  fi
done
chmod +x "$TARGET/mvnw" 2>/dev/null || true

BASE_DIR="src/main/java/$(echo "$PACKAGE" | tr '.' '/')"
for p in models dto mappers repositories services services/impl controllers exceptions; do
  mkdir -p "$TARGET/$BASE_DIR/$p"
done
if $WEB_UI; then
  mkdir -p "$TARGET/src/main/resources/templates/layouts" \
           "$TARGET/src/main/resources/templates/fragments" \
           "$TARGET/src/main/resources/static/css"
fi

JAVA_LOCAL="$(java -version 2>&1 | head -1 | sed -E 's/.*version "([0-9]+).*/\1/' || true)"

cat <<EOF
OK
artifactId:   $ARTIFACT_ID
groupId:      $GROUP_ID
package:      $PACKAGE
springBoot:   $BOOT
java:         $JAVA_VERSION (local JDK: ${JAVA_LOCAL:-not found})
dependencies: $DEPS
sources:      $BASE_DIR
EOF
if [[ -n "$JAVA_LOCAL" && "$JAVA_LOCAL" -lt "$JAVA_VERSION" ]]; then
  echo "WARNING: local JDK $JAVA_LOCAL < $JAVA_VERSION; ./mvnw will fail to compile until JDK $JAVA_VERSION is installed/selected."
fi
