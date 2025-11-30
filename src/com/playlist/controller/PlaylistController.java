package com.playlist.controller;

import com.playlist.data.DataStorage;
import com.playlist.model.Playlist;
import java.util.ArrayList;
import java.util.List;

public class PlaylistController {
    private List<Playlist> playlistList;

    public PlaylistController() {
        this.playlistList = DataStorage.loadPlaylists();
    }

    public List<Playlist> getAllPlaylists() {
        return new ArrayList<>(playlistList);
    }

    // Tạo Playlist mới
    public void createPlaylist(String name) {
        if (name == null || name.trim().isEmpty()) return;
        
        boolean exists = playlistList.stream().anyMatch(p -> p.getName().equalsIgnoreCase(name));
        if (exists) return; 

        playlistList.add(new Playlist(name.trim()));
        DataStorage.savePlaylists(playlistList);
    }
    
    public boolean deletePlaylist(String name) {
        boolean removed = playlistList.removeIf(p -> p.getName().equals(name));
        if (removed) {
            DataStorage.savePlaylists(playlistList);
        }
        return removed;
    }

    public void addSongToPlaylist(String playlistName, String songId) {
        for (Playlist p : playlistList) {
            if (p.getName().equals(playlistName)) {
                p.addSongId(songId);
                DataStorage.savePlaylists(playlistList);
                return;
            }
        }
    }
    
    public void removeSongFromPlaylist(String playlistName, String songId) {
        for (Playlist p : playlistList) {
            if (p.getName().equals(playlistName)) {
                p.removeSongId(songId);
                DataStorage.savePlaylists(playlistList);
                return;
            }
        }
    }
}