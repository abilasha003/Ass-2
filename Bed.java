
import java.io.Serializable;

public class Bed implements Serializable {
    private final String id;   // e.g., W1-R3-B2
    private final String roomId;
    private String occupiedPatientId; // null if free
    public Bed(String id, String roomId){ this.id=id; this.roomId=roomId; }
    public String getId(){ return id; }
    public String getRoomId(){ return roomId; }
    public boolean isFree(){ return occupiedPatientId==null; }
    public String getOccupiedPatientId(){ return occupiedPatientId; }
    public void occupy(String pid){ this.occupiedPatientId = pid; }
    public void vacate(){ this.occupiedPatientId = null; }
}
