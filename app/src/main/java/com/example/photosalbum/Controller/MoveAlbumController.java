package com.example.photosalbum.Controller;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.photosalbum.Application.Album;
import com.example.photosalbum.Application.PhotoAlbum;
import com.example.photosalbum.Application.photos;
import com.example.photosalbum.R;

import java.util.ArrayList;

public class MoveAlbumController extends AppCompatActivity {
    private String albumName;
    private int position;
    private ArrayList<Album> otherAlbums = new ArrayList<>();
    private photos currentPhoto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_move_albums);

        albumName = getIntent().getStringExtra("albumName");
        position = getIntent().getIntExtra("position", -1);

        ArrayList<Album> allAlbums = PhotoAlbum.loadAlbums(this);
        Album currentAlbum = null;
        for (Album album : allAlbums) {
            if (album.getName().equals(albumName)) {
                currentAlbum = album;
                break;
            }
        }

        if (currentAlbum == null) {
            finish();
            return;
        }

        currentPhoto = currentAlbum.getPhoto(position);
        if (currentPhoto == null) {
            finish();
            return;
        }

        for (Album album : allAlbums) {
            if (!album.getName().equals(albumName)) {
                otherAlbums.add(album);
            }
        }

        ListView moveAlbumList = findViewById(R.id.MoveAlbumList);
        ArrayAdapter<Album> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, otherAlbums);
        moveAlbumList.setAdapter(adapter);
        moveAlbumList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int selectedPosition, long id) {
                movePhoto(otherAlbums.get(selectedPosition));
            }
        });
    }

    private void movePhoto(Album targetAlbum) {
        ArrayList<Album> allAlbums = PhotoAlbum.loadAlbums(this);
        Album sourceAlbum = null;
        Album destinationAlbum = null;

        for (Album album : allAlbums) {
            if (album.getName().equals(albumName)) {
                sourceAlbum = album;
            } else if (album.getName().equals(targetAlbum.getName())) {
                destinationAlbum = album;
            }
        }

        if (sourceAlbum == null || destinationAlbum == null || currentPhoto == null) {
            finish();
            return;
        }

        if (destinationAlbum.containsPhoto(currentPhoto.getlocation())) {
            Toast.makeText(this, "Photo already exists in that album", Toast.LENGTH_SHORT).show();
            return;
        }

        sourceAlbum.removePhoto(currentPhoto);
        destinationAlbum.addPhoto(currentPhoto);
        PhotoAlbum.saveAlbums(this, allAlbums);

        Intent intent = new Intent(this, PhotoListController.class);
        intent.putExtra("albumName", destinationAlbum.getName());
        startActivity(intent);
        finish();
    }
}
