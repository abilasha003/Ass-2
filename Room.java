import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Room implements Serializable {
    private final String roomId;
    private final String wardId;
    private final List<String> bedIdList = new ArrayList<>();

    public Room(String roomId, String wardId) {
        this.roomId = roomId;
        this.wardId = wardId;
    }

    public String getRoomId() { return roomId; }
    public List<String> getBedIdList() { return bedIdList; }
}
