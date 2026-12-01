#!/usr/bin/env bash
# sandbox-bootstrap.sh — rebuild the kosha sandbox toolchain in one call.
# Session-5 directive item 4. The sandbox is recycled between sessions;
# this script is the single source of truth for the toolchain, with
# pinned versions and SHA-256 checksums (no secrets; the GitHub token
# file under upload/ is the only credential and is NOT touched here).
#
# Rebuilds:
#   ~/jdk                       Temurin JDK 21 (api.adoptium.net pin)
#   ~/android-sdk               cmdline-tools + platforms;android-36 +
#                               build-tools;36.0.0 + platform-tools
#   ~/.gradle/init.d/mirror-for-sandbox.init.gradle
#                               sandbox-only mirror redirect (opt-in via
#                               KOSHA_SANDBOX_MIRROR=1; see file header)
#   ~/.kosha-bin/git-askpass-kosha
#                               askpass helper reading the uploaded token
#                               at call time (never copied elsewhere)
# Then verifies the build with a Gradle --version + a compile probe.
#
# Usage: tools/sandbox-bootstrap.sh [--clean]   (from the repo root)
set -euo pipefail

# ---- pins (version + SHA-256; re-verify when bumping either) --------
JDK_URL="https://api.adoptium.net/v3/binary/latest/21/ga/linux/x64/jdk/hotspot/normal/eclipse"
JDK_SHA256="bb8a93f9ae6e7a693b2b721e85dbeff26ae1a77447985a8d7afcdd9c7cf6222e"
CMDTOOLS_URL="https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip"
CMDTOOLS_SHA256="2d2d50857e4eb553af5a6dc3ad507a17adf43d115264b1afc116f95c92e5e258"
SDK_PLATFORM="platforms;android-36"
SDK_BUILD_TOOLS="build-tools;36.0.0"

WORK="$(mktemp -d /tmp/kosha-bootstrap.XXXXXX)"
trap 'rm -rf "$WORK"' EXIT

log() { printf '[bootstrap] %s\n' "$*"; }

# ---- clean mode ------------------------------------------------------
if [[ "${1:-}" == "--clean" ]]; then
    log "clean mode: removing ~/jdk, ~/android-sdk, ~/.gradle/init.d, caches kept"
    rm -rf ~/jdk ~/android-sdk ~/.gradle/init.d ~/.kosha-bin
fi

# ---- JDK 21 ----------------------------------------------------------
if [[ -x ~/jdk/bin/javac ]]; then
    log "JDK already present: $(~/jdk/bin/javac -version)"
else
    log "downloading JDK 21 (Temurin, pinned sha256)..."
    curl -sS -L --max-time 480 -o "$WORK/jdk.tar.gz" "$JDK_URL"
    echo "$JDK_SHA256  $WORK/jdk.tar.gz" | sha256sum --check --quiet
    mkdir -p ~/jdk
    tar -xzf "$WORK/jdk.tar.gz" -C ~/jdk --strip-components=1
    log "JDK installed: $(~/jdk/bin/javac -version)"
fi
export JAVA_HOME="$HOME/jdk"

# ---- Android SDK -----------------------------------------------------
if [[ -d ~/android-sdk/platforms/android-36 ]]; then
    log "SDK already present: $(ls ~/android-sdk/platforms)"
else
    log "downloading cmdline-tools (pinned sha256)..."
    curl -sS -L --max-time 240 -o "$WORK/cmdtools.zip" "$CMDTOOLS_URL"
    echo "$CMDTOOLS_SHA256  $WORK/cmdtools.zip" | sha256sum --check --quiet
    mkdir -p ~/android-sdk/cmdline-tools
    unzip -q -o "$WORK/cmdtools.zip" -d "$WORK"
    rm -rf ~/android-sdk/cmdline-tools/latest
    mv "$WORK/cmdline-tools" ~/android-sdk/cmdline-tools/latest
    log "accepting licences + installing $SDK_PLATFORM / $SDK_BUILD_TOOLS..."
    # Run installs in a detached background process with a log file: a
    # slow network must not be killed by the caller's timeout.
    ( yes 2>/dev/null | ~/android-sdk/cmdline-tools/latest/bin/sdkmanager --licenses > "$WORK/lic.log" 2>&1
      ~/android-sdk/cmdline-tools/latest/bin/sdkmanager "$SDK_PLATFORM" "$SDK_BUILD_TOOLS" "platform-tools" > "$WORK/sdk.log" 2>&1
      touch "$WORK/sdk.done" ) > /dev/null 2>&1 &
    SDKPID=$!
    while [[ ! -f "$WORK/sdk.done" ]]; do
        sleep 5
        kill -0 $SDKPID 2>/dev/null || break
    done
    wait $SDKPID 2>/dev/null || true
    [[ -d ~/android-sdk/platforms/android-36 ]] || { cat "$WORK/sdk.log" | tail -5; exit 1; }
    log "SDK installed: $(ls ~/android-sdk/platforms) + $(ls ~/android-sdk/build-tools)"
fi
export ANDROID_HOME="$HOME/android-sdk"

# ---- sandbox mirror init script (opt-in) -----------------------------
if [[ ! -f ~/.gradle/init.d/mirror-for-sandbox.init.gradle ]]; then
    mkdir -p ~/.gradle/init.d
    cat > ~/.gradle/init.d/mirror-for-sandbox.init.gradle <<'INIT'
// kosha sandbox-only mirror redirect (NOT part of the repo; lives in
// ~/.gradle/init.d). Active only when KOSHA_SANDBOX_MIRROR=1: rewrites
// mavenCentral's repo.maven.apache.org URL to the huaweicloud mirror so
// a rate-limited sandbox can resolve. Identical artefacts; Gradle
// verifies checksums on download. CI and all other machines resolve
// from the repository list in settings.gradle.kts untouched.
beforeSettings { settings ->
    if (System.getenv('KOSHA_SANDBOX_MIRROR') == '1') {
        settings.dependencyResolutionManagement.repositories.all { repo ->
            if (repo instanceof MavenArtifactRepository &&
                repo.url?.toString()?.contains('repo.maven.apache.org')) {
                repo.setUrl('https://repo.huaweicloud.com/repository/maven')
            }
        }
        settings.pluginManagement.repositories.all { repo ->
            if (repo instanceof MavenArtifactRepository &&
                repo.url?.toString()?.contains('repo.maven.apache.org')) {
                repo.setUrl('https://repo.huaweicloud.com/repository/maven')
            }
        }
    }
}
INIT
    log "mirror init script written (KOSHA_SANDBOX_MIRROR=1 to activate)"
else
    log "mirror init script already present"
fi

# ---- git askpass (token read at call time only) ----------------------
if [[ ! -x ~/.kosha-bin/git-askpass-kosha ]]; then
    mkdir -p ~/.kosha-bin
    cat > ~/.kosha-bin/git-askpass-kosha <<'ASKPASS'
#!/bin/sh
case "$1" in
  Username*) printf "x-access-token\n" ;;
  Password*) cat /home/z/my-project/upload/GitHub_token.txt ;;
  *) exit 1 ;;
esac
ASKPASS
    chmod 700 ~/.kosha-bin/git-askpass-kosha
    log "git askpass helper written (reads upload/GitHub_token.txt at call time)"
else
    log "git askpass helper already present"
fi

# ---- verification ----------------------------------------------------
log "verification: gradle wrapper + compile probe"
cd "$(dirname "$0")/.."
./gradlew --version --no-daemon --console=plain -q 2>/dev/null | head -1 || true
KOSHA_SANDBOX_MIRROR=1 ./gradlew :core-common:compileKotlin --no-daemon --console=plain --max-workers=1 > /dev/null
log "compile probe GREEN (:core-common:compileKotlin)"
log "bootstrap complete. Suggested env:"
log "  export JAVA_HOME=~/jdk ANDROID_HOME=~/android-sdk KOSHA_SANDBOX_MIRROR=1"
log "  export GIT_ASKPASS=$HOME/.kosha-bin/git-askpass-kosha"
