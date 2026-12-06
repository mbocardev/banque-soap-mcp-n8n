package sn.esmt.reservation.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.esmt.reservation.domain.ReservationTestSamples.*;
import static sn.esmt.reservation.domain.SalleTestSamples.*;

import org.junit.jupiter.api.Test;
import sn.esmt.reservation.web.rest.TestUtil;

class ReservationTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Reservation.class);
        Reservation reservation1 = getReservationSample1();
        Reservation reservation2 = new Reservation();
        assertThat(reservation1).isNotEqualTo(reservation2);

        reservation2.setId(reservation1.getId());
        assertThat(reservation1).isEqualTo(reservation2);

        reservation2 = getReservationSample2();
        assertThat(reservation1).isNotEqualTo(reservation2);
    }

    @Test
    void salleTest() {
        Reservation reservation = getReservationRandomSampleGenerator();
        Salle salleBack = getSalleRandomSampleGenerator();

        reservation.setSalle(salleBack);
        assertThat(reservation.getSalle()).isEqualTo(salleBack);

        reservation.salle(null);
        assertThat(reservation.getSalle()).isNull();
    }
}
