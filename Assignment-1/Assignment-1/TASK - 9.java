import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.util.*;

public class Q9Demo {
    public static void main(String[] args) {
        HealthCentre centre = new HealthCentre();
        Doctor doctor = new Doctor("D01", "General", new BigDecimal("300"));
        centre.addDoctor(doctor);
        Patient arun = new Patient("P001", "Arun", 34);
        centre.register(arun);
        centre.register(new Patient("P002", "Meena", 28));
        Appointment a = centre.book("P001", "D01", VisitType.APPOINTMENT, LocalTime.of(9, 0));
        System.out.println("Booked token " + a.getToken() + " for " + arun.getName());

        System.out.println("\n--- Invalid operations are rejected ---");
        attempt("Invalid age on create", () -> new Patient("P003", "Ravi", 130));
        attempt("Invalid age on update", () -> arun.setAge(-1));
        attempt("Blank ID", () -> new Patient(" ", "Ravi", 30));
        attempt("Negative fee", () -> doctor.setFee(new BigDecimal("-5")));
        attempt("Conflicting appointment",
                () -> centre.book("P002", "D01", VisitType.APPOINTMENT, LocalTime.of(9, 0)));

        System.out.println("\n--- State is unchanged ---");
        System.out.println("Age: " + arun.getAge() + " | Fee: " + doctor.getFee());
        System.out.println(centre.dailySummary());
    }

    private static void attempt(String label, Runnable action) {
        try {
            action.run();
            System.out.println(label + ": accepted");
        } catch (IllegalArgumentException e) {
            System.out.println(label + ": rejected - " + e.getMessage());
        }
    }
}

class Appointment {
    private final int token;
    private final Patient patient;
    private final Doctor doctor;
    private final VisitType type;
    private LocalTime slot;       // null for walk-in and emergency

    public Appointment(int token, Patient patient, Doctor doctor, VisitType type, LocalTime slot) {
        if (patient == null || doctor == null || type == null)
            throw new IllegalArgumentException("Patient, doctor and type are required");
        if ((type == VisitType.APPOINTMENT) != (slot != null))
            throw new IllegalArgumentException("Only an appointment has a time slot, and it must have one");
        this.token = token;
        this.patient = patient;
        this.doctor = doctor;
        this.type = type;
        this.slot = slot;
    }

    public int getToken()       { return token; }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor()   { return doctor; }
    public VisitType getType()  { return type; }
    public LocalTime getSlot()  { return slot; }

    public int getPriority() {
        if (type == VisitType.EMERGENCY) return 1;
        if (patient.isSenior()) return 2;
        return type == VisitType.APPOINTMENT ? 3 : 4;
    }

    /** Conflicts are checked by HealthCentre.reschedule() before this is called. */
    public void changeSlot(LocalTime newSlot) {
        if (type != VisitType.APPOINTMENT || newSlot == null)
            throw new IllegalArgumentException("Invalid slot change");
        this.slot = newSlot;
    }
}

class Bill {
    private final int token;
    private final BigDecimal amount;
    private boolean paid;

    public Bill(int token, BigDecimal amount) {
        if (amount == null || amount.signum() < 0) throw new IllegalArgumentException("Amount cannot be negative");
        this.token = token;
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    public int getToken()        { return token; }
    public BigDecimal getAmount() { return amount; }
    public boolean isPaid()      { return paid; }

    public void markPaid() {
        if (paid) throw new IllegalStateException("Bill is already paid");
        paid = true;
    }
}

final class Doctor {
    private final String id;
    private final String specialisation;
    private BigDecimal fee;

    public Doctor(String id, String specialisation, BigDecimal fee) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Doctor ID cannot be blank");
        this.id = id;
        this.specialisation = specialisation;
        setFee(fee);
    }

    public String getId()             { return id; }
    public String getSpecialisation() { return specialisation; }
    public BigDecimal getFee()        { return fee; }

    public void setFee(BigDecimal fee) {
        if (fee == null || fee.signum() < 0) throw new IllegalArgumentException("Fee cannot be negative");
        this.fee = fee;
    }
}

final class Patient {
    private final String id;      // never changes after registration
    private String name;
    private int age;

    public Patient(String id, String name, int age) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Patient ID cannot be blank");
        this.id = id;
        setName(name);
        setAge(age);
    }

    public String getId()    { return id; }
    public String getName()  { return name; }
    public int getAge()      { return age; }
    public boolean isSenior() { return age >= 60; }

    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be blank");
        this.name = name;
    }

    public void setAge(int age) {
        if (age < 0 || age > 120) throw new IllegalArgumentException("Age must be 0 to 120");
        this.age = age;
    }
}

enum VisitType { WALK_IN, APPOINTMENT, EMERGENCY }

class HealthCentre {
    private static final BigDecimal BOOKING_CHARGE = new BigDecimal("50");
    private static final BigDecimal EMERGENCY_CHARGE = new BigDecimal("500");

    private final Map<String, Patient> patients = new HashMap<>();
    private final Map<String, Doctor> doctors = new HashMap<>();
    private final List<Appointment> appointments = new ArrayList<>();
    private final Map<Integer, Bill> bills = new LinkedHashMap<>();
    private final PriorityQueue<Appointment> queue = new PriorityQueue<>(
            Comparator.comparingInt(Appointment::getPriority).thenComparingInt(Appointment::getToken));
    private int nextToken = 1;

    public void register(Patient p) {
        if (patients.putIfAbsent(p.getId(), p) != null)
            throw new IllegalArgumentException("Patient " + p.getId() + " is already registered");
    }

    public void addDoctor(Doctor d) {
        if (doctors.putIfAbsent(d.getId(), d) != null)
            throw new IllegalArgumentException("Doctor " + d.getId() + " already exists");
    }

    public Appointment book(String patientId, String doctorId, VisitType type, LocalTime slot) {
        Patient p = patients.get(patientId);
        Doctor d = doctors.get(doctorId);
        if (p == null) throw new IllegalArgumentException("Unknown patient " + patientId);
        if (d == null) throw new IllegalArgumentException("Unknown doctor " + doctorId);
        if (slot != null) checkConflict(p, d, slot);
        Appointment a = new Appointment(nextToken, p, d, type, slot);
        nextToken++;                       // used only after a successful booking
        appointments.add(a);
        queue.add(a);
        return a;
    }

    public void reschedule(Appointment a, LocalTime newSlot) {
        checkConflict(a.getPatient(), a.getDoctor(), newSlot);
        a.changeSlot(newSlot);
    }

    private void checkConflict(Patient p, Doctor d, LocalTime slot) {
        for (Appointment a : appointments) {
            if (!slot.equals(a.getSlot())) continue;
            if (a.getDoctor() == d) throw new IllegalArgumentException("Doctor already booked at " + slot);
            if (a.getPatient() == p) throw new IllegalArgumentException("Patient already booked at " + slot);
        }
    }

    /** Returns the next patient to serve, or null when the queue is empty. */
    public Appointment nextPatient() {
        return queue.poll();
    }

    public Bill generateBill(Appointment a) {
        if (bills.containsKey(a.getToken())) throw new IllegalStateException("Bill already generated");
        BigDecimal amount = a.getDoctor().getFee();
        if (a.getType() == VisitType.APPOINTMENT) amount = amount.add(BOOKING_CHARGE);
        if (a.getType() == VisitType.EMERGENCY) amount = amount.add(EMERGENCY_CHARGE);
        Bill bill = new Bill(a.getToken(), amount);
        bills.put(a.getToken(), bill);
        return bill;
    }

    public String dailySummary() {
        BigDecimal billed = BigDecimal.ZERO, collected = BigDecimal.ZERO;
        for (Bill b : bills.values()) {
            billed = billed.add(b.getAmount());
            if (b.isPaid()) collected = collected.add(b.getAmount());
        }
        return "Tokens issued: " + appointments.size() + " | Waiting: " + queue.size()
                + " | Billed: " + billed + " | Collected: " + collected;
    }
}
