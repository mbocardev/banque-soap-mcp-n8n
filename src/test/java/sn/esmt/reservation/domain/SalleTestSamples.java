package sn.esmt.reservation.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class SalleTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + 2 * Short.MAX_VALUE);

    public static Salle getSalleSample1() {
        return new Salle().id(1L).code("code1").nom("nom1").batiment("batiment1").capacite(1);
    }

    public static Salle getSalleSample2() {
        return new Salle().id(2L).code("code2").nom("nom2").batiment("batiment2").capacite(2);
    }

    public static Salle getSalleRandomSampleGenerator() {
        return new Salle()
            .id(longCount.incrementAndGet())
            .code(UUID.randomUUID().toString())
            .nom(UUID.randomUUID().toString())
            .batiment(UUID.randomUUID().toString())
            .capacite(intCount.incrementAndGet());
    }
}
