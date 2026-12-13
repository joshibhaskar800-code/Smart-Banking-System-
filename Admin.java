
import java.sql.Timestamp;

public class Admin {

    private int id;
    private String username;
    private String password;


    // Empty Constructor

    public Admin() {
    }


    // Full Constructor

    public Admin(
            int id,
            String username,
            String password) {

        this.id = id;
        this.username = username;
        this.password = password;
    }


    // ID

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    // Username

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }


    // Password

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }


    // To String

    @Override
    public String toString() {

        return "Admin{" +
                "id=" + id +
                ", username='" + username + '\'' +
                '}';
    }
}

