package com.example.photosalbum.Application;

import android.net.Uri;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Objects;

public class photos implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String location;
    private String caption = "";
    private final ArrayList<PhotoTag> tags = new ArrayList<>();

    public photos(Uri uri) {
        this.location = uri.toString();
    }

    public Uri getlocation() {
        return Uri.parse(location);
    }

    public ArrayList<PhotoTag> getTags() {
        return tags;
    }

    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption == null ? "" : caption;
    }

    public boolean addTag(PhotoTag tag) {
        if (tag == null || tags.contains(tag)) {
            return false;
        }
        tags.add(tag);
        return true;
    }

    public boolean removeTag(PhotoTag tag) {
        return tags.remove(tag);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof photos)) {
            return false;
        }
        photos other = (photos) o;
        return Objects.equals(location, other.location);
    }

    @Override
    public int hashCode() {
        return Objects.hash(location);
    }
}
