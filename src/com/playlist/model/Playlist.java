package com.playlist.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Playlist implements Serializable {
    private String name;
    private List<String> songIds; 

    public Playlist(String name) {
        this.name = name;
        this.songIds = new ArrayList<>();
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<String> getSongIds() { return songIds; }

    public void addSongId(String songId) {
        if (!songIds.contains(songId)) {
            songIds.add(songId);
        }
    }

    public void removeSongId(String songId) {
        songIds.remove(songId);
    }
    
    @Override
    public String toString() {
        return name + " (" + songIds.size() + " bài)";
    }
}