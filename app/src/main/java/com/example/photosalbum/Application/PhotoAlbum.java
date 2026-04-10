package com.example.photosalbum.Application;

import android.content.Context;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;

public class PhotoAlbum implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final String FILE_NAME = "photoalbum.ser";

    private ArrayList<Album> albums = new ArrayList<>();

    public ArrayList<Album> getAlbums() {
        return albums;
    }

    public void setAlbums(ArrayList<Album> albums) {
        this.albums = albums == null ? new ArrayList<>() : albums;
    }

    public static PhotoAlbum loadFromDisk(Context context) {
        try (FileInputStream fis = context.openFileInput(FILE_NAME);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            Object loaded = ois.readObject();
            if (loaded instanceof PhotoAlbum) {
                PhotoAlbum album = (PhotoAlbum) loaded;
                if (album.albums == null) {
                    album.albums = new ArrayList<>();
                }
                return album;
            }
        } catch (FileNotFoundException e) {
            return new PhotoAlbum();
        } catch (IOException | ClassNotFoundException e) {
            return new PhotoAlbum();
        }
        return new PhotoAlbum();
    }

    public void saveToDisk(Context context) {
        try (FileOutputStream fos = context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(this);
        } catch (IOException ignored) {
        }
    }

    public static ArrayList<Album> loadAlbums(Context context) {
        return new ArrayList<>(loadFromDisk(context).getAlbums());
    }

    public static void saveAlbums(Context context, ArrayList<Album> albums) {
        PhotoAlbum photoAlbum = new PhotoAlbum();
        photoAlbum.setAlbums(albums);
        photoAlbum.saveToDisk(context);
    }

    public static Album findAlbum(Context context, String albumName) {
        if (albumName == null) {
            return null;
        }
        for (Album album : loadAlbums(context)) {
            if (albumName.equals(album.getName())) {
                return album;
            }
        }
        return null;
    }
}
