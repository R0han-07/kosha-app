#!/usr/bin/env bash
# Generates every module build.gradle.kts for PH-00-01.
# Usage: bash scripts/modules.sh
set -euo pipefail
cd "$(dirname "$0")/.."

# pure-Kotlin JVM modules (no Android framework)
jvm_module() {
  local dir="$1" ns="$2"
  cat > "$dir/build.gradle.kts" <<EOF
plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    testImplementation(libs.junit)
}
EOF
}

# Android library modules
android_lib() {
  local dir="$1" ns="$2"
  cat > "$dir/build.gradle.kts" <<EOF
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "$ns"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    testImplementation(libs.junit)
}
EOF
}

jvm_module core/common "com.roshansahu.kosha.core.common"
jvm_module core/model "com.roshansahu.kosha.core.model"
jvm_module core/domain "com.roshansahu.kosha.core.domain"

android_lib core/data "com.roshansahu.kosha.core.data"
android_lib core/database "com.roshansahu.kosha.core.database"
android_lib core/security "com.roshansahu.kosha.core.security"
android_lib core/files "com.roshansahu.kosha.core.files"

# core-ui needs Compose
cat > core/ui/build.gradle.kts <<'EOF'
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.roshansahu.kosha.core.ui"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    api(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    debugImplementation(libs.compose.ui.tooling)
    implementation(libs.compose.ui.tooling.preview)
    testImplementation(libs.junit)
}
EOF

for f in library editor search files security settings tools capture; do
  android_lib "feature/$f" "com.roshansahu.kosha.feature.$f"
done

# :app — the composition root
cat > app/build.gradle.kts <<'EOF'
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.roshansahu.kosha"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.roshansahu.kosha"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0-dev"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    testImplementation(libs.junit)
}
EOF

# Manifests for Android modules (agp requires one)
manifest_android() {
  local dir="$1" ns="$2"
  mkdir -p "$dir/src/main"
  cat > "$dir/src/main/AndroidManifest.xml" <<EOF
<manifest xmlns:android="http://schemas.android.com/apk/res/android" />
EOF
}

for d in core/data core/database core/security core/files core/ui; do
  manifest_android "$d" ""
done
for d in feature/library feature/editor feature/search feature/files feature/security feature/settings feature/tools feature/capture; do
  manifest_android "$d" ""
done

# app manifest with launcher (minimal, real)
mkdir -p app/src/main
cat > app/src/main/AndroidManifest.xml <<'EOF'
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application
        android:allowBackup="false"
        android:label="Kosha"
        android:supportsRtl="true"
        android:theme="@android:style/Theme.Material.Light.NoActionBar">
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
EOF

echo "modules generated"
