# Java Compiler and Runtime Verification

Date: 2026-12-13

## Scope and result

This phase audited the existing ECJ → D8 → `DexClassLoader` implementation, fixed defects in the Android code path, rebuilt the project and debug APK, and exercised the compiler stages on the host JVM.

The host-JVM compiler matrix passed. The original local audit environment had no Android platform-tools, emulator, system image, connected device, or `/dev/kvm`. A later GitHub Actions workflow ran an API 35 Android emulator and verified the Hello World pipeline end to end. The broader Android matrix, a physical device, and offline execution with networking disabled remain unverified.

After the Android fixes, the host tests and the executed Android instrumentation test pass. Earlier Android attempts failed with the missing `SourceVersion` class and then the writable-DEX loader failure documented below; those failed attempts are not counted as passes.

## Android emulator verification

The manual `Android compiler verification` workflow enables KVM, starts an API 35 Google APIs x86_64 emulator, installs the debug app and test APK, and runs `:app:connectedDebugAndroidTest`. The passing run is [GitHub Actions run 49158029402](https://github.com/deadhandofgod-crypto/java-studio-mobile/actions/runs/49158029402). It ran one instrumentation test with zero skipped and zero failed.

`AndroidCompilerPipelineTest.helloWorldCompilesDexesAndRunsOnAndroid` creates a project, writes the exact Hello World source, calls the real `JavaBuildService.compile`, requires ECJ and D8 success, requires a detected main class, calls `JavaBuildService.execute`, and asserts `Hello, World!\n` came from `DexClassLoader` execution. The test passed on `emulator-5554 - 15`.

Two Android-only defects were found and fixed:

1. ECJ threw `java.lang.NoClassDefFoundError: Failed resolution of: Ljavax/lang/model/SourceVersion;`. Android does not provide the desktop JDK's `java.compiler` module. ECJ probes this class during class-path setup and catches `IllegalArgumentException`, not a missing class. Added `app/src/main/java/javax/lang/model/SourceVersion.java` with source levels through Java 11 so ECJ takes its existing Java 11-or-earlier path. This is a compatibility surface for ECJ, not a compiler or runtime simulation.
2. After that fix, D8 completed but main-class discovery returned null. The generated DEX was writable in app cache. Apps targeting Android 14 or newer must mark dynamically loaded DEX, JAR, or APK files read-only before loading them ([Android dynamic code loading behavior change](https://developer.android.com/about/versions/14/behavior-changes-14)). `JavaBuildService` now marks every generated DEX file read-only before `DexClassLoader` opens it. The Android test also reports the loader's actual exception if main-class discovery fails again.

This verifies Hello World on one API 35 emulator. It does not verify a physical device, the full eight-program Android matrix, UI console behavior, app launch and navigation, runtime failures and timeouts on Android, cancellation, or offline execution with networking disabled.

## Audit findings

### 1. ECJ rejected the compiler arguments

The compiler passed `-17` to ECJ 3.26.0. ECJ returned:

```text
Unrecognized option : -17
```

with exit status 255. As a result, the app's compile action could not reach D8.

ECJ 3.26 also rejects `-bootclasspath` at compliance level 9 or newer. The Android-safe configuration is ECJ's Java 8 mode with the bundled Android boot classpath. The reference implementation uses the same ECJ version and Java 8 boot-classpath pattern.

Fix: `JavaBuildService` now passes `-1.8`, retains `-bootclasspath android.jar`, and retains the lambda stub classpath.

### 2. DEX loading used a directory instead of DEX files

Both the execution path and main-class discovery passed the DEX directory to `DexClassLoader`. Android's `dexPath` accepts JAR/APK files or explicit `.dex` file paths, not a directory ([Android `DexClassLoader`](https://developer.android.com/reference/dalvik/system/DexClassLoader)).

Fix: the service now collects the generated `.dex` files and passes their absolute paths joined by `File.pathSeparator`.

### 3. D8 success was accepted without checking output

The previous code treated a non-throwing D8 call as success without confirming that DEX output existed.

Fix: compilation now fails with an actual error if D8 completes without producing any `.dex` files.

### 4. Settings claimed cancellation support that does not exist

Settings stated that timeouts and cancellation limited runaway work, but the editor has no cancellation control and the runner has no cancellation mechanism. Thread interruption after a timeout is not guaranteed to stop Java code.

Fix: the Settings text now states that a timeout ends the wait and requests interruption, that code can continue if it ignores interruption, and that program cancellation is not available in this build. Documentation now records the same limitation.

### 5. Program cancellation remains unimplemented

Task 3 asked for program cancellation verification. There is no cancellation feature to verify. A stop button that only interrupted a thread would not guarantee that the program stopped, so no such control was added and no cancellation pass is claimed.

### 6. The local environment initially lacked Android execution

The local Android SDK contains platform 35 and build-tools 35.0.0, but no platform-tools/ADB, emulator, system image, AVD, connected device, or KVM device, so device execution could not be performed locally. A GitHub Actions emulator workflow later verified the Hello World path. That single result does not complete the broader Android matrix, physical-device, UI, or offline verification.

## Code changes

- `app/src/main/java/com/javastudio/mobile/compiler/JavaBuildService.kt`
  - Replaced invalid `-17` with `-1.8`.
  - Added DEX-output validation after D8.
  - Changed `DexClassLoader` calls to use generated DEX file paths.
  - Added a shared DEX file discovery helper.
  - Marked generated DEX files read-only before Android 14+ loading.
- `app/src/main/java/javax/lang/model/SourceVersion.java`
  - Added the narrow ECJ compatibility surface missing from Android.
- `app/src/main/java/com/javastudio/mobile/ui/screens/settings/SettingsScreen.kt`
  - Removed inaccurate timeout and cancellation claims.
- `app/src/test/java/com/javastudio/mobile/compiler/HostJvmCompilerPipelineTest.kt`
  - Added an automated ECJ/D8 Scanner compile-and-run harness for the host JVM.
- `app/src/androidTest/java/com/javastudio/mobile/compiler/AndroidCompilerPipelineTest.kt`
  - Added a real Android ECJ/D8/DexClassLoader Hello World test with loader-failure diagnostics.
- `.github/workflows/android-verify.yml`
  - Added the manual API 35 emulator verification workflow.
- `README.md`, `ARCHITECTURE.md`, and this report
  - Corrected Java language-level documentation.
  - Documented DEX path handling, D8 output validation, cancellation limits, and verification boundaries.

No editor, project management, learning, navigation, or other working UI functionality was replaced or removed.

## Host-JVM compiler matrix

Configuration:

- OpenJDK 17.0.21.1
- ECJ 3.26.0
- R8/D8 8.2.42
- Bundled `android.jar` and `core-lambda-stubs.jar`
- ECJ arguments: `-1.8 -encoding UTF-8 -proc:none -g -bootclasspath android.jar -classpath core-lambda-stubs.jar -d classes`
- D8: debug mode, minimum API 26, DEX-indexed output

Each compilation case was compiled with ECJ, converted with D8, checked for DEX output, and then executed from the ECJ class output on the host JVM. The host-JVM execution checks compiler output and program behavior, but does not execute the generated DEX and does not test `DexClassLoader` on Android.

| Requested program | ECJ | D8 | Host-JVM execution | Observed result |
| --- | --- | --- | --- | --- |
| Hello World | Pass | Pass | Pass | `Hello, Java Studio!` |
| Variables and data types | Pass | Pass | Pass | `3 4.5 true A` |
| Loops and conditions | Pass | Pass | Pass | `6` |
| Methods and classes | Pass | Pass | Pass | `7` |
| Scanner user input | Pass | Pass | Pass | `Welcome, Ada` with supplied standard input |
| Multiple Java source files | Pass | Pass | Pass | `Hello, Ada` |
| Package and import statements | Pass | Pass | Pass | `compiler -> runtime` |
| Common standard library functionality | Pass | Pass | Pass | `[1, 2, 5, 9] Ada:95 8` |

Additional compiler checks:

| Check | Result | Evidence |
| --- | --- | --- |
| Lambda expression | Pass | Compiled, D8 produced DEX, host JVM printed `lambda` |
| Compilation error | Pass | ECJ exited 255, reported a real type-mismatch diagnostic, produced no class |
| Runtime exception | Pass | Host JVM exited 1 and reported the expected `IllegalStateException` |

The ECJ error output matched the `ERROR in <file> (at line N)` header format targeted by the app's diagnostic parser. The parser itself was not executed on Android.

## Build and APK verification

Executed:

```bash
JAVA_HOME=/home/user/toolchain/jdk17 \
  /home/user/toolchain/gradle/bin/gradle \
  :app:testDebugUnitTest :app:assembleDebug
```

Result: `BUILD SUCCESSFUL`.

- Six JVM unit tests passed: three learning-content tests, two project-template tests, and `HostJvmCompilerPipelineTest`.
- The Scanner harness compiled with ECJ, produced `classes.dex` with D8, and ran the compiled class with `Ada` on stdin; output was `Enter your name:\nWelcome, Ada\n`.
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- Size: 50,984,177 bytes
- SHA-256: `8badafe84e76ed2fd84cb6efed8871d0e74c6771787e2fbea10009937961fdde`
- Package: `com.javastudio.mobile.debug`
- Minimum SDK: 26
- Target SDK: 35
- Manifest permissions reported by APK inspection: only the AndroidX dynamic-receiver permission; no `INTERNET` permission.

APK inspection found:

- `assets/toolchain/android.jar`
- `assets/toolchain/core-lambda-stubs.jar`
- ECJ `BatchCompiler` references in packaged DEX
- D8 references in packaged DEX
- `DexClassLoader` references in packaged DEX

This confirms packaging. Android execution is reported separately in the emulator verification section above.

## Tests passed and failed

Passed and actually executed:

- Gradle unit-test and debug build tasks.
- Six JVM unit tests, including the automated Scanner compiler harness.
- Eight requested host-JVM compiler scenarios.
- Host-JVM lambda compilation and D8 conversion.
- Host-JVM compilation-error handling.
- Host-JVM runtime-exception behavior.
- APK packaging checks.
- Android emulator installation of the debug app and test APK.
- One Android instrumentation test covering ECJ compilation, D8 output, `DexClassLoader` loading, and Hello World output.

Final status of the current test suite: no failing tests. Earlier Android attempts failed with the missing `SourceVersion` class and the writable-DEX loader behavior. Both were fixed and the complete Hello World instrumentation test was rerun successfully.

Not run, and therefore not claimed as passed:

- App launch and navigation.
- The broader Android compiler matrix beyond Hello World.
- On-Android standard input through the app console.
- On-Android runtime-exception handling.
- Android execution timeout behavior.
- Program cancellation; the feature does not exist.
- Offline execution with networking disabled.
- Navigation, storage, and UI instrumentation tests.
- Challenge evaluation.
- Physical-device installation or execution.

## Offline verification

Offline execution was not verified.

Static checks show that the manifest has no `INTERNET` permission and the compiler assets are packaged in the APK. That is not runtime proof. The Android emulator workflow did not disable networking, so no offline runtime test was executed. A host network namespace test was also unavailable because `unshare -n` is not permitted in this environment; even if it had run, it would not have tested the Android app.

## Remaining limitations

- Android runtime behavior of ECJ, D8, and `DexClassLoader` is verified only for Hello World on one API 35 emulator.
- The broader eight-program Android matrix, standard input through the UI, runtime exceptions, and timeouts remain unverified on Android.
- Program cancellation is unavailable.
- Timeouts end the app's wait and interrupt the worker, but cannot forcibly stop code that ignores interruption.
- Java programs run in the app process and are not protected by a hardened security sandbox or operating-system process isolation.
- Offline behavior remains unverified until the APK is run on a device or emulator with networking disabled.
- The host-JVM matrix exercises the compiler stages and generated Java class behavior, not Android DEX execution.

A physical device and a broader Android emulator matrix are still required to complete device, console, timeout, cancellation, UI, and offline verification.
