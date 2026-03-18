package student.coffeeshopapp;

import javafx.beans.property.*;


public class User {
    private final IntegerProperty user_id;;
    private final StringProperty username;
    private final StringProperty password;
   // private final StringProperty role;

    public User(int user_id, String username,String password) {
        this.user_id = new SimpleIntegerProperty(user_id);
        this.username = new SimpleStringProperty(username);
        this.password = new SimpleStringProperty(password);
       // this.role = new SimpleStringProperty(role);
    }

    public int getUser_id() { return user_id.get(); }
    public String getUsername() { return username.get(); }
    public String getPassword() { return password.get(); }
   // public String getRole() { return role.get(); }

    public IntegerProperty user_idProperty() { return user_id; }
    public StringProperty usernameProperty() { return username; }
    public StringProperty passwordProperty() { return password; }
   // public StringProperty roleProperty() { return role; }
}