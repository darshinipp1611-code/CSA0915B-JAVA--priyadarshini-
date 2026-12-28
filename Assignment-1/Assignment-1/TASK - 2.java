import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;

/** Q2: data types, validation, conversion, jagged arrays and numeric risks. */
public class DataRepresentationDemo {

    enum PaymentStatus { PENDING, PAID, WAIVED }

    public static void main(String[] args) throws IOException {
        BigDecimal total = BigDecimal.ZERO;

        System.out.println("INPUT VALIDATION");
        for (String line : Files.readAllLines(Path.of("patients.csv"))) {
            if (line.isBlank() || line.startsWith("#")) continue;
            String[] f = line.split(",");
            try {
                String patientId = f[0];
                if (!patientId.matches("P\\d{3}")) throw new IllegalArgumentException("bad patient ID");
                int age = Integer.parseInt(f[1]);                 // String -> int
                if (age < 0 || age > 120) throw new IllegalArgumentException("age must be 0-120");
                LocalDate date = LocalDate.parse(f[2]);           // String -> LocalDate
                LocalTime time = LocalTime.parse(f[3]);           // String -> LocalTime
                BigDecimal fee = new BigDecimal(f[4]);            // String -> BigDecimal
                if (fee.signum() < 0) throw new IllegalArgumentException("fee cannot be negative");
                PaymentStatus status = PaymentStatus.valueOf(f[5]); // String -> enum
                if (status == PaymentStatus.PAID) total = total.add(fee);
                System.out.println("VALID   " + patientId + " | " + age + " | " + date + " " + time
                        + " | " + fee + " | " + status);
            } catch (RuntimeException e) {
                System.out.println("INVALID " + f[0] + ": " + e.getMessage());
            }
        }
        System.out.println("Fees collected (PAID only): " + total);

        // Row i of every array belongs to doctors[i]. Row lengths differ (jagged).
        String[] doctors = {"D01 General", "D02 Paediatrics", "D03 Cardiology"};
        LocalTime[][] slots = {
            {LocalTime.of(9, 0), LocalTime.of(9, 30), LocalTime.of(10, 0), LocalTime.of(10, 30)},
            {LocalTime.of(10, 0), LocalTime.of(10, 30), LocalTime.of(11, 0)},
            {LocalTime.of(16, 0), LocalTime.of(16, 30)}
        };
        String[][] bookedBy = new String[doctors.length][];       // null means free
        for (int i = 0; i < doctors.length; i++) bookedBy[i] = new String[slots[i].length];
        bookedBy[0][0] = "P001";
        bookedBy[0][1] = "P002";
        bookedBy[1][2] = "P007";
        int[][] waitingTokens = { {4, 5}, {6}, {} };

        System.out.println();
        System.out.println("DOCTOR SCHEDULE");
        for (int i = 0; i < doctors.length; i++) {
            System.out.print(doctors[i] + ":");
            for (int j = 0; j < slots[i].length; j++) {
                System.out.print(" " + slots[i][j] + "=" + (bookedBy[i][j] == null ? "free" : bookedBy[i][j]));
            }
            System.out.println(" | waiting tokens " + Arrays.toString(waitingTokens[i]));
        }

        System.out.println();
        System.out.println("NUMERIC RISKS");
        System.out.println("double 0.1 + 0.2     = " + (0.1 + 0.2));
        System.out.println("BigDecimal 0.1 + 0.2 = " + new BigDecimal("0.1").add(new BigDecimal("0.2")));
        int lastToken = Integer.MAX_VALUE;
        System.out.println("MAX_VALUE + 1        = " + (lastToken + 1));
        try {
            Math.addExact(lastToken, 1);
        } catch (ArithmeticException e) {
            System.out.println("Math.addExact        -> " + e.getMessage());
        }
        long big = 40000L;
        System.out.println("(short) 40000        = " + (short) big);
    }
}
