
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Prescription implements Serializable {
    private final String id;
    private final String doctorId;
    private final String patientId;
    private final LocalDateTime createdAt;
    private final List<Medication> meds = new ArrayList<>();
    public Prescription(String id, String doctorId, String patientId, LocalDateTime createdAt){
        this.id=id; this.doctorId=doctorId; this.patientId=patientId; this.createdAt=createdAt;
    }
    public String getId(){ return id; }
    public List<Medication> getMeds(){ return meds; }
}
