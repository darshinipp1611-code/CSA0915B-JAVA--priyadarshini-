import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class InheritanceDemo {
    // Test data: type, ID, name, age, arrival time / slot / condition
    private static final String[] DATA = {
            "W,P101,Arun,34,09:05",
            "A,P102,Meena,28,09:30",
            "W,P103,Raman,67,09:40",
            "E,P104,Kavya,45,Chest pain",
            "A,P105,Lakshmi,72,10:00",
            "W,P106,Vimal,-3,10:10"
    };

    public static void main(String[] args) {
        List<Patient> patients = new ArrayList<>();

        System.out.println("--- Creating patients ---");
        for (String line : DATA) {
            String[] f = line.split(",");
            try {
                patients.add(create(f[0], f[1], f[2], Integer.parseInt(f[3]), f[4]));
            } catch (IllegalArgumentException e) {
                System.out.println("  Rejected " + f[1] + ": " + e.getMessage());
            }
        }

        patients.sort(Comparator.comparingInt(Patient::getPriority));

        System.out.println("\n--- Queue in priority order ---");
        for (Patient p : patients) {
            System.out.println(p.getDetails());
        }
    }

    private static Patient create(String type, String id, String name, int age, String extra) {
        switch (type) {
            case "W": return new WalkInPatient(id, name, age, extra);
            case "A": return new AppointmentPatient(id, name, age, extra);
            case "E": return new EmergencyPatient(id, name, age, extra);
            default:  throw new IllegalArgumentException("Unknown type " + type);
        }
    }
}

/** Common state and behaviour of every patient. */
abstract class Patient {
    public static final int SENIOR_AGE = 60;

    private final String patientId;
    private final String name;
    private final int age;

    protected Patient(String patientId, String name, int age) {
        if (patientId == null || patientId.trim().isEmpty())
            throw new IllegalArgumentException("Patient ID cannot be blank");
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Name cannot be blank");
        if (age < 0 || age > 120)
            throw new IllegalArgumentException("Age must be between 0 and 120");
        this.patientId = patientId;
        this.name = name;
        this.age = age;
        System.out.println("  1. Patient constructor: " + patientId);
    }

    public String getPatientId() { return patientId; }
    public String getName()      { return name; }
    public int getAge()          { return age; }
    public boolean isSenior()    { return age >= SENIOR_AGE; }

    /** Lower number means served earlier. */
    public int getPriority() {
        return isSenior() ? 2 : 4;
    }

    public String getDetails() {
        return patientId + " | " + name + " | age " + age + " | priority " + getPriority();
    }
}

class WalkInPatient extends Patient {
    private final String arrivalTime;

    public WalkInPatient(String patientId, String name, int age, String arrivalTime) {
        super(patientId, name, age);            // must be the first statement
        this.arrivalTime = arrivalTime;
        System.out.println("  2. WalkInPatient constructor");
    }

    @Override
    public String getDetails() {
        return "Walk-in     | " + super.getDetails() + " | arrived " + arrivalTime;
    }
}

class AppointmentPatient extends Patient {
    private final String appointmentTime;

    public AppointmentPatient(String patientId, String name, int age, String appointmentTime) {
        super(patientId, name, age);
        this.appointmentTime = appointmentTime;
        System.out.println("  2. AppointmentPatient constructor");
    }

    @Override
    public int getPriority() {
        return isSenior() ? super.getPriority() : 3;
    }

    @Override
    public String getDetails() {
        return "Appointment | " + super.getDetails() + " | slot " + appointmentTime;
    }
}

class EmergencyPatient extends Patient {
    private final String condition;

    public EmergencyPatient(String patientId, String name, int age, String condition) {
        super(patientId, name, age);
        this.condition = condition;
        System.out.println("  2. EmergencyPatient constructor");
    }

    @Override
    public int getPriority() {
        return 1;                               // always served first
    }

    @Override
    public String getDetails() {
        return "Emergency   | " + super.getDetails() + " | condition: " + condition;
    }
}

