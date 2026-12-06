package sn.esmt.reservation.service.mapper;

import org.mapstruct.*;
import sn.esmt.reservation.domain.Salle;
import sn.esmt.reservation.service.dto.SalleDTO;

/**
 * Mapper for the entity {@link Salle} and its DTO {@link SalleDTO}.
 */
@Mapper(componentModel = "spring")
public interface SalleMapper extends EntityMapper<SalleDTO, Salle> {}
