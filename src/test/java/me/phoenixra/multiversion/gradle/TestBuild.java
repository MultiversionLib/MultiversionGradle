package me.phoenixra.multiversion.gradle;

import org.gradle.testkit.runner.GradleRunner;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.io.File;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class TestBuild implements BeforeEachCallback, AfterEachCallback {
    private static final Duration PATIENCE = Duration.ofSeconds(10);
    private static final long PAUSE_MILLIS = 20;

    private final Duration patience;
    private Path dir;

    public TestBuild() {
        this(PATIENCE);
    }

    TestBuild(Duration patience) {
        this.patience = patience;
    }

    @Override
    public void beforeEach(ExtensionContext context) throws IOException {
        dir = Files.createTempDirectory("multiversion-test-");
    }


    @Override
    public void afterEach(ExtensionContext context) throws IOException, InterruptedException {
        if (dir == null) {
            return;
        }
        long start = System.nanoTime();
        Map<Path, IOException> held = deleteWhatItCan();
        while (!held.isEmpty()) {
            if (System.nanoTime() - start > patience.toNanos()) {
                IOException failure = new IOException("Can't delete the build's folder: after " + patience.toMillis()
                        + " ms somebody still holds " + namesOf(held.keySet()));
                held.values().forEach(failure::addSuppressed);
                throw failure;
            }
            Thread.sleep(PAUSE_MILLIS);
            held = deleteWhatItCan();
        }
    }

    private Map<Path, IOException> deleteWhatItCan() throws IOException {
        Map<Path, IOException> held = new LinkedHashMap<>();
        if (Files.notExists(dir)) {
            return held;
        }
        Files.walkFileTree(dir, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
                return delete(file);
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException failure) {
                held.put(file, failure);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path folder, IOException failure) {
                return delete(folder);
            }

            private FileVisitResult delete(Path path) {
                try {
                    Files.delete(path);
                } catch (AccessDeniedException failure) {
                    path.toFile().setWritable(true);
                    held.put(path, failure);
                } catch (IOException failure) {
                    held.put(path, failure);
                }
                return FileVisitResult.CONTINUE;
            }
        });
        return held;
    }

    private static String namesOf(Set<Path> held) {
        return held.stream()
                .filter(path -> held.stream().noneMatch(other -> !other.equals(path) && other.startsWith(path)))
                .map(Path::toString).collect(Collectors.joining(", "));
    }

    public Path dir() {
        if (dir == null) {
            throw new IllegalStateException("The build has no folder yet: its field needs @RegisterExtension");
        }
        return dir;
    }

    public Path write(String path, String text) throws IOException {
        Path file = dir().resolve(path);
        Files.createDirectories(file.getParent());
        return Files.writeString(file, text);
    }

    public String read(String path) throws IOException {
        return Files.readString(dir().resolve(path));
    }

    public boolean exists(String path) {
        return Files.exists(dir().resolve(path));
    }

    public TestBuild properties(String toml) throws IOException {
        write("multiversion.properties.toml", toml);
        write("settings.gradle", """
                plugins {
                    id "me.phoenixra.multiversion.settings"
                }
                rootProject.name = "test"
                """);
        return this;
    }

    public GradleRunner javaProject(String script, String... arguments) throws IOException {
        return javaProject(List.of(), script, arguments);
    }

    public GradleRunner javaProject(List<String> imports, String script, String... arguments) throws IOException {
        StringBuilder text = new StringBuilder();
        imports.forEach(name -> text.append("import ").append(name).append('\n'));
        write("build.gradle", text.append("""
                plugins {
                    id "java"
                    id "me.phoenixra.multiversion"
                }
                """).append(script).toString());
        return runner(arguments);
    }

    public GradleRunner runner(String... arguments) throws IOException {
        if (!exists("settings.gradle")) {
            write("settings.gradle", "rootProject.name = \"test\"\n");
        }
        return GradleRunner.create().withProjectDir(dir().toFile()).withPluginClasspath().withArguments(arguments);
    }


    public GradleRunner stonecutterBuild(String stonecutter, String tree, String active, String configuration)
            throws IOException {
        boolean old = stonecutter.startsWith("0.9.");
        write("buildSrc/build.gradle", """
                plugins {
                    id "java"
                }
                dependencies {
                    implementation files("%s")
                }
                """.formatted(jar()));
        boolean properties = exists("multiversion.properties.toml");
        write("settings.gradle", """
                pluginManagement {
                    repositories {
                        maven { url = "https://maven.kikugie.dev/releases" }
                        gradlePluginPortal()
                    }
                }
                %s
                plugins {
                    id "dev.kikugie.stonecutter" version "%s"
                }
                %s
                rootProject.name = "test"
                stonecutter {
                    %s
                    centralScript = "build.gradle"
                    create(rootProject) {
                %s
                    }
                }
                """.formatted(properties ? "buildscript { dependencies { classpath files(\"" + jar() + "\") } }" : "",
                stonecutter, properties ? "apply plugin: \"me.phoenixra.multiversion.settings\"" : "",
                old ? "kotlinController = false" : "", tree.indent(8)));
        write("stonecutter.gradle", """
                plugins {
                    %s
                    id "me.phoenixra.multiversion"
                }
                stonecutter.active "%s"
                """.formatted(old ? "id \"dev.kikugie.stonecutter\"" : "", active) + configuration);
        write("build.gradle", """
                plugins {
                    id "java"
                }
                """);
        return GradleRunner.create().withProjectDir(dir().toFile());
    }

    private static String jar() {
        return System.getProperty("multiversion.jar").replace(File.separatorChar, '/');
    }
}
