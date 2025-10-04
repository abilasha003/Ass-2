
import java.io.File;
import java.io.Serializable;
import java.time.*;
import java.util.*;

/**
 * CareHome (MAIN) — Simple Phase-1 implementation using only the classes you listed.
 * Run:
 *   javac *.java
 *   java CareHome
 */
public class CareHome implements Serializable {

    // ---- State ----
    private final Map<String, Staff> staffById = new HashMap<>();
    private final Map<String, Patient> patientsById = new HashMap<>();
    private final Map<String, Bed> bedsById = new HashMap<>();
    private final Map<String, Room> roomsById = new HashMap<>();
    private final List<Shift> shifts = new ArrayList<>();
    private final List<SystemLogEntry> audit = new ArrayList<>();

    public CareHome() {
        buildLayoutUnique("s4118396"); // keeps your submission unique
    }

    private void buildLayoutUnique(String studentId) {
        String digits = studentId.replaceAll("[^0-9]","");
        if (digits.isEmpty()) digits = "123456";
        int[] pattern = new int[6];
        for (int i=0;i<6;i++){ int d = Character.getNumericValue(digits.charAt(i % digits.length())); pattern[i] = (d % 4) + 1; }
        buildWard("W1", pattern);
        int[] pattern2 = new int[6]; for (int i=0;i<6;i++) pattern2[i]=pattern[(i+1)%pattern.length];
        buildWard("W2", pattern2);
    }
    private void buildWard(String wardId, int[] bedsPerRoom){
        for(int r=1;r<=6;r++){
            String roomId = wardId+"-R"+r;
            Room room = new Room(roomId, wardId);
            roomsById.put(roomId, room);
            int count = bedsPerRoom[(r-1)%bedsPerRoom.length];
            for(int b=1;b<=count;b++){
                String bedId = roomId+"-B"+b;
                String bId = null;
                bedsById.put(bedId, new Bed(bId, roomId));
                room.getBedIds().add(bedId);
            }
        }
    }

    // ---- Public API ----
    public String addManager(String name, String u, String p){ String id="M-"+UUID.randomUUID(); staffById.put(id,new Manager(id,name,u,p)); return id; }
    public String addDoctor (String name, String u, String p){ String id="D-"+UUID.randomUUID(); staffById.put(id,new Doctor (id,name,u,p)); return id; }
    public String addNurse  (String name, String u, String p){ String id="N-"+UUID.randomUUID(); staffById.put(id,new Nurse  (id,name,u,p)); return id; }
    public String addPatient(String name, char g, LocalDate dob){ String id="P-"+UUID.randomUUID(); patientsById.put(id,new Patient(id,name,g,dob)); return id; }

    public void assignPatientToBed(String patientId, String bedId){
        Bed bed = bedsById.get(bedId);
        Patient p = patientsById.get(patientId);
        if (bed==null) throw new IllegalArgumentException("No such bed: "+bedId);
        if (p==null)   throw new IllegalArgumentException("No such patient: "+patientId);
        if (!bed.isFree()) throw new IllegalStateException("Bed occupied: "+bedId);
        if (p.getCurrentBedId()!=null){
            Bed prev = bedsById.get(p.getCurrentBedId());
            if (prev!=null) prev.vacate();
        }
        bed.occupy(patientId);
        p.setCurrentBedId(bedId);
        audit.add(new SystemLogEntry(LocalDateTime.now(), "SYSTEM", "ALLOCATE", "patient="+patientId+" bed="+bedId));
    }

    public void assignShift(String staffId, LocalDate date, LocalTime start, LocalTime end){
        if (!staffById.containsKey(staffId)) throw new IllegalArgumentException("No such staff: "+staffId);
        shifts.add(new Shift(staffId, date, start, end));
        audit.add(new SystemLogEntry(LocalDateTime.now(), staffId, "SHIFT_ADD", date+" "+start+"-"+end));
    }

    public Prescription addPrescription(String doctorId, String patientId, List<Medication> meds){
        Staff s = staffById.get(doctorId);
        if (!(s instanceof Doctor)) throw new ComplianceViolation("Only doctors can add prescriptions.");
        Patient p = patientsById.get(patientId);
        if (p==null) throw new IllegalArgumentException("No such patient: "+patientId);
        Prescription pr = new Prescription(UUID.randomUUID().toString(), doctorId, patientId, LocalDateTime.now());
        if (meds!=null) pr.getMeds().addAll(meds);
        p.getPrescriptions().add(pr);
        audit.add(new SystemLogEntry(LocalDateTime.now(), doctorId, "PRESCRIPTION_ADD", "patient="+patientId));
        return pr;
    }

    public void administerMedication(String nurseId, String patientId, String prescriptionId, String notes){
        Staff s = staffById.get(nurseId);
        if (!(s instanceof Nurse)) throw new ComplianceViolation("Only nurses can administer medication.");
        Patient p = patientsById.get(patientId);
        if (p==null) throw new IllegalArgumentException("No such patient: "+patientId);
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        boolean rostered = shifts.stream().anyMatch(sh -> sh.getStaffId().equals(nurseId) && sh.getDate().equals(today)
                && now.isAfter(sh.getStart()) && now.isBefore(sh.getEnd()));
        if (!rostered) throw new ComplianceViolation("Nurse not rostered at this time.");
        p.getMedLog().add(new SystemLogEntry(LocalDateTime.now(), nurseId, "MED_ADMIN", "patient="+patientId+" rx="+prescriptionId+" "+notes));
    }

    public void checkCompliance(LocalDate date){
        Set<String> nurseIds = new HashSet<>();
        Set<String> doctorIds = new HashSet<>();
        for (Staff st : staffById.values()){
            if (st instanceof Nurse) nurseIds.add(st.getId());
            if (st instanceof Doctor) doctorIds.add(st.getId());
        }
        Map<String, List<Shift>> byStaff = new HashMap<>();
        for (Shift sh : shifts){
            if (!sh.getDate().equals(date)) continue;
            byStaff.computeIfAbsent(sh.getStaffId(), k->new ArrayList<>()).add(sh);
        }
        for (String nid : nurseIds){
            List<Shift> ns = byStaff.getOrDefault(nid, List.of());
            long total = ns.stream().mapToLong(Shift::hours).sum();
            if (total > 8) throw new ComplianceViolation("Nurse "+nid+" exceeds 8h on "+date);
            if (ns.size() > 1) throw new ComplianceViolation("Nurse "+nid+" has multiple shifts on "+date);
        }
        long doctorMax = 0;
        for (String did : doctorIds){
            long hours = byStaff.getOrDefault(did, List.of()).stream().mapToLong(Shift::hours).sum();
            if (hours > doctorMax) doctorMax = hours;
        }
        if (doctorMax < 1) throw new ComplianceViolation("No doctor with >=1h on "+date);
    }

    public void saveTo(File f){ Serializer.save(this, f); }
    public static CareHome loadFrom(File f){ return Serializer.load(f, CareHome.class); }

    // ---- CLI ----
    private static final File STATE = new File("carehome.state");

    public static void main(String[] args) {
        CareHome home = STATE.exists() ? CareHome.loadFrom(STATE) : new CareHome();
        System.out.println(STATE.exists() ? "Loaded saved state." : "New state created.");
        Scanner sc = new Scanner(System.in);
        while (true){
            System.out.println("\n--- CareHome (Phase 1, Simple Exact Classes) ---");
            System.out.println("1) Add Staff (M/D/N)");
            System.out.println("2) Add Patient");
            System.out.println("3) Assign Patient -> Bed");
            System.out.println("4) Assign Shift (Staff)");
            System.out.println("5) Add Prescription (Doctor)");
            System.out.println("6) Administer Medication (Nurse)");
            System.out.println("7) Check Compliance (today)");
            System.out.println("8) Save & Exit");
            System.out.print("Choose: ");
            String c = sc.nextLine().trim();
            try {
                switch (c){
                    case "1" -> addStaffCLI(sc, home);
                    case "2" -> addPatientCLI(sc, home);
                    case "3" -> assignBedCLI(sc, home);
                    case "4" -> assignShiftCLI(sc, home);
                    case "5" -> addRxCLI(sc, home);
                    case "6" -> adminCLI(sc, home);
                    case "7" -> { home.checkCompliance(LocalDate.now()); System.out.println("Compliance OK."); }
                    case "8" -> { home.saveTo(STATE); System.out.println("Saved. Bye."); return; }
                    default -> System.out.println("Invalid.");
                }
            } catch (Exception ex){
                System.out.println("ERROR: " + ex.getMessage());
            }
        }
    }

    private static void addStaffCLI(Scanner sc, CareHome h){
        System.out.print("Role (M/D/N): "); String r = sc.nextLine().trim().toUpperCase();
        System.out.print("Name: "); String name = sc.nextLine().trim();
        System.out.print("Username: "); String u = sc.nextLine().trim();
        System.out.print("Password: "); String p = sc.nextLine().trim();
        String id = switch (r) {
            case "M" -> h.addManager(name, u, p);
            case "D" -> h.addDoctor(name, u, p);
            case "N" -> h.addNurse(name, u, p);
            default -> { System.out.println("Unknown role"); yield null; }
        };
        if (id!=null) System.out.println("Added: " + id);
    }

    private static void addPatientCLI(Scanner sc, CareHome h){
        System.out.print("Name: "); String name = sc.nextLine().trim();
        System.out.print("Gender (M/F): "); char g = sc.nextLine().trim().toUpperCase().charAt(0);
        System.out.print("DOB (YYYY-MM-DD): "); LocalDate dob = LocalDate.parse(sc.nextLine().trim());
        String id = h.addPatient(name, g, dob);
        System.out.println("Patient: " + id);
    }

    private static void assignBedCLI(Scanner sc, CareHome h){
        System.out.print("Patient ID: "); String pid = sc.nextLine().trim();
        System.out.print("Bed ID (e.g., W1-R1-B1): "); String bid = sc.nextLine().trim();
        h.assignPatientToBed(pid, bid);
        System.out.println("Assigned.");
    }

    private static void assignShiftCLI(Scanner sc, CareHome h){
        System.out.print("Staff ID: "); String sid = sc.nextLine().trim();
        System.out.print("Date (YYYY-MM-DD): "); LocalDate d = LocalDate.parse(sc.nextLine().trim());
        System.out.print("Start (HH:MM): "); LocalTime s = LocalTime.parse(sc.nextLine().trim());
        System.out.print("End (HH:MM): "); LocalTime e = LocalTime.parse(sc.nextLine().trim());
        h.assignShift(sid, d, s, e);
        System.out.println("Shift added.");
    }

    private static void addRxCLI(Scanner sc, CareHome h){
        System.out.print("Doctor ID: "); String did = sc.nextLine().trim();
        System.out.print("Patient ID: "); String pid = sc.nextLine().trim();
        List<Medication> meds = new ArrayList<>();
        while (true){
            System.out.print("Add medication? (y/n): ");
            if (!sc.nextLine().trim().equalsIgnoreCase("y")) break;
            System.out.print("Name: "); String name = sc.nextLine().trim();
            System.out.print("Dose (e.g., 500mg): "); String dose = sc.nextLine().trim();
            System.out.print("Times per day (HH:MM, comma-separated): ");
            String[] parts = sc.nextLine().trim().split(",");
            LocalTime[] times = new LocalTime[parts.length];
            for (int i=0;i<parts.length;i++) times[i] = LocalTime.parse(parts[i].trim());
            System.out.print("Start date (YYYY-MM-DD): "); LocalDate sd = LocalDate.parse(sc.nextLine().trim());
            System.out.print("End date   (YYYY-MM-DD): "); LocalDate ed = LocalDate.parse(sc.nextLine().trim());
            meds.add(new Medication(name, dose, times, sd, ed));
        }
        h.addPrescription(did, pid, meds);
        System.out.println("Prescription saved.");
    }

    private static void adminCLI(Scanner sc, CareHome h){
        System.out.print("Nurse ID: "); String nid = sc.nextLine().trim();
        System.out.print("Patient ID: "); String pid = sc.nextLine().trim();
        System.out.print("Prescription ID (any string ok for log): "); String rx = sc.nextLine().trim();
        System.out.print("Notes: "); String notes = sc.nextLine().trim();
        h.administerMedication(nid, pid, rx, notes);
        System.out.println("Administration recorded.");
    }
}
