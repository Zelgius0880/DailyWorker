# DailyWorker

Small, self-contained Android library providing `DailyRunWorker`, a WorkManager `CoroutineWorker` that runs once a day at a given time and reschedules itself after each run.

The library is a standalone Gradle build (own `settings.gradle.kts`, own `gradle/libs.versions.toml`). It is meant to be added to other projects as a **git submodule** and attached with Gradle's **`includeBuild`**, so its dependencies and plugin versions stay isolated from the host project.

## Adding it to another project

The host project can already have its own git remote. A submodule does not change it.

### 1. Add the submodule

From the root of the host project:

```bash
git submodule add https://github.com/Zelgius0880/DailyWorker dailyWorker
git commit -m "Add dailyWorker submodule"
```

This creates a `.gitmodules` file and records the commit the host project uses. Make sure the root `.gitignore` does not ignore `worker-utils`.

### 2. Include it as a build

In the host project's `settings.gradle.kts`:

```kotlin
includeBuild("dailyWorker")
```

Gradle automatically replaces the dependency `<group>:<rootProject.name>` with this local build. No Maven repository and no published artifact is involved.

### 3. Depend on it from the app module

In `app/build.gradle.kts` (or `androidApp`, `composeApp`, ...):

```kotlin
dependencies {
    implementation("com.zelgius.dailyworker:dailyWorker")
}
```

The coordinates must match the library's `group` (in its `build.gradle.kts`) and its `rootProject.name` (in its `settings.gradle.kts`).

## Working with the submodule

### Cloning a project that uses it

```bash
git clone --recurse-submodules <project-url>
# or, if already cloned
git submodule update --init
```

### Editing the library from a host project

```bash
cd worker-utils
git checkout main          # avoid working on a detached HEAD
# edit, then
git add . && git commit -m "Describe the change"
git push
cd ..
git add worker-utils
git commit -m "Update dailyWorker"
```

The last commit records the new library version in the host project.

### Getting library updates in another project

```bash
git submodule update --remote dailyWorker
git add worker-utils
git commit -m "Update dailyWorker"
```

Each host project decides when to take an update by committing the new pointer.

## Requirements and notes

- The library applies the Android library and Kotlin plugins using the versions declared in its own `gradle/libs.versions.toml`. Keep them close to the host project's AGP and Kotlin versions to avoid sync issues.
- The included build runs with the host project's Gradle version (its own wrapper is ignored).