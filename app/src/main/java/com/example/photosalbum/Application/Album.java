package com.example.photosalbum.Application;

import android.net.Uri;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Objects;

public class Album implements Serializable {
    private static final long serialVersionUID = 1L;

    private String albumName;
    private ArrayList<photos> photos = new ArrayList<>();

    public Album(String albumName) {
        this.albumName = albumName;
    }

    public String getName() {
        return albumName;
    }

    public void setAlbumName(String newAlbumName) {
        this.albumName = newAlbumName;
    }

    public ArrayList<photos> getPhotos() {
        return photos;
    }

    public void setPhotos(ArrayList<photos> photos) {
        this.photos = photos == null ? new ArrayList<>() : photos;
    }

    public int getPhotoCount() {
        return photos.size();
    }

    public boolean addPhoto(photos photo) {
        if (photo == null || containsPhoto(photo.getlocation())) {
            return false;
        }
        photos.add(photo);
        return true;
    }

    public photos getPhoto(int position) {
        if (position < 0 || position >= photos.size()) {
            return null;
        }
        return photos.get(position);
    }

    public void removePhoto(int position) {
        if (position >= 0 && position < photos.size()) {
            photos.remove(position);
        }
    }

    public void removePhoto(photos photo) {
        photos.remove(photo);
    }

    public boolean containsPhoto(Uri uri) {
        if (uri == null) {
            return false;
        }
        for (photos photo : photos) {
            if (uri.equals(photo.getlocation())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return albumName + " (" + getPhotoCount() + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Album)) {
            return false;
        }
        Album other = (Album) o;
        return Objects.equals(albumName, other.albumName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(albumName);
    }
}
