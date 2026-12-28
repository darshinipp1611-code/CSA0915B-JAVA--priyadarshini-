import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

class Main {
    public static void main(String[] args) throws IOException {
        Path input = Paths.get(args.length > 0 ? args[0] : "task5_patients.csv");
        List<String> lines = Files.readAllLines(input);

        CentreBranch north = new CentreBranch("North");
        CentreBranch south = new CentreBranch("South");

        System.out.println(Patient.CENTRE_NAME);
        System.out.println("--- Registration ---");
        Patient last = null;
        for (String line : lines) {
            if (line.trim().isEmpty()) {
                continue;
            }
            String[] parts = line.split(",", -1);
            try {
                if (parts.length != 3) {
                    throw new IllegalArgumentException("Expected name,age,branch");
                }
                String branchName = parts[2].trim();
                CentreBranch branch;
                if (branchName.equals("North")) {
                    branch = north;
                } else if (branchName.equals("South")) {
                    branch = south;
                } else {
                    throw new IllegalArgumentException("Unknown branch: " + branchName);
                }
                last = new Patient(parts[0], Integer.parseInt(parts[1].trim()), branch);
                System.out.println(last);
            } catch (IllegalArgumentException e) {   // includes NumberFormatException
                System.out.println("Rejected \"" + line + "\" : " + e.getMessage());
            }
        }
        System.out.println("Total registered (static): " + Patient.getRegisteredCount());

        System.out.println("--- References and lifetime ---");
        if (last != null) {
            Patient alias = last;   // second reference to the same object
            System.out.println("Same object: " + (alias == last));
            last = null;
            System.out.println("Still reachable through alias: " + alias);
            alias = null;           // no reference left: eligible for garbage collection
        }
        System.out.println("Count after removing references: " + Patient.getRegisteredCount());
    }
}
