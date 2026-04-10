package com.example.photosalbum.Controller;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.photosalbum.Application.Album;
import com.example.photosalbum.Application.PhotoAlbum;
import com.example.photosalbum.Application.PhotoTag;
import com.example.photosalbum.Application.RecyclerAdapter;
import com.example.photosalbum.Application.photos;
import com.example.photosalbum.R;

import java.util.ArrayList;
import java.util.Locale;

public class PhotoListController extends AppCompatActivity {
    private Album currentAlbum;
    private String albumName;
    private final ArrayList<photos> displayedPhotos = new ArrayList<>();
    private RecyclerAdapter adapter;
    private TextView photoCountText;
    private EditText tagNameInput;
    private EditText tagValueInput;
    private boolean filterApplied;

    private final ActivityResultLauncher<String[]> photoPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenMultipleDocuments(), uris -> {
                if (uris == null || uris.isEmpty()) {
                    return;
                }

                int addedCount = 0;
                int skippedCount = 0;
                for (Uri uri : uris) {
                    if (addPhotoToAlbum(uri)) {
                        addedCount++;
                    } else {
                        skippedCount++;
                    }
                }

                if (addedCount > 0) {
                    saveCurrentAlbum();
                    refreshDisplayedPhotos();
                    Toast.makeText(this, "Added " + addedCount + " photo(s)", Toast.LENGTH_SHORT).show();
                }

                if (skippedCount > 0) {
                    Toast.makeText(this, "Skipped " + skippedCount + " duplicate photo(s)", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photo_list);

        albumName = getIntent().getStringExtra("albumName");
        if (albumName == null) {
            Album passedAlbum = (Album) getIntent().getSerializableExtra("curAlbum");
            if (passedAlbum != null) {
                albumName = passedAlbum.getName();
            }
        }

        currentAlbum = PhotoAlbum.findAlbum(this, albumName);
        if (currentAlbum == null) {
            finish();
            return;
        }

        TextView currentAlbumName = findViewById(R.id.CurrAlbumName);
        currentAlbumName.setText(currentAlbum.getName());
        photoCountText = findViewById(R.id.totalPhotos);
        tagNameInput = findViewById(R.id.TagName);
        tagValueInput = findViewById(R.id.TagVal);
        RecyclerView photoList = findViewById(R.id.PhotoList);
        Button addButton = findViewById(R.id.addPhoto);
        Button backButton = findViewById(R.id.Back);
        Button filterButton = findViewById(R.id.Filter);

        displayedPhotos.addAll(currentAlbum.getPhotos());
        adapter = new RecyclerAdapter(this, displayedPhotos, currentAlbum.getName());
        photoList.setLayoutManager(new GridLayoutManager(this, 3));
        photoList.setHasFixedSize(true);
        photoList.setAdapter(adapter);
        updatePhotoCount();

        addButton.setOnClickListener(view -> openPicker());
        filterButton.setOnClickListener(view -> filterPhotos());
        backButton.setOnClickListener(view -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        currentAlbum = PhotoAlbum.findAlbum(this, albumName);
        if (currentAlbum == null) {
            finish();
            return;
        }

        adapter.setAlbumName(currentAlbum.getName());
        refreshDisplayedPhotos();
    }

    private void openPicker() {
        photoPickerLauncher.launch(new String[]{"image/*"});
    }

    private boolean addPhotoToAlbum(Uri uri) {
        if (uri == null || currentAlbum.containsPhoto(uri)) {
            return false;
        }

        try {
            getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (SecurityException ignored) {
        }

        photos photo = new photos(uri);
        photo.setCaption(readDisplayName(uri));
        return currentAlbum.addPhoto(photo);
    }

    private String readDisplayName(Uri uri) {
        String[] projection = {OpenableColumns.DISPLAY_NAME};
        try (android.database.Cursor cursor = getContentResolver().query(uri, projection, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0) {
                    return cursor.getString(index);
                }
            }
        }
        return "";
    }

    private void filterPhotos() {
        String tagName = tagNameInput.getText().toString().trim();
        String tagValue = tagValueInput.getText().toString().trim().toLowerCase(Locale.US);
        filterApplied = !tagName.isEmpty() || !tagValue.isEmpty();

        displayedPhotos.clear();
        if (!filterApplied) {
            displayedPhotos.addAll(currentAlbum.getPhotos());
        } else {
            for (photos photo : currentAlbum.getPhotos()) {
                for (PhotoTag tag : photo.getTags()) {
                    boolean nameMatches = tagName.isEmpty() || tag.getName().equalsIgnoreCase(tagName);
                    boolean valueMatches = tagValue.isEmpty() || tag.getVal().toLowerCase(Locale.US).contains(tagValue);
                    if (nameMatches && valueMatches) {
                        displayedPhotos.add(photo);
                        break;
                    }
                }
            }
        }

        adapter.notifyDataSetChanged();
        updatePhotoCount();
        if (filterApplied && displayedPhotos.isEmpty()) {
            Toast.makeText(this, "No matching photos found", Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshDisplayedPhotos() {
        if (filterApplied) {
            filterPhotos();
            return;
        }

        displayedPhotos.clear();
        displayedPhotos.addAll(currentAlbum.getPhotos());
        adapter.notifyDataSetChanged();
        updatePhotoCount();
    }

    private void updatePhotoCount() {
        photoCountText.setText("Photos (" + displayedPhotos.size() + ")");
    }

    private void saveCurrentAlbum() {
        ArrayList<Album> allAlbums = PhotoAlbum.loadAlbums(this);
        for (int i = 0; i < allAlbums.size(); i++) {
            if (allAlbums.get(i).getName().equals(currentAlbum.getName())) {
                allAlbums.set(i, currentAlbum);
                PhotoAlbum.saveAlbums(this, allAlbums);
                return;
            }
        }
        allAlbums.add(currentAlbum);
        PhotoAlbum.saveAlbums(this, allAlbums);
    }
}
