/** Each branch keeps its own token sequence in an instance field. */
public class CentreBranch {
    private final String branchName;
    private int tokenSequence = 0;

    public CentreBranch(String branchName) {
        this.branchName = branchName;
    }

    public String getBranchName() {
        return branchName;
    }

    /** synchronized: two counters of one branch cannot get the same token. */
    public synchronized int nextToken() {
        return ++tokenSequence;
    }
}
