package com.example.photosalbum.Controller;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.photosalbum.Application.Album;
import com.example.photosalbum.Application.PhotoAlbum;
import com.example.photosalbum.Application.PhotoTag;
import com.example.photosalbum.Application.photos;
import com.example.photosalbum.R;

import java.util.ArrayList;

public class TagController extends AppCompatActivity {
    private String albumName;
    private int position;
    private Album currentAlbum;
    private photos currentPhoto;
    private ArrayAdapter<PhotoTag> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tag_controller);

        albumName = getIntent().getStringExtra("albumName");
        position = getIntent().getIntExtra("position", -1);

        if (!loadPhoto()) {
            finish();
            return;
        }

        ListView tagsList = findViewById(R.id.TagsList);
        EditText tagNameInput = findViewById(R.id.TagName);
        EditText tagValueInput = findViewById(R.id.TagVal);
        Button addButton = findViewById(R.id.AddTag);
        Button deleteButton = findViewById(R.id.DeleteTag);
        Button backButton = findViewById(R.id.TagBack);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, currentPhoto.getTags());
        tagsList.setAdapter(adapter);

        tagsList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int selectedPosition, long id) {
                PhotoTag tag = currentPhoto.getTags().get(selectedPosition);
                tagNameInput.setText(tag.getName());
                tagValueInput.setText(tag.getVal());
            }
        });

        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String tagName = tagNameInput.getText().toString().trim();
                String tagValue = tagValueInput.getText().toString().trim();
                if (tagName.isEmpty() || tagValue.isEmpty()) {
                    Toast.makeText(TagController.this, "Enter both a tag name and value", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (currentPhoto.addTag(new PhotoTag(tagName, tagValue))) {
                    savePhoto();
                    adapter.notifyDataSetChanged();
                    tagNameInput.setText("");
                    tagValueInput.setText("");
                } else {
                    Toast.makeText(TagController.this, "That tag already exists", Toast.LENGTH_SHORT).show();
                }
            }
        });

        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String tagName = tagNameInput.getText().toString().trim();
                String tagValue = tagValueInput.getText().toString().trim();
                if (currentPhoto.removeTag(new PhotoTag(tagName, tagValue))) {
                    savePhoto();
                    adapter.notifyDataSetChanged();
                    tagNameInput.setText("");
                    tagValueInput.setText("");
                } else {
                    Toast.makeText(TagController.this, "Tag not found", Toast.LENGTH_SHORT).show();
                }
            }
        });

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(TagController.this, CurrentPhotoController.class);
                intent.putExtra("albumName", albumName);
                intent.putExtra("position", position);
                startActivity(intent);
                finish();
            }
        });
    }

    private boolean loadPhoto() {
        currentAlbum = PhotoAlbum.findAlbum(this, albumName);
        if (currentAlbum == null) {
            return false;
        }
        currentPhoto = currentAlbum.getPhoto(position);
        return currentPhoto != null;
    }

    private void savePhoto() {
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
}
