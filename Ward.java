import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Ward implements Serializable {
    private final String wardId;
    private final List<String> roomIdList = new ArrayList<>();

    public Ward(String wardId) { this.wardId = wardId; }

    public String getWardId() { return wardId; }
    public List<String> getRoomIdList() { return roomIdList; }
}
