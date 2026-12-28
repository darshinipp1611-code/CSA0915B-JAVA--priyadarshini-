import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

/**
 * Q4: classes, objects and constructors.
 * Relationships: Patient and Doctor are Persons (inheritance).
 * An Appointment has one Patient and one Doctor; a Bill has one Appointment (association).
 * Invalid states are prevented by private final fields and checks in constructors.
 */
class ClassDesignDemo {
    public static void main(String[] args) {
        Patient p1 = new Patient("P001", "Arun", 34);
        Patient p2 = new Patient("P002", "Meena", LocalDate.of(1958, 5, 10));
        Doctor d1 = new Doctor("D01", "Dr. Kumar");
        Doctor d2 = new Doctor("D02", "Dr. Latha", "Cardiology", new BigDecimal("600"));

        Appointment a1 = new Appointment("A001", p1, d1, LocalDateTime.of(2027, 1, 5, 9, 0));
        Appointment a2 = new Appointment("A002", p2, d2, LocalDateTime.of(2027, 1, 5, 16, 0));

        System.out.println(a1);
        System.out.println(new Bill(a1));
        System.out.println(a2);
        System.out.println(new Bill(a2, 20));

        try {
            new Patient("P003", "Ravi", -4);
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
        try {
            new Bill(a1, 150);
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}

class Person {
    private final String id;
    private final String name;

    Person(String id, String name) {
        if (id == null || id.isBlank() || name == null || name.isBlank())
            throw new IllegalArgumentException("ID and name cannot be blank");
        this.id = id;
        this.name = name;
    }

    String getId() { return id; }
    String getName() { return name; }
}

class Patient extends Person {
    private final int age;

    Patient(String id, String name, int age) {
        super(id, name);
        if (age < 0 || age > 120) throw new IllegalArgumentException("Invalid age: " + age);
        this.age = age;
    }

    // Overloaded: age is worked out from the date of birth.
    Patient(String id, String name, LocalDate dateOfBirth) {
        this(id, name, Period.between(dateOfBirth, LocalDate.now()).getYears());
    }

    int getAge() { return age; }
}

class Doctor extends Person {
    private final String specialisation;
    private final BigDecimal fee;

    Doctor(String id, String name, String specialisation, BigDecimal fee) {
        super(id, name);
        if (specialisation == null || specialisation.isBlank())
            throw new IllegalArgumentException("Specialisation cannot be blank");
        if (fee == null || fee.signum() < 0)
            throw new IllegalArgumentException("Fee cannot be negative");
        this.specialisation = specialisation;
        this.fee = fee;
    }

    // Overloaded: default general doctor.
    Doctor(String id, String name) {
        this(id, name, "General", new BigDecimal("300"));
    }

    String getSpecialisation() { return specialisation; }
    BigDecimal getFee() { return fee; }
}

class Appointment {
    private final String appointmentId;
    private final Patient patient;
    private final Doctor doctor;
    private final LocalDateTime time;

    Appointment(String appointmentId, Patient patient, Doctor doctor, LocalDateTime time) {
        if (appointmentId == null || appointmentId.isBlank()
                || patient == null || doctor == null || time == null)
            throw new IllegalArgumentException("Appointment details are incomplete");
        this.appointmentId = appointmentId;
        this.patient = patient;
        this.doctor = doctor;
        this.time = time;
    }

    String getAppointmentId() { return appointmentId; }
    Doctor getDoctor() { return doctor; }

    @Override
    public String toString() {
        return appointmentId + " | " + patient.getName() + " (" + patient.getAge() + ") | "
                + doctor.getName() + ", " + doctor.getSpecialisation() + " | " + time;
    }
}

class Bill {
    private final Appointment appointment;
    private final BigDecimal amount;

    Bill(Appointment appointment) {
        this(appointment, 0);
    }

    Bill(Appointment appointment, int discountPercent) {
        if (appointment == null) throw new IllegalArgumentException("Bill needs an appointment");
        if (discountPercent < 0 || discountPercent > 100)
            throw new IllegalArgumentException("Discount must be 0 to 100");
        this.appointment = appointment;
        this.amount = appointment.getDoctor().getFee()
                .multiply(BigDecimal.valueOf(100 - discountPercent))
                .divide(BigDecimal.valueOf(100));
    }

    @Override
    public String toString() {
        return "Bill for " + appointment.getAppointmentId() + ": Rs. " + amount;
    }
}
