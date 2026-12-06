package sn.esmt.reservation.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ReservationTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static Reservation getReservationSample1() {
        return new Reservation().id(1L).email("email1");
    }

    public static Reservation getReservationSample2() {
        return new Reservation().id(2L).email("email2");
    }

    public static Reservation getReservationRandomSampleGenerator() {
        return new Reservation().id(longCount.incrementAndGet()).email(UUID.randomUUID().toString());
    }
}
