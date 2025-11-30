package com.playlist.data;

import com.playlist.model.Song;
import com.playlist.model.Playlist;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DataStorage {
    private static final String SONGS_FILE = "songs.dat";
    private static final String PLAYLISTS_FILE = "playlists.dat";

    public static void saveSongs(List<Song> songs) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SONGS_FILE))) {
            oos.writeObject(songs);
        } catch (IOException e) {
            System.err.println("Lỗi khi lưu Songs: " + e.getMessage());
        }
    }

    public static List<Song> loadSongs() {
        File file = new File(SONGS_FILE);
        if (!file.exists()) return new ArrayList<>();

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(SONGS_FILE))) {
            return (List<Song>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Lỗi khi tải Songs: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static void savePlaylists(List<Playlist> playlists) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(PLAYLISTS_FILE))) {
            oos.writeObject(playlists);
        } catch (IOException e) {
            System.err.println("Lỗi khi lưu Playlists: " + e.getMessage());
        }
    }

    public static List<Playlist> loadPlaylists() {
        File file = new File(PLAYLISTS_FILE);
        if (!file.exists()) return new ArrayList<>();

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(PLAYLISTS_FILE))) {
            return (List<Playlist>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Lỗi khi tải Playlists: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}