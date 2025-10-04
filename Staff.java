
import java.io.Serializable;
import java.util.Objects;

public abstract class Staff implements Serializable {
    private final String id;
    private String name;
    private String username;
    private String password;
    Staff(String id, String name, String username, String password){
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.username = Objects.requireNonNull(username);
        this.password = Objects.requireNonNull(password);
    }
    public String getId(){ return id; }
    public String getName(){ return name; }
    public void setName(String n){ this.name=n; }
    public String getUsername(){ return username; }
    public void setUsername(String u){ this.username=u; }
    public String getPassword(){ return password; }
    public void setPassword(String p){ this.password=p; }
}
