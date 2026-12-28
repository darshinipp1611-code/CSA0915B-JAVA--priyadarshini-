/** One registered patient. Static members belong to the class, not to one object. */
public class Patient {
    public static final String CENTRE_NAME = "Community Health Centre";

    private static int registeredCount = 0;   // shared by all Patient objects

    private final String patientId;           // one copy per object
    private final String name;
    private final int age;
    private final String branchName;
    private final int tokenNumber;

    public Patient(String name, int age, CentreBranch branch) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Invalid age: " + age);
        }
        // Counters change only after validation, so rejected input uses no ID or token.
        registeredCount++;
        this.patientId = String.format("P%04d", registeredCount);
        this.name = name.trim();
        this.age = age;
        this.branchName = branch.getBranchName();
        this.tokenNumber = branch.nextToken();
    }

    public static int getRegisteredCount() {
        return registeredCount;
    }

    @Override
    public String toString() {
        return patientId + " | " + name + " | age " + age + " | "
                + branchName + " | token " + tokenNumber;
    }
}
