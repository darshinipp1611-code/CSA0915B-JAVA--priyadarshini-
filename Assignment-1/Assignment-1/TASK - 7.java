import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class PolymorphismDemo {
    public static void main(String[] args) {
        // Parent-type array holding different child objects (test data)
        Patient[] patients = {
            new WalkInPatient("P101", "Arun", 34),
            new AppointmentPatient("P102", "Meena", 28),
            new EmergencyPatient("P103", "Kavya", 45)
        };

        System.out.println("--- Runtime polymorphism (overriding) ---");
        double total = 0;
        for (Patient p : patients) {
            double fee = p.calculateFee();      // chosen at run time
            total += fee;
            System.out.printf("%s %-6s %-18s Rs. %.2f%n",
                    p.getPatientId(), p.getName(), p.getClass().getSimpleName(), fee);
        }
        System.out.printf("Total: Rs. %.2f%n", total);

        System.out.println("\n--- Compile-time polymorphism (overloading) ---");
        Patient p = patients[2];
        System.out.printf("calculateFee()     = Rs. %.2f%n", p.calculateFee());
        System.out.printf("calculateFee(10.0) = Rs. %.2f%n", p.calculateFee(10.0));
        try {
            p.calculateFee(150.0);
        } catch (IllegalArgumentException e) {
            System.out.println("calculateFee(150.0) rejected: " + e.getMessage());
        }

        System.out.println("\n--- equals() and hashCode() ---");
        Patient duplicate = new WalkInPatient("P101", "Arun", 34);
        System.out.println("patients[0] == duplicate      : " + (patients[0] == duplicate));
        System.out.println("patients[0].equals(duplicate) : " + patients[0].equals(duplicate));
        System.out.println("Same hashCode                 : "
                + (patients[0].hashCode() == duplicate.hashCode()));

        Set<Patient> registered = new HashSet<>();
        for (Patient each : patients) {
            registered.add(each);
        }
        System.out.println("Duplicate added to set        : " + registered.add(duplicate));
        System.out.println("Registered patients           : " + registered.size());
    }
}

abstract class Patient {
    protected static final double BASE_FEE = 300.0;   // constant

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

    // final: identity accessors cannot be changed by a subclass
    public final String getPatientId() { return patientId; }
    public final String getName()      { return name; }
    public final int getAge()          { return age; }

    /** Overridden by subclasses. */
    public double calculateFee() {
        return BASE_FEE;
    }

    /** Overloaded: same name, different parameter list. */
    public final double calculateFee(double discountPercent) {
        if (discountPercent < 0 || discountPercent > 100)
            throw new IllegalArgumentException("Discount must be 0 to 100");
        return calculateFee() * (100 - discountPercent) / 100;
    }

    // Two patients are equal when they have the same patient ID
    @Override
    public final boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Patient)) return false;
        return patientId.equals(((Patient) other).patientId);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(patientId);
    }
}

class WalkInPatient extends Patient {
    WalkInPatient(String patientId, String name, int age) {
        super(patientId, name, age);
    }

    @Override
    public double calculateFee() {
        return BASE_FEE;
    }
}

class AppointmentPatient extends Patient {
    private static final double BOOKING_CHARGE = 50.0;

    AppointmentPatient(String patientId, String name, int age) {
        super(patientId, name, age);
    }

    @Override
    public double calculateFee() {
        return super.calculateFee() + BOOKING_CHARGE;
    }
}

class EmergencyPatient extends Patient {
    private static final double EMERGENCY_CHARGE = 500.0;

    EmergencyPatient(String patientId, String name, int age) {
        super(patientId, name, age);
    }

    @Override
    public double calculateFee() {
        return super.calculateFee() + EMERGENCY_CHARGE;
    }
}
