package sn.esmt.reservation.service.mapper;

import org.mapstruct.*;
import sn.esmt.reservation.domain.Reservation;
import sn.esmt.reservation.domain.Salle;
import sn.esmt.reservation.domain.User;
import sn.esmt.reservation.service.dto.ReservationDTO;
import sn.esmt.reservation.service.dto.SalleDTO;
import sn.esmt.reservation.service.dto.UserDTO;

/**
 * Mapper for the entity {@link Reservation} and its DTO {@link ReservationDTO}.
 */
@Mapper(componentModel = "spring")
public interface ReservationMapper extends EntityMapper<ReservationDTO, Reservation> {
    @Mapping(target = "salle", source = "salle", qualifiedByName = "salleCode")
    @Mapping(target = "utilisateur", source = "utilisateur", qualifiedByName = "userLogin")
    ReservationDTO toDto(Reservation s);

    @Named("salleCode")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "code", source = "code")
    SalleDTO toDtoSalleCode(Salle salle);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
