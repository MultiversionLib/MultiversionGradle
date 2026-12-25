# Multiversion Gradle

[![JitPack](https://jitpack.io/v/MultiversionLib/MultiversionGradle.svg)](https://jitpack.io/#MultiversionLib/MultiversionGradle)

Gradle plugin for mods that struggle supporting many mc versions at once with git branches for each.
With this - you can have just one branch.

Build your codebase for the latest version you support - plugin will do the rest for you.

Has many helpful tools to automate building process for multiversioning.
Works together with [Stonecutter](https://stonecutter.kikugie.dev).

The project is still in very early development stage and currently is optimized mostly for usage within Visor project and its addons. Although, it is planned to make from it a general solution for any Minecraft mod.

## Usage

One jar holds two plugins:

- `me.phoenixra.multiversion.settings` for settings.gradle
- `me.phoenixra.multiversion` for stonecutter.gradle and build.gradle

Add it from [JitPack](https://jitpack.io/#MultiversionLib/MultiversionGradle) in settings.gradle, after `pluginManagement { }`:

```groovy
buildscript {
    repositories {
        mavenCentral()
        maven { url = "https://jitpack.io" }
    }
    dependencies {
        classpath "com.github.MultiversionLib:MultiversionGradle:{version}"
    }
}
plugins {
    id "dev.kikugie.stonecutter" version "0.10"
}
apply plugin: "me.phoenixra.multiversion.settings"
```

If scripts in `buildSrc` apply the plugin, `buildSrc/build.gradle` needs it too:

```groovy
repositories {
    mavenCentral()
    maven { url = "https://jitpack.io" }
}
dependencies {
    implementation "com.github.MultiversionLib:MultiversionGradle:{version}}"
}
```

## Projects using it

- [Visor and its addons](https://github.com/VisorModStudio/Visor)
- [MultiversionLib](https://github.com/Phoenix-Ra/MultiversionLib)
