package com.playlist.view;

import com.playlist.controller.SongController;
import com.playlist.controller.PlaylistController;
import com.playlist.model.Song;
import com.playlist.model.Playlist;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.UUID;

public class MainFrame extends JFrame {
    private SongController songController;
    private PlaylistController playlistController;
    
    private JTable songTable;
    private DefaultTableModel songTableModel;
    private JTextField txtTitle, txtArtist, txtDuration, txtSearch;
    
    private JList<Playlist> playlistJList;
    private DefaultListModel<Playlist> playlistListModel;
    private JComboBox<String> songIdComboBox;
    private JButton btnCreatePlaylist, btnDeletePlaylist, btnAddSongToPlaylist, btnRemoveSongFromPlaylist;
    private JTable playlistSongTable;
    private DefaultTableModel playlistSongTableModel;


    public MainFrame() {
        super("Simple Playlist Manager");
        songController = new SongController();
        playlistController = new PlaylistController();
        initializeComponents();
        loadSongsToTable(songController.getAllSongs());
        loadPlaylistsToList();
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null); 
        setVisible(true);
    }

    private void initializeComponents() {
        setLayout(new BorderLayout(10, 10));
        
        
        JPanel topPanel = createSongControlPanel();
        add(topPanel, BorderLayout.NORTH);

        JSplitPane centerSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        
        centerSplit.setLeftComponent(createSongTablePanel());
        centerSplit.setRightComponent(createPlaylistPanel());
        
        add(centerSplit, BorderLayout.CENTER);
        
        centerSplit.setDividerLocation(550); 
        
        setupListeners();
    }
    
    private JPanel createSongControlPanel() {
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 5, 5)); 
        inputPanel.setBorder(BorderFactory.createTitledBorder("Thêm Bài Hát"));
        
        txtTitle = new JTextField(20);
        txtArtist = new JTextField(20);
        txtDuration = new JTextField(20);
        
        inputPanel.add(new JLabel("Tiêu đề:"));
        inputPanel.add(txtTitle);
        inputPanel.add(new JLabel("Nghệ sĩ:"));
        inputPanel.add(txtArtist);
        inputPanel.add(new JLabel("Thời lượng (giây):"));
        inputPanel.add(txtDuration);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton btnAdd = new JButton("➕ Thêm Bài Hát");
        JButton btnDelete = new JButton("❌ Xóa Bài Hát");
        txtSearch = new JTextField(15);
        JButton btnSearch = new JButton("🔍 Tìm Kiếm");
        
        actionPanel.add(btnAdd);
        actionPanel.add(btnDelete);
        actionPanel.add(new JLabel("Keyword:"));
        actionPanel.add(txtSearch);
        actionPanel.add(btnSearch);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(actionPanel, BorderLayout.SOUTH);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        btnAdd.addActionListener(e -> addSong());
        btnDelete.addActionListener(e -> deleteSong());
        btnSearch.addActionListener(e -> searchSongs());
        
        return topPanel;
    }
    
    private JScrollPane createSongTablePanel() {
        String[] columnNames = {"ID", "Tiêu đề", "Nghệ sĩ", "Thời lượng (s)"};
        songTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column != 0; 
            }
        };
        songTable = new JTable(songTableModel);
        
        songTable.getColumnModel().getColumn(0).setPreferredWidth(0);
        songTable.getColumnModel().getColumn(0).setMinWidth(0);
        songTable.getColumnModel().getColumn(0).setMaxWidth(0);
        
        JScrollPane scrollPane = new JScrollPane(songTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Tất cả Bài hát (Kéo đúp để sửa)"));
        return scrollPane;
    }

    private JPanel createPlaylistPanel() {
        JPanel playlistPanel = new JPanel(new BorderLayout(5, 5));
        
        playlistListModel = new DefaultListModel<>();
        playlistJList = new JList<>(playlistListModel);
        playlistJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScrollPane = new JScrollPane(playlistJList);
        listScrollPane.setPreferredSize(new Dimension(200, 150));
        listScrollPane.setBorder(BorderFactory.createTitledBorder("Danh sách Playlist"));
        
        String[] plSongColumns = {"ID", "Tiêu đề", "Nghệ sĩ"};
        playlistSongTableModel = new DefaultTableModel(plSongColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        };
        playlistSongTable = new JTable(playlistSongTableModel);
        playlistSongTable.getColumnModel().getColumn(0).setPreferredWidth(0);
        playlistSongTable.getColumnModel().getColumn(0).setMinWidth(0);
        playlistSongTable.getColumnModel().getColumn(0).setMaxWidth(0);
        JScrollPane tableScrollPane = new JScrollPane(playlistSongTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("Bài hát trong Playlist đã chọn"));

        
        JPanel plControlPanel = new JPanel(new GridLayout(1, 2, 5, 5));
        btnCreatePlaylist = new JButton("➕ Tạo PL");
        btnDeletePlaylist = new JButton("❌ Xóa PL");
        plControlPanel.add(btnCreatePlaylist);
        plControlPanel.add(btnDeletePlaylist);

        JPanel plListArea = new JPanel(new BorderLayout());
        plListArea.add(listScrollPane, BorderLayout.CENTER);
        plListArea.add(plControlPanel, BorderLayout.SOUTH); 
        
        JPanel plSongActionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        btnAddSongToPlaylist = new JButton("Thêm vào PL");
        btnRemoveSongFromPlaylist = new JButton("Xóa khỏi PL");
        songIdComboBox = new JComboBox<>(); 
        loadSongsToComboBox(); 

        plSongActionPanel.add(new JLabel("Bài hát:"));
        plSongActionPanel.add(songIdComboBox);
        plSongActionPanel.add(btnAddSongToPlaylist);
        plSongActionPanel.add(btnRemoveSongFromPlaylist);
        
        JSplitPane plSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, plListArea, tableScrollPane);
        plSplit.setDividerLocation(200); 
        
        playlistPanel.add(plSplit, BorderLayout.CENTER);
        playlistPanel.add(plSongActionPanel, BorderLayout.SOUTH); 
        
        return playlistPanel;
    }
    
    private void setupListeners() {
        songTableModel.addTableModelListener(e -> {
            if (e.getType() == e.UPDATE) {
                if (e.getLastRow() == e.getFirstRow()) {
                    updateSong(e.getFirstRow());
                }
            }
        });
        
        playlistJList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                displayPlaylistSongs();
            }
        });

        btnCreatePlaylist.addActionListener(e -> createPlaylist());
        btnDeletePlaylist.addActionListener(e -> deletePlaylist());
        btnAddSongToPlaylist.addActionListener(e -> addSongToSelectedPlaylist());
        btnRemoveSongFromPlaylist.addActionListener(e -> removeSongFromSelectedPlaylist());
    }



    private void loadSongsToTable(List<Song> songs) {
        songTableModel.setRowCount(0); 
        for (Song song : songs) {
            songTableModel.addRow(new Object[]{song.getId(), song.getTitle(), song.getArtist(), song.getDurationSeconds()});
        }
        loadSongsToComboBox();
    }
    
    private void loadSongsToComboBox() {
        songIdComboBox.removeAllItems();
        songIdComboBox.addItem("--- Chọn bài hát ---");
        for (Song song : songController.getAllSongs()) {
            songIdComboBox.addItem(song.getId() + " | " + song.getTitle()); 
        }
    }

    private void addSong() {
        try {
            String title = txtTitle.getText().trim();
            String artist = txtArtist.getText().trim();
            int duration = Integer.parseInt(txtDuration.getText().trim());

            if (title.isEmpty() || artist.isEmpty() || duration <= 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ và thời lượng phải lớn hơn 0!", "Lỗi Input", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String id = UUID.randomUUID().toString();
            Song newSong = new Song(id, title, artist, duration);
            songController.addSong(newSong);

            loadSongsToTable(songController.getAllSongs()); 
            
            txtTitle.setText("");
            txtArtist.setText("");
            txtDuration.setText("");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Thời lượng phải là số nguyên hợp lệ!", "Lỗi Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSong() {
        int selectedRow = songTable.getSelectedRow();
        if (selectedRow >= 0) {
            int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xóa bài hát này?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                String songId = (String) songTableModel.getValueAt(selectedRow, 0); 
                
                for (Playlist p : playlistController.getAllPlaylists()) {
                    p.removeSongId(songId);
                }
                
                if (songController.deleteSong(songId)) {
                    loadPlaylistsToList(); 
                    loadSongsToTable(songController.getAllSongs()); 
                    displayPlaylistSongs(); 
                    
                    JOptionPane.showMessageDialog(this, "Xóa bài hát thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn bài hát để xóa.", "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void updateSong(int row) {
        try {
            String id = (String) songTableModel.getValueAt(row, 0);
            String title = (String) songTableModel.getValueAt(row, 1);
            String artist = (String) songTableModel.getValueAt(row, 2);
            int duration = Integer.parseInt(songTableModel.getValueAt(row, 3).toString());
            
            if (title.trim().isEmpty() || artist.trim().isEmpty() || duration <= 0) {
                 JOptionPane.showMessageDialog(this, "Thông tin cập nhật không hợp lệ.", "Lỗi Cập nhật", JOptionPane.ERROR_MESSAGE);
                 loadSongsToTable(songController.getAllSongs()); 
                 return;
            }

            if (songController.updateSong(id, title, artist, duration)) {
                 loadSongsToComboBox();
                 displayPlaylistSongs();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Thời lượng phải là số nguyên hợp lệ!", "Lỗi Cập nhật", JOptionPane.ERROR_MESSAGE);
            loadSongsToTable(songController.getAllSongs()); 
        }
    }

    private void searchSongs() {
        String keyword = txtSearch.getText().trim();
        List<Song> results = songController.searchSongs(keyword);
        loadSongsToTable(results);
        
        if (results.isEmpty() && !keyword.isEmpty()) {
             JOptionPane.showMessageDialog(this, "Không tìm thấy bài hát nào khớp với từ khóa.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    

    private void loadPlaylistsToList() {
        playlistListModel.clear();
        for (Playlist playlist : playlistController.getAllPlaylists()) {
            playlistListModel.addElement(playlist);
        }
    }

    private void createPlaylist() {
        String name = JOptionPane.showInputDialog(this, "Nhập tên Playlist mới:");
        if (name != null && !name.trim().isEmpty()) {
            playlistController.createPlaylist(name.trim());
            loadPlaylistsToList();
        }
    }
    
    private void deletePlaylist() {
        Playlist selectedPlaylist = playlistJList.getSelectedValue();
        if (selectedPlaylist != null) {
            int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xóa Playlist '" + selectedPlaylist.getName() + "'?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (playlistController.deletePlaylist(selectedPlaylist.getName())) {
                    loadPlaylistsToList();
                    playlistSongTableModel.setRowCount(0);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn Playlist để xóa.", "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void displayPlaylistSongs() {
        Playlist selectedPlaylist = playlistJList.getSelectedValue();
        playlistSongTableModel.setRowCount(0);

        if (selectedPlaylist == null) return;
        
        List<String> songIds = selectedPlaylist.getSongIds();
        List<Song> allSongs = songController.getAllSongs();
        
        for (String id : songIds) {
            Song song = allSongs.stream()
                                .filter(s -> s.getId().equals(id))
                                .findFirst()
                                .orElse(null);
            
            if (song != null) {
                playlistSongTableModel.addRow(new Object[]{song.getId(), song.getTitle(), song.getArtist()});
            }
        }
    }
    
    private String getSelectedSongIdFromComboBox() {
        String selectedItem = (String) songIdComboBox.getSelectedItem();
        
        if (selectedItem == null || selectedItem.startsWith("---")) {
            return null;
        }
        
        String[] parts = selectedItem.split(" \\| ", 2);
        
        if (parts.length > 0) {
            return parts[0]; 
        }
        return null;
    }

    private void addSongToSelectedPlaylist() {
        Playlist selectedPlaylist = playlistJList.getSelectedValue();
        String songId = getSelectedSongIdFromComboBox();
        
        if (selectedPlaylist == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một Playlist.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (songId == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một Bài hát để thêm.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        playlistController.addSongToPlaylist(selectedPlaylist.getName(), songId);
        
        loadPlaylistsToList(); 
        displayPlaylistSongs();
    }
    
    private void removeSongFromSelectedPlaylist() {
        Playlist selectedPlaylist = playlistJList.getSelectedValue();
        int selectedRow = playlistSongTable.getSelectedRow();
        
        if (selectedPlaylist == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một Playlist.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn Bài hát trong Playlist để xóa.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
            
        }
        
        String songIdToRemove = (String) playlistSongTableModel.getValueAt(selectedRow, 0);
        
        playlistController.removeSongFromPlaylist(selectedPlaylist.getName(), songIdToRemove);
        
        loadPlaylistsToList(); 
        displayPlaylistSongs();
    }
}