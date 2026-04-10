package com.example.photosalbum.Application;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;

/**class which tracks each user using the app
 * @author Daniel Teytel and Ariq Serazi
 */

public class User implements Serializable {
    public ArrayList<Album> Albums;
    public String Username;
    public static final String storeDir = "ser";
    public static final String storeFile = "users.ser";

    /**
     * creates instance of user and serializes it to a file
     *
     * @param username the username of the user object
     * @throws IOException            throws exception if no file is present.
     * @throws ClassNotFoundException
     */
    public User(String username) throws IOException, ClassNotFoundException {
        this.Username = username;

        File filelocation = new File(storeFile);
        filelocation.createNewFile();
        try {
            FileInputStream fileIn = new FileInputStream(filelocation);
            ObjectInputStream in = new ObjectInputStream(fileIn);
            ArrayList<User> userlist = new ArrayList<User>();
            try {
                userlist = (ArrayList<User>) in.readObject();
            } catch (ClassNotFoundException i) {
                System.out.print("ok");
            }
            in.close();
            fileIn.close();
            userlist.add(this);
            SerializeUser(filelocation, userlist);
        } catch (IOException e) {
            System.out.print("empty");
        }
    }

    /**
     * returns the username of the user object
     *
     * @return the user's username
     */
    public String getUsername() {
        return Username;
    }

    /**
     * serializes the list of users to a file
     *
     * @param loc      location of the file to which you are serializing
     * @param userlist list which is being serialized
     */
    public static void SerializeUser(File loc, ArrayList<User> userlist) {
        try {
            FileOutputStream fileOut = new FileOutputStream(loc);
            ObjectOutputStream out = new ObjectOutputStream(fileOut);
            out.writeObject(userlist);
            out.close();
            fileOut.close();
        } catch (IOException e) {
            System.out.print("e");
        }
        return;
    }

    /**
     * returns the users username as a string
     */
    public String toString() {
        return Username;
    }
}