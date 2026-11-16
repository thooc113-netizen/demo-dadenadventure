package main;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MusicManager {
    public List<File> allSongs = new ArrayList<>();
    public List<File> searchResults = new ArrayList<>();

    public MusicManager(String folderPath) {
        loadMusic(folderPath);
    }

    private void loadMusic(String folderPath) {
        File folder = new File(folderPath);
        if (folder.exists() && folder.isDirectory()) {
            File[] files = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".mp3"));
            if (files != null) {
                for (File file : files) {
                    allSongs.add(file);
                }
            }
        }
        searchResults.addAll(allSongs);
    }

    /** Stable English UI labels; original filenames remain untouched on disk. */
    public String trackLabel(File file) {
        return String.format(java.util.Locale.ROOT, "Track %02d", allSongs.indexOf(file) + 1);
    }
    public void search(String keyword) {
        searchResults.clear();
        if (keyword.isEmpty()) {
            searchResults.addAll(allSongs);
            return;
        }
        
        for (File file : allSongs) {
            if (trackLabel(file).toLowerCase(java.util.Locale.ROOT).contains(keyword.toLowerCase(java.util.Locale.ROOT))) {
                searchResults.add(file);
            }
        }
    }
}