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

    public void search(String keyword) {
        searchResults.clear();
        if (keyword.isEmpty()) {
            searchResults.addAll(allSongs);
            return;
        }
        
        for (File file : allSongs) {
            if (file.getName().toLowerCase().contains(keyword.toLowerCase())) {
                searchResults.add(file);
            }
        }
    }
}