import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Q1: demonstrates the business rules (token uniqueness, conflicts, priority). */
public class HealthCentreDemo {

    static class Patient {
        final String id, name;
        final int age;

        Patient(String id, String name, int age) {
            if (id.isBlank() || name.isBlank()) throw new IllegalArgumentException("blank ID or name");
            if (age < 0 || age > 120) throw new IllegalArgumentException("age out of range: " + age);
            this.id = id;
            this.name = name;
            this.age = age;
        }
    }

    static class QueueEntry {
        final int token, priority;
        final Patient patient;
        final String type, doctorId, slot;

        QueueEntry(int token, Patient patient, String type, String doctorId, String slot) {
            this.token = token;
            this.patient = patient;
            this.type = type;
            this.doctorId = doctorId;
            this.slot = slot;
            if (type.equals("EMERGENCY")) priority = 1;
            else if (patient.age >= 60) priority = 2;
            else if (type.equals("APPOINTMENT")) priority = 3;
            else priority = 4;
        }
    }

    public static void main(String[] args) throws IOException {
        List<QueueEntry> queue = new ArrayList<>();
        Set<String> doctorSlots = new HashSet<>();
        Set<String> patientSlots = new HashSet<>();
        int nextToken = 1;

        for (String line : Files.readAllLines(Path.of("requests.csv"))) {
            if (line.isBlank() || line.startsWith("#")) continue;
            String[] f = line.split(",");
            try {
                Patient p = new Patient(f[0], f[1], Integer.parseInt(f[2]));
                String type = f[3], doctor = f[4], slot = f[5];
                if (type.equals("APPOINTMENT")) {
                    if (doctorSlots.contains(doctor + "@" + slot))
                        throw new IllegalArgumentException("doctor " + doctor + " already booked at " + slot);
                    if (patientSlots.contains(p.id + "@" + slot))
                        throw new IllegalArgumentException("patient " + p.id + " already booked at " + slot);
                    doctorSlots.add(doctor + "@" + slot);
                    patientSlots.add(p.id + "@" + slot);
                }
                queue.add(new QueueEntry(nextToken++, p, type, doctor, slot));
                System.out.println("ACCEPTED " + p.id + " token " + (nextToken - 1));
            } catch (IllegalArgumentException e) {
                System.out.println("REJECTED " + f[0] + ": " + e.getMessage());
            }
        }

        queue.sort(Comparator.<QueueEntry>comparingInt(q -> q.priority).thenComparingInt(q -> q.token));
        System.out.println();
        System.out.println("SERVING ORDER (doctor D01)");
        for (QueueEntry q : queue) {
            if (!q.doctorId.equals("D01")) continue;
            System.out.printf("Token %d | %s | %-13s | %-11s | priority %d%n",
                    q.token, q.patient.id, q.patient.name, q.type, q.priority);
        }
    }
}
