package me.phoenixra.multiversion.gradle.common.tools.datafolders;

import me.phoenixra.multiversion.gradle.common.framework.BuiltInLists;
import me.phoenixra.multiversion.gradle.common.framework.version.McVersionInfo;
import org.gradle.api.GradleException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The data folders Minecraft renamed
 */
public final class DataFoldersList implements Iterable<DataFolderRecord> {
    private static final String ROOT = "data";
    private final List<DataFolderRecord> folders = new ArrayList<>();

    public void folder(String since, String oldPath, String newPath) {
        add(new DataFolderRecord(since, oldPath, newPath));
    }

    public void addAll(DataFoldersList others) {
        others.folders.forEach(this::add);
    }


    private void add(DataFolderRecord folder) {
        int at = folders.size();
        while (at > 0 && McVersionInfo.compare(folders.get(at - 1).since(), folder.since()) > 0) {
            at--;
        }
        folders.add(at, folder);
    }

    @Override
    public Iterator<DataFolderRecord> iterator() {
        return Collections.unmodifiableList(folders).iterator();
    }


    public String pathIn(String path, String version) {
        String[] parts = path.split("/", 3);
        if (parts.length < 3 || !parts[0].equals(ROOT)) {
            return path;
        }
        int retired = retiredFolderOf(parts[2]);
        if (retired >= 0) {
            DataFolderRecord newest = newestRenameFrom(retired);
            throw new GradleException(path + ": name the folder " + newest.newPath() + ", as Minecraft "
                    + newest.since() + " does. The plugin renames it for older versions.");
        }
        return parts[0] + "/" + parts[1] + "/" + nameIn(parts[2], version);
    }


    private String nameIn(String path, String version) {
        String name = path;
        for (int i = folders.size() - 1; i >= 0; i--) {
            DataFolderRecord folder = folders.get(i);
            if (!folder.isValidFor(version) && folder.holdsNew(name)) {
                name = folder.oldPathOf(name);
            }
        }
        return name;
    }


    private int retiredFolderOf(String path) {
        Set<String> givenBack = new HashSet<>();
        for (int i = folders.size() - 1; i >= 0; i--) {
            DataFolderRecord folder = folders.get(i);
            if (folder.holdsNew(path)) {
                givenBack.add(folder.newPath());
            }
            if (folder.holdsOld(path) && !givenBack.contains(folder.oldPath())) {
                return i;
            }
        }
        return -1;
    }


    private DataFolderRecord newestRenameFrom(int at) {
        DataFolderRecord newest = folders.get(at);
        for (DataFolderRecord later : folders.subList(at + 1, folders.size())) {
            if (later.oldPath().equals(newest.newPath())) {
                newest = later;
            }
        }
        return newest;
    }


    public String signature(String version) {
        StringBuilder signature = new StringBuilder("Minecraft " + version);
        folders.forEach(folder -> signature.append('\n').append(folder));
        return signature.toString();
    }


    public static DataFoldersList builtInList() {
        DataFoldersList folders = new DataFoldersList();
        for (Map<String, String> folder : BuiltInLists.read("minecraft-data-folders.json")) {
            folders.folder(folder.get("since"), folder.get("old"), folder.get("new"));
        }
        return folders;
    }
}
