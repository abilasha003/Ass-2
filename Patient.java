
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Patient implements Serializable {
    private final String id;
    private String name;
    private char gender; // 'M' or 'F'
    private LocalDate dob;
    private String currentBedId; // null if unassigned
    private final List<Prescription> prescriptions = new ArrayList<>();
    private final List<SystemLogEntry> medLog = new ArrayList<>();

    public Patient(String id, String name, char gender, LocalDate dob){
        this.id=id; this.name=name; this.gender=gender; this.dob=dob;
    }
    public String getId(){ return id; }
    public String getName(){ return name; }
    public void setName(String n){ this.name=n; }
    public char getGender(){ return gender; }
    public void setGender(char g){ this.gender=g; }
    public LocalDate getDob(){ return dob; }
    public void setDob(LocalDate d){ this.dob=d; }
    public String getCurrentBedId(){ return currentBedId; }
    public void setCurrentBedId(String bid){ this.currentBedId = bid; }
    public List<Prescription> getPrescriptions(){ return prescriptions; }
    public List<SystemLogEntry> getMedLog(){ return medLog; }
}
