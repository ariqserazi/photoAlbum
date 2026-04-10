package com.example.photosalbum.Controller;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.photosalbum.Application.Album;
import com.example.photosalbum.Application.PhotoAlbum;
import com.example.photosalbum.Application.PhotoTag;
import com.example.photosalbum.Application.photos;
import com.example.photosalbum.R;

import java.util.ArrayList;

public class CurrentPhotoController extends AppCompatActivity {
    private String albumName;
    private int position;
    private Album currentAlbum;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_current_photo);

        albumName = getIntent().getStringExtra("albumName");
        position = getIntent().getIntExtra("position", -1);

        if (!loadCurrentAlbum()) {
            finish();
            return;
        }

        Button backButton = findViewById(R.id.Photoback);
        Button nextButton = findViewById(R.id.Next);
        Button prevButton = findViewById(R.id.Prev);
        Button tagsButton = findViewById(R.id.editTags);
        Button moveButton = findViewById(R.id.movefolder);
        Button deleteButton = findViewById(R.id.DeletePhoto);

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openAlbum();
            }
        });

        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (position < currentAlbum.getPhotoCount() - 1) {
                    position++;
                    renderCurrentPhoto();
                }
            }
        });

        prevButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (position > 0) {
                    position--;
                    renderCurrentPhoto();
                }
            }
        });

        tagsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CurrentPhotoController.this, TagController.class);
                intent.putExtra("albumName", albumName);
                intent.putExtra("position", position);
                startActivity(intent);
            }
        });

        moveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CurrentPhotoController.this, MoveAlbumController.class);
                intent.putExtra("albumName", albumName);
                intent.putExtra("position", position);
                startActivity(intent);
            }
        });

        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteCurrentPhoto();
            }
        });

        renderCurrentPhoto();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!loadCurrentAlbum()) {
            finish();
            return;
        }
        renderCurrentPhoto();
    }

    private boolean loadCurrentAlbum() {
        currentAlbum = PhotoAlbum.findAlbum(this, albumName);
        return currentAlbum != null && currentAlbum.getPhotoCount() > 0;
    }

    private void renderCurrentPhoto() {
        photos currentPhoto = currentAlbum.getPhoto(position);
        if (currentPhoto == null) {
            finish();
            return;
        }

        ImageView imageView = findViewById(R.id.imageView2);
        TextView title = findViewById(R.id.CurrentPhoto);
        TextView tagDisplay = findViewById(R.id.tagdisplay);

        Uri uri = currentPhoto.getlocation();
        imageView.setImageURI(uri);
        title.setText(currentPhoto.getCaption().isEmpty() ? currentAlbum.getName() : currentPhoto.getCaption());

        StringBuilder builder = new StringBuilder();
        for (PhotoTag tag : currentPhoto.getTags()) {
            if (builder.length() > 0) {
                builder.append("  ");
            }
            builder.append(tag.toString());
        }
        tagDisplay.setText(builder.toString());
    }

    private void deleteCurrentPhoto() {
        currentAlbum.removePhoto(position);
        saveCurrentAlbum();

        if (currentAlbum.getPhotoCount() == 0) {
            openAlbum();
            return;
        }

        if (position >= currentAlbum.getPhotoCount()) {
            position = currentAlbum.getPhotoCount() - 1;
        }
        renderCurrentPhoto();
    }

    private void saveCurrentAlbum() {
        ArrayList<Album> albums = PhotoAlbum.loadAlbums(this);
        boolean updated = false;
        for (int i = 0; i < albums.size(); i++) {
            if (albums.get(i).getName().equals(currentAlbum.getName())) {
                albums.set(i, currentAlbum);
                updated = true;
                break;
            }
        }
        if (!updated) {
            albums.add(currentAlbum);
        }
        PhotoAlbum.saveAlbums(this, albums);
    }

    private void openAlbum() {
        Intent intent = new Intent(this, PhotoListController.class);
        intent.putExtra("albumName", albumName);
        startActivity(intent);
        finish();
    }
}
