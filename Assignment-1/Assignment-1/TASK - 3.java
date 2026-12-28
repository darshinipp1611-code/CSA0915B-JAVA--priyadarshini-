import java.util.ArrayList;
import java.util.List;

/*
 * Q3: decision and iteration logic.
 * Priority rules (same as Task 1): 1 emergency, 2 senior (age 60+),
 * 3 appointment, 4 walk-in. Equal priority: smaller token first.
 *
 * (a) ALGORITHM AllocateSlot(slots, patientId)
 *     INPUT:  array slots (empty value means free), patientId
 *     OUTPUT: index of allocated slot, or -1
 *     BEGIN
 *       IF patientId is blank THEN RETURN -1
 *       FOR i <- 0 TO length(slots) - 1 DO
 *         IF slots[i] is not empty THEN CONTINUE
 *         slots[i] <- patientId
 *         RETURN i
 *       END FOR
 *       RETURN -1            // no slot: caller adds patient to waiting list
 *     END
 *
 * (b) ALGORITHM SelectNext(queue)
 *     INPUT:  list queue
 *     OUTPUT: next patient (removed from queue), or NULL
 *     BEGIN
 *       IF queue is empty THEN RETURN NULL
 *       best <- queue[0]
 *       FOR each p IN queue DO
 *         IF Priority(p) < Priority(best) OR
 *            (Priority(p) = Priority(best) AND p.token < best.token) THEN
 *           best <- p
 *         END IF
 *       END FOR
 *       remove best from queue
 *       RETURN best
 *     END
 *
 * Termination: each FOR loop visits every element once, and the list does not
 * change inside the loop. The serving loop ends because each pass removes one
 * patient, and it uses BREAK when the queue is empty.
 *
 * Statements used:
 *   if-else : conditions on ranges and several tests (age, token comparison)
 *   switch  : choosing by one fixed value (patient type)
 *   continue: skip an occupied slot and check the next one
 *   break   : leave the serving loop
 *   return  : leave the method with its result
 */
class QueueLogicDemo {
    public static void main(String[] args) {
        String[] slots = {"P001", null, null};
        String[] requests = {"P002", "P003", "P004", ""};
        for (String id : requests) {
            int index = allocateSlot(slots, id);
            if (index >= 0) System.out.println(id + " -> slot " + index);
            else System.out.println("No slot for '" + id + "' (blank ID or all slots full)");
        }

        List<Entry> queue = new ArrayList<>();
        queue.add(new Entry(1, "Arun", 34, "WALKIN"));
        queue.add(new Entry(2, "Meena", 67, "WALKIN"));
        queue.add(new Entry(3, "Kavin", 8, "APPOINTMENT"));
        queue.add(new Entry(4, "Selvi", 45, "EMERGENCY"));

        System.out.println("Serving order:");
        while (true) {
            Entry next = selectNext(queue);
            if (next == null) break;
            System.out.println("Token " + next.token + " " + next.name);
        }
    }

    static int allocateSlot(String[] slots, String patientId) {
        if (patientId == null || patientId.isBlank()) return -1;
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] != null) continue;
            slots[i] = patientId;
            return i;
        }
        return -1;
    }

    static int priority(Entry e) {
        switch (e.type) {
            case "EMERGENCY":
                return 1;
            case "APPOINTMENT":
                return e.age >= 60 ? 2 : 3;
            default:
                return e.age >= 60 ? 2 : 4;
        }
    }

    static Entry selectNext(List<Entry> queue) {
        if (queue.isEmpty()) return null;
        Entry best = queue.get(0);
        for (Entry p : queue) {
            if (priority(p) < priority(best)
                    || (priority(p) == priority(best) && p.token < best.token)) {
                best = p;
            }
        }
        queue.remove(best);
        return best;
    }
}

class Entry {
    final int token;
    final String name;
    final int age;
    final String type;

    Entry(int token, String name, int age, String type) {
        this.token = token;
        this.name = name;
        this.age = age;
        this.type = type;
    }
}
