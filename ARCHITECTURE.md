# Java Studio Mobile Architecture

## Purpose and scope

This document describes the implemented architecture of the Java Studio Mobile Android project. It covers the application shell, storage, navigation, editor, and the local Java compilation pipeline. It also records current limitations that affect correctness and security claims.

The project is a native Android application. It does not embed a desktop JVM, does not simulate Java execution, and does not implement a fake compiler or web application.

## Technology stack

- Kotlin 2.0.21
- Jetpack Compose with the Compose BOM
- Material Design 3
- Navigation Compose
- Room with KSP
- DataStore Preferences
- Kotlin coroutines and Flow
- Eclipse ECJ 3.26.0
- R8/D8 8.2.42
- Android Gradle Plugin 8.7.3
- Gradle 8.9
- `compileSdk` 35, `targetSdk` 35, `minSdk` 26
- JDK/JVM target 17

## High-level structure

```text
Compose UI
  JavaStudioApp
  Home / Projects / Learn / Practice / Settings
  Project explorer / editor / lesson lab / challenge
        |
        v
Application services
  ProjectRepository
  LearningRepository
  SettingsRepository
  JavaBuildService
        |
        +--------------------------+
        |                          |
        v                          v
Local storage                 Local toolchain
  app-private projects          ECJ compiler
  Room database                 D8 dexer
  DataStore preferences         DexClassLoader runtime
```

`JavaStudioApplication` constructs the repositories and `JavaBuildService` once at process startup. Compose screens receive the application object and invoke repository or build operations through coroutine scopes.

## Navigation architecture

Routes are centralized in `ui/navigation/Routes.kt`.

Primary destinations:

- `home`
- `projects`
- `learn`
- `practice`
- `settings`

Detail destinations:

- `project/{projectId}`
- `editor/{projectId}?path={path}`
- `lesson/{lessonId}`
- `lesson/{lessonId}/interactive`
- `challenge/{challengeId}`

The shell uses `NavHost` for real navigation. Main destinations use state preservation and single-top navigation. Compact layouts show a bottom navigation bar; layouts at least 720 dp wide show a navigation rail. Detail routes hide the primary navigation so the editor and lesson flows can use the available space.

## UI layer

### Application shell

`ui/JavaStudioApp.kt` owns the navigation host and adaptive primary navigation. Screen callbacks perform route changes rather than rendering static screen images.

### Screens

- `HomeScreen`: recent projects, recent files, lesson and challenge entry points, and summary metrics.
- `ProjectsScreen`: project list, search, creation, and project actions.
- `ProjectScreen`: project explorer and file/folder operations.
- `EditorScreen`: source editing, persistence, compiler actions, diagnostics, input, and console output.
- `LearnScreen`: lesson list, progress, and track filters.
- `LessonScreen`: lesson explanation, example, quiz, and lab entry point.
- `InteractiveLearnScreen`: prepares a real lesson project and enters the compiler-connected editor.
- `PracticeScreen`: challenge and example catalog.
- `ChallengeScreen`: challenge reference content, hints, test cases, and solution.
- `SettingsScreen`: theme, accent, editor, console, and execution settings.

### Shared components and theme

`ui/components` contains cards, status pills, code blocks, loading/error/empty states, and project creation UI. `ui/theme` defines the Material 3 color schemes, typography, code font, and accent choices. The UI intentionally avoids oversized decorative cards, heavy gradients, and unnecessary animation.

## Data layer

### Project storage

`ProjectRepository` owns app-private project directories under `filesDir/projects`. Each project has a directory containing source and documentation files plus `.javastudio/project.json` metadata.

The repository provides:

- Project discovery and sorting.
- Project creation from templates.
- Rename, duplicate, and delete operations.
- Recursive project trees.
- Path-safe file read/write/create/rename/delete operations.
- Java source discovery.
- Metadata refresh after mutations.

Paths are canonicalized and constrained to the project directory. Project IDs cannot contain path separators.

Project metadata is a small JSON object. File content is stored directly in UTF-8 text files so projects remain inspectable and exportable.

### Room database

Room stores:

- Lesson progress.
- Challenge attempts.
- Recent files.

The DAO exposes flows for progress and history. Lesson completion changes persist through `LearningRepository`. The schema is managed by `StudioDatabase`.

### Settings

`SettingsRepository` uses Preferences DataStore for:

- Theme mode and accent.
- Editor and console font sizes.
- Tab width.
- Line numbers, syntax highlighting, auto-save, auto-indent, word wrap, and keyboard toolbar.
- Execution timeout.

Settings flows are consumed by the Compose shell, editor, and settings screen.

### Content

`content/LearningContent.kt` contains the offline lesson, challenge, and example seed data. The current foundation includes 18 lessons, 8 challenges, and 8 examples. Lesson and challenge models are stored in `data/model/LearningModels.kt`.

Lesson progress is only marked complete after the lesson quiz is answered correctly and the user explicitly confirms completion. The lesson lab does not auto-complete a lesson from opening it.

Challenge screens currently present curated reference material and attempts. Automated challenge evaluation is not yet connected to the compiler pipeline, so the app does not claim that a challenge passed without execution.

## Compiler and runtime architecture

### Components

`compiler/JavaBuildService.kt` is the boundary between the editor and the local Java toolchain. It exposes compilation and execution operations returning structured results.

Bundled assets:

- `app/src/main/assets/toolchain/android.jar`
- `app/src/main/assets/toolchain/core-lambda-stubs.jar`

These assets are copied to app-private storage on first use. They are packaged in the APK rather than downloaded at runtime.

### Compilation flow

1. `ProjectRepository.javaSources(projectId)` discovers `.java` files.
2. A per-project cache directory is prepared under `cacheDir/java-studio-builds`.
3. ECJ runs through `org.eclipse.jdt.core.compiler.batch.BatchCompiler`.
4. ECJ receives Java 8 source and target settings, UTF-8 encoding, no annotation processing, debug symbols, the bundled Android boot classpath, lambda stubs, and the destination class directory. ECJ 3.26 rejects later language levels, and its Android boot-classpath mode requires Java 8.
5. Raw ECJ output is parsed into structured diagnostics for the editor.
6. D8 consumes all generated `.class` files, the Android library jar, minimum API 26, debug compilation mode, and DEX-indexed output.
7. D8 diagnostics and failures are surfaced rather than hidden, and compilation fails if D8 produces no `.dex` output.
8. The class files are inspected to find a class with a public static `main(String[])` method.

The console build tab includes the actual raw ECJ and D8 messages. The app does not synthesize compiler diagnostics.

### Execution flow

1. The editor requires a prior successful compilation.
2. `DexClassLoader` receives the generated `classes*.dex` file paths, not the DEX directory, with the app class loader as its parent.
3. Reflection finds `public static void main(String[])`.
4. Standard output, standard error, and standard input are redirected for the execution window.
5. A daemon worker thread invokes the method.
6. The caller waits up to the configured timeout.
7. If the worker remains alive, the result is marked timed out and the worker is interrupted.
8. Captured streams are restored, and output, errors, failure details, timeout state, and duration return to the UI.

There is no program cancellation control in this build. A timeout ends the wait and requests interruption, but Java code that ignores interruption can continue.

The compiler and execution operations run on `Dispatchers.IO`, while stream redirection is guarded by a process-local lock.

### Runtime boundary and security limitations

This is not a security sandbox.

- User code runs in the Java Studio application process.
- `DexClassLoader` provides class loading, not process isolation.
- Thread interruption is cooperative. Code that ignores interruption or blocks indefinitely may continue after a reported timeout.
- Program cancellation is not implemented. The UI does not present a stop control or claim that a running program can be forcibly cancelled.
- User code can access process-global state available to the app, including the consequences of APIs such as `System.exit`.
- There is no separate UID, SELinux domain, memory boundary, syscall filter, or resource cgroup for executed programs.
- The lock prevents overlapping executions controlled by this service, but it does not provide hostile-code containment.

The current runtime is therefore suitable only as a local learning foundation with explicit limitations. A hardened execution product would need stronger isolation and security review.

## Offline architecture

The application manifest does not request `android.permission.INTERNET`. Build dependencies are resolved during development, while compiler jars and Android compilation assets are packaged into the APK. Projects, settings, progress, and learning content are local.

The design is offline-oriented, but offline execution has not been validated on a device with networking disabled. No such verification claim is made.

## Build and toolchain

The verified local environment used:

- JDK at `/home/user/toolchain/jdk17`, OpenJDK 17.0.21.1.
- Gradle 8.9 at `/home/user/toolchain/gradle`.
- Android SDK at `/home/user/toolchain/android-sdk`.
- Android platform 35.
- Android build-tools 35.0.0.

`app/build.gradle.kts` explicitly selects build-tools 35.0.0. The SDK path is supplied through `local.properties`. The Gradle wrapper files exist, but local verification used the installed Gradle distribution because the sandbox wrapper download path required truststore handling.

The verified command was:

```bash
JAVA_HOME=/home/user/toolchain/jdk17 /home/user/toolchain/gradle/bin/gradle :app:assembleDebug
```

It completed with `BUILD SUCCESSFUL` and generated `app/build/outputs/apk/debug/app-debug.apk`.

Platform-tools are not installed in this environment. There is no emulator or physical device available, so installation and on-device behavior remain unverified.

## Verification status

Verified:

- Project configuration and dependency resolution.
- Kotlin and Java compilation.
- Android resource and manifest processing.
- DEX packaging and debug APK creation.
- Successful `:app:assembleDebug`.
- Six passing JVM unit tests covering content, templates, and an automated Scanner compiler harness.
- The Scanner harness compiles with ECJ, produces DEX with D8, and runs the compiled class with supplied standard input on the host JVM.
- Host-JVM ECJ compilation and D8 dexing for the eight requested program categories, lambdas, a compiler error, and a runtime exception.
- Packaging of ECJ, D8, `android.jar`, and lambda stubs in the debug APK.

Not verified:

- APK installation.
- App launch and navigation on Android.
- On-device ECJ compilation.
- D8 execution on Android.
- `DexClassLoader` loading and program execution on Android.
- Android console capture, standard input, runtime exceptions, timeout behavior, and cancellation.
- Offline behavior with networking disabled.
- Compiler, navigation, and storage tests on Android.
- Instrumentation and UI tests.
- Challenge evaluation.

The host-JVM matrix does not prove that ECJ, D8, or `DexClassLoader` run successfully on Android. See [COMPILER_VERIFICATION.md](COMPILER_VERIFICATION.md) for the detailed separation between executed checks and device-dependent checks.

These are implementation and verification boundaries, not simulated passes.

## Extension points

The current foundation leaves clear extension points for later phases:

- Add automated challenge execution and scoring through `JavaBuildService`.
- Expand lesson, challenge, and example content.
- Add project import/export through the Storage Access Framework.
- Add stronger runtime isolation or an explicit execution policy.
- Add unit and instrumentation coverage for repositories, navigation, compiler parsing, and editor behavior.
- Verify the full flow on physical devices and in airplane mode.
