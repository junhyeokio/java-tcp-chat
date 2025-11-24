package chat;

import java.io.*;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HashMap;

public class UserManager {
    private String fileName = "user_info.dat"; //file name that manage user
    private HashMap<String, User> users;

    public UserManager() { //// Importing existing membership information from a file at program start
        users = new HashMap<>();
        loadFile();
    }
    //register
    public synchronized boolean register(String id, String pw, String name, String email) {
        if (users.containsKey(id)) { //Dealing with subscription failure if the ID already exists
            return false;
        }
        //Password encryption
        String salt = makeSalt();
        String hash = hashing(pw, salt);
        //Create a new user object and save it to a map and file.
        User u = new User(id, hash, salt, name, email);
        users.put(id, u);
        saveFile();
        return true;
    }
    //LOGIN
    public synchronized boolean login(String id, String pw) {
    	//Find user information with ID
    	User u = users.get(id);
        if (u == null) return false;

        String inputHash = hashing(pw, u.salt);
        return inputHash.equals(u.pwHash);
    }
    //Check ID duplication
    public synchronized boolean exists(String id) {
        return users.containsKey(id);
    }
//Save user information to a file
    private void saveFile() {
        try {//Write the entire Map to a file using object serialization.
            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName));
            oos.writeObject(users);
            oos.close();
            System.out.println("Saved user info.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    //Read user information from file
    private void loadFile() {
        File f = new File(fileName);
        if (!f.exists()) return;

        try {// Read an object from a file and open it to Map
            ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f));
            users = (HashMap<String, User>) ois.readObject();
            ois.close();
            System.out.println("Loaded users: " + users.size());
        } catch (Exception e) {
            users = new HashMap<>();
        }
    }

    private String makeSalt() { //make encryption 
        try {
            SecureRandom r = new SecureRandom();
            byte[] b = new byte[16];
            r.nextBytes(b);
            
            StringBuilder sb = new StringBuilder();
            for (byte bb : b) sb.append(String.format("%02x", bb));
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }
    //Encrypt password with hash algorithm
    private String hashing(String pw, String salt) {
        try {// Add Salt by converting it to bytes
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] saltBytes = new byte[salt.length() / 2];
            for (int i = 0; i < saltBytes.length; i++) {
                int index = i * 2;
                int val = Integer.parseInt(salt.substring(index, index + 2), 16);
                saltBytes[i] = (byte) val;
            }
            md.update(saltBytes);
            //hashing password
            byte[] hash = md.digest(pw.getBytes());
            
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();//Converting bytes to hexadecimal strings
        } catch (Exception e) {
            return "";
        }
    }
}