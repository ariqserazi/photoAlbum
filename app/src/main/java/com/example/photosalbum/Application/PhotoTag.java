package com.example.photosalbum.Application;

import java.io.Serializable;

public class PhotoTag implements Serializable {
    private static final long serialVersionUID = 1L;

    public String tagval;
    public String tagname;
    /**
     *
     * @param name name of the Tag
     * @param value value of the tag
     */
    public PhotoTag(String name, String value){
        tagval=value;
        tagname=name;
    }
    /**
     *
     * @return gets the name of the tag
     */
    public String getName(){
        return tagname;
    }
    /**
     *
     * @param name sets this name to the name needed to change
     */
    public void setName(String name){
        tagname=name;
    }
    /**
     *
     * @return gets the value of the tag
     */
    public String getVal(){
        return tagval;
    }
    /**
     *
     * @param val takes the val variable and makes that the tag value for that tag
     */
    public void setVal(String val){
        tagval = val;
    }
    /**
     * ToString will print out the name and value of tag in this order
     */
    public String toString(){
        return tagname +": "+tagval;
    }

    /**
     * This is to check two tags are equal
     */
    public boolean equals(Object o){
        if(o==null||!(o instanceof PhotoTag)){
            return false;
        }
        PhotoTag other=(PhotoTag) o;
        return this.tagname.equals(other.tagname)&&this.tagval.equals(other.tagval);
    }

    @Override
    public int hashCode() {
        return (tagname + "\u0000" + tagval).hashCode();
    }
}
