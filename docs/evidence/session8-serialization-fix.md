# Session 8 — Room schema-export AbstractMethodError: root cause + fix

## Root cause (D-212)
KSP1 loads the app classpath and the annotation-processor classpath
in ONE JVM. `androidx.savedstate-android 1.3.2` (pulled by
compose.ui 1.11.4 -> runtime-saveable-android) declares
kotlinx-serialization-core 1.7.3; Room 2.8.5's processor path
resolves 1.8.1 (its compile target). 1.7.3's
GeneratedSerializer.typeParametersSerializers() is ABSTRACT; 1.8.1
made it a DEFAULT method; Room's FieldBundle$$serializer (compiled
against 1.8.1) carries no override -> linkage resolves the abstract
interface -> AbstractMethodError the moment Room re-deserializes an
existing schemas/*.json (exportSchema path).

## Fix (be9bc17)
force kotlinx-serialization-core(-jvm) 1.8.1 in ALL project
configurations (root build.gradle.kts subprojects block).
Verification: `:core-database:kspDebugKotlin` green WITH the schema
JSON present; 16 JVM tests, 0 failures, 2 honest skips
(SQLCipher native lib unavailable on JVM - runs on J-2 emulator).
Also: kotlin-stdlib forced 2.2.21 (ktlintReporter sarif4k clash).

## Wrong direction attempted first (per session-7 evidence file)
Pinning 1.7.3 (Room's serializers compile against 1.8.1 - backwards).
Cleared Gradle transforms cache - insufficient (clash is in the
resolved graph). Recorded as rejected alternatives in D-212.
