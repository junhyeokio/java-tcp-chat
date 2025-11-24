package chat;

import java.io.Serializable;
//Use serialization to file objects
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    public String id; //id
    public String pwHash; //password hash
    public String salt; //hash string
    public String name; //name
    public String email; //email

    //Initializes the object by receiving user information.
    public User(String id, String pwHash, String salt, String name, String email) {
        this.id = id;
        this.pwHash = pwHash;
        this.salt = salt;
        this.name = name;
        this.email = email;
    }
}