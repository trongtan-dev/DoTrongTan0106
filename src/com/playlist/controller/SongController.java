package com.playlist.controller;

import com.playlist.data.DataStorage;
import com.playlist.model.Song;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class SongController {
    private List<Song> songList;

    public SongController() {
        this.songList = DataStorage.loadSongs();
    }

    public List<Song> getAllSongs() {
        return new ArrayList<>(songList);
    }

    public void addSong(Song song) {
        songList.add(song);
        DataStorage.saveSongs(songList);
    }

    public boolean deleteSong(String songId) {
        boolean removed = songList.removeIf(song -> song.getId().equals(songId));
        if (removed) {
            DataStorage.saveSongs(songList);
        }
        return removed;
    }

    public List<Song> searchSongs(String keyword) {
        String lowerCaseKeyword = keyword.toLowerCase();
        return songList.stream()
                .filter(song -> song.getTitle().toLowerCase().contains(lowerCaseKeyword) ||
                                 song.getArtist().toLowerCase().contains(lowerCaseKeyword))
                .collect(Collectors.toList());
    }

    public boolean updateSong(String id, String newTitle, String newArtist, int newDuration) {
        for (Song song : songList) {
            if (song.getId().equals(id)) {
                song.setTitle(newTitle);
                song.setArtist(newArtist);
                song.setDurationSeconds(newDuration);
                DataStorage.saveSongs(songList);
                return true;
            }
        }
        return false;
    }
}