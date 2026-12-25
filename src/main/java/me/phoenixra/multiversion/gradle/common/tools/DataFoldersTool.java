package me.phoenixra.multiversion.gradle.common.tools;

import me.phoenixra.multiversion.gradle.common.framework.ResourcesTool;
import me.phoenixra.multiversion.gradle.common.tools.datafolders.DataFoldersList;
import org.gradle.api.Project;
import org.gradle.api.provider.Property;
import org.gradle.api.provider.Provider;
import org.gradle.api.tasks.AbstractCopyTask;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;

/**
 * A tool renaming data folders to match mc version needs.
 */
public abstract class DataFoldersTool extends ResourcesTool {
    private final DataFoldersList own = new DataFoldersList();
    private final Provider<DataFoldersList> folders;

    @Inject
    public DataFoldersTool(Project project) {
        super(project);
        getIncludeBuiltIn().convention(true);
        Property<DataFoldersList> folders = project.getObjects().property(DataFoldersList.class);
        folders.set(project.provider(this::toList));
        folders.finalizeValueOnRead();
        this.folders = folders;
    }

    public abstract Property<@NotNull Boolean> getIncludeBuiltIn();


    public void folder(String since, String oldPath, String newPath) {
        own.folder(since, oldPath, newPath);
    }

    public DataFoldersList toList() {
        DataFoldersList list = getIncludeBuiltIn().get() ? DataFoldersList.builtInList() : new DataFoldersList();
        list.addAll(own);
        return list;
    }

    @Override
    protected void configureCopy(AbstractCopyTask copy, Provider<String> minecraftVersion) {
        Provider<DataFoldersList> folders = this.folders;
        copy.getInputs().property("multiversion.dataFolders",
                minecraftVersion.zip(folders, (version, list) -> list.signature(version)));
        copy.filesMatching("data/*/**",
                file -> file.setPath(folders.get().pathIn(file.getPath(), minecraftVersion.get())));
    }
}