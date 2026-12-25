package me.phoenixra.multiversion.gradle.common.framework;

import org.gradle.api.Project;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StonecutterInfoTest {
    private final Project project = ProjectBuilder.builder().build();

    @Test
    void withoutStonecutterAProjectIsItsOwnActiveVersion() {
        assertTrue(StonecutterInfo.isActiveVersion(project));
    }

    @Test
    void withoutStonecutterAProjectHasNoBranch() {
        assertNull(StonecutterInfo.branchDirectory(project));
    }
}
