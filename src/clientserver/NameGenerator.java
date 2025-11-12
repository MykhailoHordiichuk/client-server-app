package clientserver;

import java.util.concurrent.atomic.AtomicInteger;

public class NameGenerator {
    private static final AtomicInteger SEQ = new AtomicInteger(1);

    public static String nextClientName() {
        return "client-" + SEQ.getAndIncrement();
    }
}