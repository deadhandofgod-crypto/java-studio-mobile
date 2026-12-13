# Java Studio Mobile

Java Studio Mobile is a native Android Java learning and coding environment built with Kotlin and Jetpack Compose. It is designed around local projects, a bundled Java toolchain, offline learning content, and an editor that is connected to real compilation and execution code rather than simulated output.

## Current status

- The Android Studio project is initialized under this repository.
- `:app:assembleDebug` completes successfully with the local JDK 17, Gradle 8.9, Android SDK 35, and build-tools 35.0.0 toolchain.
- A debug APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.
- The ECJ/D8/DexClassLoader compiler pipeline is implemented and packaged. Desktop JVM verification covers the requested Java program matrix, compile errors, and runtime exceptions. An Android instrumentation test now compiles, dexes, loads, and runs Hello World on an API 35 emulator through GitHub Actions.
- Six JVM unit tests now pass, including a host-JVM compiler harness that compiles a Scanner program with ECJ, produces DEX with D8, and verifies the program with supplied standard input. This harness does not test Android `DexClassLoader` execution.
- The local sandbox still has no platform-tools, emulator, or connected physical device. The GitHub Actions emulator run installs the debug app and test APK and verifies the Hello World compiler path; UI navigation, physical-device behavior, the broader Android compiler matrix, and offline execution remain unverified.
- See [COMPILER_VERIFICATION.md](COMPILER_VERIFICATION.md) for the audit findings, fixes, test results, and remaining Android verification gaps.

This repository is an implemented project foundation, not a claim that every long-term product feature is finished.

## Implemented foundation

### Application shell

- Kotlin and Jetpack Compose application with Material Design 3 theming.
- Responsive primary navigation with a bottom navigation bar on compact screens and a navigation rail on wider screens.
- Five initialized sections: Home, Projects, Learn, Practice, and Settings.
- Working navigation to project explorer, editor, lesson, coding lab, and challenge routes.

### Projects and files

- App-private project storage under `filesDir/projects`.
- Project metadata stored in `.javastudio/project.json`.
- Project creation from eight starter templates.
- File and folder creation, rename, deletion, reading, and writing.
- Java, Kotlin, Markdown, text, and folder entries represented in the project explorer.
- Recent-file tracking through Room.

### Editor and console

- Custom Compose code editor with line numbers, syntax highlighting, line/column status, keyboard toolbar, and local persistence.
- Save and auto-save behavior.
- Compile, compile-and-run, console output, error, input, and build-log tabs.
- Diagnostics are populated from compiler output rather than invented messages.
- Standard input can be supplied before execution; standard output and standard error are captured from the running program.
- Configurable execution timeout.

### Compiler and runtime architecture

The implemented pipeline is:

1. Java source files are collected from the selected project.
2. Eclipse ECJ compiles the source at Java 8 language level against a bundled Android `android.jar` and lambda stubs. Java 8 is required by the ECJ version and Android boot-classpath setup.
3. D8 converts the resulting class files to DEX, and the app verifies that DEX output exists.
4. `DexClassLoader` loads the generated `.dex` file paths inside the application process.
5. Reflection locates a class with `public static void main(String[])`.
6. Execution output, errors, failures, duration, and timeouts are returned to the editor console.

See [ARCHITECTURE.md](ARCHITECTURE.md) for component boundaries, data flow, and security limitations.

### Learning and practice foundation

- 18 substantive Java lessons with explanations, examples, expected output, common mistakes, exercises, and quizzes.
- 8 coding challenges with descriptions, examples, constraints, starter code, hints, test cases, explanations, and solutions.
- 8 example snippets.
- Lesson progress is persisted in Room.
- A lesson code lab creates a real editable project and opens it in the compiler-connected editor.
- Challenges are currently reference material; automated challenge evaluation is not yet connected to the project compiler pipeline.

## Build requirements

- JDK 17
- Gradle 8.9 or the included Gradle wrapper
- Android SDK Platform 35
- Android SDK Build-Tools 35.0.0
- Android SDK Platform-Tools for device installation and debugging

The namespaced application ID is `com.javastudio.mobile`. Debug builds use the `com.javastudio.mobile.debug` application ID suffix.

`local.properties` contains a machine-specific SDK path and should be updated for another workstation.

## Build

On a machine with a complete Android SDK:

```bash
./gradlew :app:assembleDebug
```

The APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

A device can be targeted after installing platform-tools and connecting an Android device:

```bash
./gradlew :app:installDebug
```

The current environment used the installed Gradle distribution because the wrapper download path was blocked by the sandbox certificate setup. This does not change the project configuration.

## Automated tests

Run the JVM unit suite with:

```bash
./gradlew :app:testDebugUnitTest
```

`HostJvmCompilerPipelineTest` compiles a Scanner program with ECJ, converts the classes with D8, and runs the compiled class with supplied standard input. It exercises the host compiler stages and bundled assets, not Android `DexClassLoader` execution. Android instrumentation and device tests remain separate.

## Offline behavior

The application does not request the Android `INTERNET` permission. The compiler jars and Android compilation assets are packaged with the app, and project, lesson, settings, and progress data are local. Dependency resolution happens at build time, not at application runtime.

Offline runtime behavior has not yet been verified with a device in airplane mode or with networking disabled. That verification remains outstanding.

## Security boundary

Java programs run inside the Java Studio application process through `DexClassLoader`. Execution timeouts stop the app from waiting and interrupt the worker thread, but interruption is cooperative and cannot force code to stop. Program cancellation is not available in this build. This is not a hardened security sandbox and does not provide operating-system process isolation, memory isolation, or protection from malicious code that ignores interruption or manipulates shared process state. The current design is appropriate for a local learning tool only after this limitation is understood and further isolation work is evaluated.

## Project layout

```text
app/src/main/java/com/javastudio/mobile/
  compiler/          ECJ, D8, DEX loading, execution, diagnostics
  content/           Offline lesson, challenge, and example content
  data/learning/     Lesson progress, attempts, recent files
  data/local/        Room database, entities, DAO
  data/model/        UI and domain models
  data/project/      Project storage and starter templates
  data/settings/     DataStore settings
  ui/                Compose shell, navigation, screens, components, theme
app/src/main/assets/toolchain/
  android.jar
  core-lambda-stubs.jar
```

## Verification record

Verified in the current environment:

- Gradle configuration resolves.
- Kotlin and Java sources compile.
- Android resources and manifests process.
- Debug DEX packaging completes.
- `:app:assembleDebug` succeeds.
- Six JVM unit tests pass: lesson, challenge, example, project-template contracts, and an automated Scanner compiler harness.
- The Scanner harness compiles and DEXes the program, then runs it with supplied stdin and checks `Enter your name:\nWelcome, Ada\n`.
- Host-JVM ECJ/D8 checks compile and DEX the eight requested program categories, lambda syntax, a compilation failure, and a runtime-exception program.
- The rebuilt APK contains the compiler classes, D8, `android.jar`, and lambda stubs.
- A non-placeholder APK is generated and reports the expected debug application ID.
- The [Android compiler verification workflow](https://github.com/deadhandofgod-crypto/java-studio-mobile/actions/runs/49158029402) installed the app on an API 35 emulator and passed one real instrumentation test. The test compiled Hello World with ECJ, produced DEX with D8, loaded it with `DexClassLoader`, and observed `Hello, World!`.
- That Android test validates the `javax.lang.model.SourceVersion` compatibility class and the Android 14+ read-only DEX requirement on the emulator.

Not yet verified:

- Installation or execution on a physical device.
- App launch and navigation on Android.
- The broader Android compiler matrix beyond Hello World.
- Android console input/output through the UI, runtime exceptions, timeout behavior, and cancellation.
- Offline execution with networking actually disabled.
- Navigation, storage, and UI instrumentation tests.
- Challenge execution and scoring.
