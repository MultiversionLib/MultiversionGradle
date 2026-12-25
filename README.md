# Multiversion Gradle

Gradle plugin for mods that struggle supporting many mc versions at once with git branches for each.
With this - you can have just one branch.

Has many helpful tools to automate building process for multiversioning.
Works together with [Stonecutter](https://stonecutter.kikugie.dev).

The project is still in very early development stage and currently is made for usage within Visor project and its addons only.

## Usage

One jar holds two plugins:

- `me.phoenixra.multiversion.settings` for settings.gradle
- `me.phoenixra.multiversion` for stonecutter.gradle and build.gradle

Put the jar of the version you want into `libs/` of your project and name it in settings.gradle, after `pluginManagement { }`:

```groovy
buildscript {
    dependencies {
        classpath files("libs/multiversion-gradle-0.1.0.jar")
    }
}
plugins {
    id "dev.kikugie.stonecutter" version "0.10"
}
apply plugin: "me.phoenixra.multiversion.settings"
```

If scripts in `buildSrc` apply the plugin, `buildSrc/build.gradle` needs the same jar:

```groovy
dependencies {
    implementation files("../libs/multiversion-gradle-0.1.0.jar")
}
```

## Building

`gradlew build` runs the tests and writes the jar to `build/libs/`. It needs JDK 25 installed; the plugin itself runs on Java 17+.

The version is in build.gradle.

## Projects using it

- [Visor and its addons](https://github.com/VisorModStudio/Visor)
- [MultiversionLib](https://github.com/Phoenix-Ra/MultiversionLib)
