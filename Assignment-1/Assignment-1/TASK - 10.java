import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Supplier;

public class Q10Demo {
    private static int passed, total;

    public static void main(String[] args) {
        HealthCentre c = new HealthCentre();
        c.addDoctor(new Doctor("D01", "General", new BigDecimal("300")));
        Patient p1 = new Patient("P001", "Arun", 34);
        Patient p2 = new Patient("P002", "Raman", 67);
        Patient p3 = new Patient("P003", "Kavya", 45);
        Patient p4 = new Patient("P004", "Meena", 28);
        p4.setSubsidyEligible(true);
        for (Patient p : new Patient[] {p1, p2, p3, p4}) c.register(p);
        LocalTime nine = LocalTime.of(9, 0), ten = LocalTime.of(10, 0), eleven = LocalTime.of(11, 0);

        check("T01", "Normal", "appointment token", "1",
                () -> c.book("P001", "D01", VisitType.APPOINTMENT, nine).getToken());
        check("T02", "Normal", "walk-in senior priority", "2",
                () -> c.book("P002", "D01", VisitType.WALK_IN, null).getPriority());
        check("T03", "Normal", "emergency priority", "1",
                () -> c.book("P003", "D01", VisitType.EMERGENCY, null).getPriority());
        check("T04", "Invalid", "doctor slot conflict", "rejected",
                () -> c.book("P004", "D01", VisitType.APPOINTMENT, nine));
        check("T05", "Invalid", "unknown patient", "rejected",
                () -> c.book("P999", "D01", VisitType.WALK_IN, null));
        check("T06", "Invalid", "duplicate registration", "rejected", () -> { c.register(p1); return "accepted"; });
        check("T07", "Boundary", "age 0", "0", () -> new Patient("P010", "Baby", 0).getAge());
        check("T08", "Boundary", "age 120", "120", () -> new Patient("P011", "Elder", 120).getAge());
        check("T09", "Invalid", "age 121", "rejected", () -> new Patient("P012", "X", 121));
        check("T10", "Boundary", "age 60 is senior", "true", () -> new Patient("P013", "Y", 60).isSenior());

        Appointment first = c.nextPatient();
        Appointment second = c.nextPatient();
        Appointment third = c.nextPatient();
        check("T11", "Normal", "queue order", "P003,P002,P001", () -> first.getPatient().getId() + ","
                + second.getPatient().getId() + "," + third.getPatient().getId());
        check("T12", "Boundary", "empty queue", "null", () -> c.nextPatient());

        check("T13", "Normal", "appointment bill", "350.00", () -> c.generateBill(third).getAmount());
        check("T14", "Normal", "emergency bill", "800.00", () -> c.generateBill(first).getAmount());
        check("T15", "Invalid", "bill generated twice", "rejected", () -> c.generateBill(first));

        // New requirement: tele-consultation and subsidised fee
        check("T16", "New", "tele + subsidy bill", "170.00", () -> c.generateBill(
                c.book("P004", "D01", VisitType.APPOINTMENT, ten, ConsultationMode.TELE)).getAmount());
        check("T17", "New", "tele bill, not eligible", "290.00", () -> c.generateBill(
                c.book("P001", "D01", VisitType.APPOINTMENT, eleven, ConsultationMode.TELE)).getAmount());
        check("T18", "New", "tele emergency", "rejected",
                () -> c.book("P003", "D01", VisitType.EMERGENCY, null, ConsultationMode.TELE));
        check("T19", "New", "subsidised emergency bill", "650.00", () -> c.generateBill(
                c.book("P004", "D01", VisitType.EMERGENCY, null)).getAmount());

        System.out.println("\nPassed " + passed + " of " + total);
        System.out.println(c.dailySummary());
    }

    private static void check(String id, String kind, String name, String expected, Supplier<Object> action) {
        String actual;
        try {
            actual = String.valueOf(action.get());
        } catch (IllegalArgumentException | IllegalStateException e) {
            actual = "rejected";
        }
        boolean ok = expected.equals(actual);
        total++;
        if (ok) passed++;
        System.out.printf("%s | %-8s | %-25s | expected %-14s | actual %-14s | %s%n",
                id, kind, name, expected, actual, ok ? "PASS" : "FAIL");
    }
}

class Appointment {
    private final int token;
    private final Patient patient;
    private final Doctor doctor;
    private final VisitType type;
    private final ConsultationMode mode;
    private LocalTime slot;       // null for walk-in and emergency

    public Appointment(int token, Patient patient, Doctor doctor, VisitType type, LocalTime slot) {
        this(token, patient, doctor, type, slot, ConsultationMode.IN_PERSON);
    }

    public Appointment(int token, Patient patient, Doctor doctor, VisitType type, LocalTime slot,
                       ConsultationMode mode) {
        if (patient == null || doctor == null || type == null)
            throw new IllegalArgumentException("Patient, doctor and type are required");
        if ((type == VisitType.APPOINTMENT) != (slot != null))
            throw new IllegalArgumentException("Only an appointment has a time slot, and it must have one");
        if (mode == null || (mode == ConsultationMode.TELE && type != VisitType.APPOINTMENT))
            throw new IllegalArgumentException("Tele-consultation is only for appointments");
        this.mode = mode;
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
    public ConsultationMode getMode() { return mode; }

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

enum ConsultationMode { IN_PERSON, TELE }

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
    private boolean subsidyEligible;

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

    public boolean isSubsidyEligible() { return subsidyEligible; }

    public void setSubsidyEligible(boolean eligible) { this.subsidyEligible = eligible; }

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

/** Adjusts the doctor's consultation fee. New fee rules implement this. */
interface FeePolicy {
    BigDecimal apply(Appointment appointment, BigDecimal consultationFee);
}

class HealthCentre {
    private static final BigDecimal BOOKING_CHARGE = new BigDecimal("50");
    private static final BigDecimal EMERGENCY_CHARGE = new BigDecimal("500");

    private final Map<String, Patient> patients = new HashMap<>();
    private final Map<String, Doctor> doctors = new HashMap<>();
    private final List<Appointment> appointments = new ArrayList<>();
    private final Map<Integer, Bill> bills = new LinkedHashMap<>();
    private final PriorityQueue<Appointment> queue = new PriorityQueue<>(
            Comparator.comparingInt(Appointment::getPriority).thenComparingInt(Appointment::getToken));
    private final List<FeePolicy> feePolicies =
            List.of(new TeleDiscountPolicy(), new SubsidyPolicy());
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
        return book(patientId, doctorId, type, slot, ConsultationMode.IN_PERSON);
    }

    public Appointment book(String patientId, String doctorId, VisitType type, LocalTime slot,
                            ConsultationMode mode) {
        Patient p = patients.get(patientId);
        Doctor d = doctors.get(doctorId);
        if (p == null) throw new IllegalArgumentException("Unknown patient " + patientId);
        if (d == null) throw new IllegalArgumentException("Unknown doctor " + doctorId);
        if (slot != null) checkConflict(p, d, slot);
        Appointment a = new Appointment(nextToken, p, d, type, slot, mode);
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
        for (FeePolicy policy : feePolicies) amount = policy.apply(a, amount);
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

class SubsidyPolicy implements FeePolicy {
    @Override
    public BigDecimal apply(Appointment a, BigDecimal fee) {
        return a.getPatient().isSubsidyEligible() ? fee.multiply(new BigDecimal("0.50")) : fee;
    }
}

class TeleDiscountPolicy implements FeePolicy {
    @Override
    public BigDecimal apply(Appointment a, BigDecimal fee) {
        return a.getMode() == ConsultationMode.TELE ? fee.multiply(new BigDecimal("0.80")) : fee;
    }
}
