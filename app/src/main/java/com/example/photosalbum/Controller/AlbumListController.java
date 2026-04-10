package com.example.photosalbum.Controller;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.photosalbum.Application.Album;
import com.example.photosalbum.Application.PhotoAlbum;
import com.example.photosalbum.R;

import java.util.ArrayList;

public class AlbumListController extends AppCompatActivity {
    private ArrayList<Album> albums = new ArrayList<>();
    private ArrayAdapter<Album> adapter;
    private ListView albumListView;
    private EditText albumNameInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_album_list);

        TextView title = findViewById(R.id.Name);
        title.setText(R.string.app_name);

        albumListView = findViewById(R.id.AlbumList);
        albumNameInput = findViewById(R.id.AlbumName);
        Button addButton = findViewById(R.id.AddAlbum);
        Button editButton = findViewById(R.id.EditAlbum);
        Button deleteButton = findViewById(R.id.Delete);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, albums);
        albumListView.setAdapter(adapter);

        albumListView.setOnItemClickListener((parent, view, position, id) -> {
            Album tapped = albums.get(position);
            albumNameInput.setText(tapped.getName());
            openAlbum(tapped);
        });

        albumListView.setOnItemLongClickListener((parent, view, position, id) -> {
            Album tapped = albums.get(position);
            albumNameInput.setText(tapped.getName());
            Toast.makeText(this, "Selected " + tapped.getName(), Toast.LENGTH_SHORT).show();
            return true;
        });

        addButton.setOnClickListener(v -> addAlbum());
        editButton.setOnClickListener(v -> renameAlbum());
        deleteButton.setOnClickListener(v -> deleteAlbum());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAlbums();
    }

    private void loadAlbums() {
        albums.clear();
        albums.addAll(PhotoAlbum.loadAlbums(this));
        adapter.notifyDataSetChanged();
    }

    private void addAlbum() {
        String albumName = albumNameInput.getText().toString().trim();
        if (albumName.isEmpty()) {
            albumNameInput.setError("Enter an album name");
            return;
        }
        if (findAlbumByName(albumName) != null) {
            albumNameInput.setError("Album already exists");
            return;
        }

        Album album = new Album(albumName);
        albums.add(album);
        PhotoAlbum.saveAlbums(this, albums);
        albumNameInput.setText("");
        loadAlbums();
        openAlbum(album);
    }

    private void renameAlbum() {
        Album selectedAlbum = getSelectedAlbumFromInput();
        if (selectedAlbum == null) {
            Toast.makeText(this, "Enter or long-press an album name first", Toast.LENGTH_SHORT).show();
            return;
        }

        String newName = albumNameInput.getText().toString().trim();
        if (newName.isEmpty()) {
            albumNameInput.setError("Enter an album name");
            return;
        }

        Album existing = findAlbumByName(newName);
        if (existing != null && !existing.equals(selectedAlbum)) {
            albumNameInput.setError("Album already exists");
            return;
        }

        selectedAlbum.setAlbumName(newName);
        PhotoAlbum.saveAlbums(this, albums);
        loadAlbums();
    }

    private void deleteAlbum() {
        Album selectedAlbum = getSelectedAlbumFromInput();
        if (selectedAlbum == null) {
            Toast.makeText(this, "Enter or long-press an album name first", Toast.LENGTH_SHORT).show();
            return;
        }

        albums.remove(selectedAlbum);
        albumNameInput.setText("");
        PhotoAlbum.saveAlbums(this, albums);
        loadAlbums();
    }

    private void openAlbum(Album album) {
        Intent intent = new Intent(this, PhotoListController.class);
        intent.putExtra("albumName", album.getName());
        startActivity(intent);
    }

    private Album findAlbumByName(String albumName) {
        if (albumName == null) {
            return null;
        }

        for (Album album : albums) {
            if (album.getName().equals(albumName)) {
                return album;
            }
        }
        return null;
    }

    private Album getSelectedAlbumFromInput() {
        return findAlbumByName(albumNameInput.getText().toString().trim());
    }
}
