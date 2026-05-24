package util;

import java.util.UUID;

public final class IdGenerator {

    private IdGenerator() {
    }

    public static long generateId() {
        return UUID.randomUUID()
                .getMostSignificantBits() & Long.MAX_VALUE;
    }
}
