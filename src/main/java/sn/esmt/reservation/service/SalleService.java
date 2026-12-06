package sn.esmt.reservation.service;

import java.util.Optional;
import sn.esmt.reservation.service.dto.SalleDTO;

/**
 * Service Interface for managing {@link sn.esmt.reservation.domain.Salle}.
 */
public interface SalleService {
    /**
     * Save a salle.
     *
     * @param salleDTO the entity to save.
     * @return the persisted entity.
     */
    SalleDTO save(SalleDTO salleDTO);

    /**
     * Updates a salle.
     *
     * @param salleDTO the entity to update.
     * @return the persisted entity.
     */
    SalleDTO update(SalleDTO salleDTO);

    /**
     * Partially updates a salle.
     *
     * @param salleDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<SalleDTO> partialUpdate(SalleDTO salleDTO);

    /**
     * Get the "id" salle.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<SalleDTO> findOne(Long id);

    /**
     * Delete the "id" salle.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
