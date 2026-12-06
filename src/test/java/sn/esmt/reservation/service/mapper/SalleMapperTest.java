package sn.esmt.reservation.service.mapper;

import static sn.esmt.reservation.domain.SalleAsserts.*;
import static sn.esmt.reservation.domain.SalleTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SalleMapperTest {

    private SalleMapper salleMapper;

    @BeforeEach
    void setUp() {
        salleMapper = new SalleMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getSalleSample1();
        var actual = salleMapper.toEntity(salleMapper.toDto(expected));
        assertSalleAllPropertiesEquals(expected, actual);
    }
}
