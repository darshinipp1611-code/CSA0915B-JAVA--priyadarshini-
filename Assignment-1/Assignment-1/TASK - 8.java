import java.util.Arrays;
import java.util.Comparator;

public class AbstractionDemo {
    public static void main(String[] args) {
        // Test data
        Patient[] patients = {
            new WalkInPatient("P101", "Arun", 34),
            new AppointmentPatient("P102", "Meena", 28),
            new WalkInPatient("P103", "Raman", 67),
            new EmergencyPatient("P104", "Kavya", 45)
        };

        Arrays.sort(patients, Comparator.comparingInt((Patient p) -> p.getPriority()));

        System.out.println("--- Queue (QueueEligible) ---");
        for (QueueEligible q : patients) {
            System.out.println(q.queueLabel());          // default method
        }

        System.out.println("\n--- Billing (Payable) ---");
        for (Payable bill : patients) {
            System.out.println(Payable.format(bill.calculateFee()));   // static method
        }

        System.out.println("\n--- Messages (Notifiable) ---");
        for (Patient p : patients) {
            p.sendNotification("Your token is registered.");
        }

        System.out.println("\n--- One object, many types ---");
        Patient first = patients[0];
        System.out.println("Is Payable       : " + (first instanceof Payable));
        System.out.println("Is Notifiable    : " + (first instanceof Notifiable));
        System.out.println("Is QueueEligible : " + (first instanceof QueueEligible));
    }
}

interface Payable {
    double calculateFee();

    static String format(double amount) {
        return String.format("Fee: Rs. %.2f", amount);
    }
}

interface Notifiable {
    void sendNotification(String message);
}

interface QueueEligible {
    String getPatientId();

    int getPriority();

    default String queueLabel() {
        return getPatientId() + " - priority " + getPriority();
    }
}

// Abstract class: shared state and code; implements three interfaces
abstract class Patient implements Payable, Notifiable, QueueEligible {
    protected static final double BASE_FEE = 300.0;

    private final String patientId;
    private final String name;
    private final int age;

    Patient(String patientId, String name, int age) {
        if (patientId == null || patientId.trim().isEmpty())
            throw new IllegalArgumentException("Patient ID cannot be blank");
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Name cannot be blank");
        if (age < 0 || age > 120)
            throw new IllegalArgumentException("Age must be between 0 and 120");
        this.patientId = patientId;
        this.name = name;
        this.age = age;
    }

    @Override
    public String getPatientId() { return patientId; }

    boolean isSenior() { return age >= 60; }

    abstract String category();      // each subclass must define this

    @Override
    public void sendNotification(String message) {
        System.out.println("To " + name + " (" + category() + "): " + message);
    }
}

class WalkInPatient extends Patient {
    WalkInPatient(String id, String name, int age) { super(id, name, age); }

    @Override String category() { return "Walk-in"; }
    @Override public int getPriority() { return isSenior() ? 2 : 4; }
    @Override public double calculateFee() { return BASE_FEE; }
}

class AppointmentPatient extends Patient {
    AppointmentPatient(String id, String name, int age) { super(id, name, age); }

    @Override String category() { return "Appointment"; }
    @Override public int getPriority() { return isSenior() ? 2 : 3; }
    @Override public double calculateFee() { return BASE_FEE + 50; }
}

class EmergencyPatient extends Patient {
    EmergencyPatient(String id, String name, int age) { super(id, name, age); }

    @Override String category() { return "Emergency"; }
    @Override public int getPriority() { return 1; }
    @Override public double calculateFee() { return BASE_FEE + 500; }
}
