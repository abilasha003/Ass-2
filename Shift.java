
import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

public class Shift implements Serializable {
    private final String staffId;
    private final LocalDate date;
    private final LocalTime start;
    private final LocalTime end;
    public Shift(String staffId, LocalDate date, LocalTime start, LocalTime end){
        if(!end.isAfter(start)) throw new IllegalArgumentException("Shift end must be after start");
        this.staffId=staffId; this.date=date; this.start=start; this.end=end;
    }
    public String getStaffId(){ return staffId; }
    public LocalDate getDate(){ return date; }
    public LocalTime getStart(){ return start; }
    public LocalTime getEnd(){ return end; }
    public long hours(){ return Duration.between(start, end).toHours(); }
}
