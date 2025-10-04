import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

public class Medication implements Serializable {
    private final String medicationName;
    private final String doseAmount;
    private final LocalTime[] dailyTimes;
    private final LocalDate startDate;
    private final LocalDate endDate;

    public Medication(String medicationName, String doseAmount, LocalTime[] dailyTimes, LocalDate startDate, LocalDate endDate) {
        this.medicationName = medicationName;
        this.doseAmount = doseAmount;
        this.dailyTimes = dailyTimes;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public String getMedicationName() { return medicationName; }
    public String getDoseAmount() { return doseAmount; }
    public LocalTime[] getDailyTimes() { return dailyTimes; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
}
