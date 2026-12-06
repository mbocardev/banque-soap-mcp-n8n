package sn.esmt.reservation.service;

import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.esmt.reservation.domain.*; // for static metamodels
import sn.esmt.reservation.domain.Salle;
import sn.esmt.reservation.repository.SalleRepository;
import sn.esmt.reservation.service.criteria.SalleCriteria;
import sn.esmt.reservation.service.dto.SalleDTO;
import sn.esmt.reservation.service.mapper.SalleMapper;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Salle} entities in the database.
 * The main input is a {@link SalleCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link SalleDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class SalleQueryService extends QueryService<Salle> {

    private static final Logger LOG = LoggerFactory.getLogger(SalleQueryService.class);

    private final SalleRepository salleRepository;

    private final SalleMapper salleMapper;

    public SalleQueryService(SalleRepository salleRepository, SalleMapper salleMapper) {
        this.salleRepository = salleRepository;
        this.salleMapper = salleMapper;
    }

    /**
     * Return a {@link Page} of {@link SalleDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<SalleDTO> findByCriteria(SalleCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Salle> specification = createSpecification(criteria);
        return salleRepository.findAll(specification, page).map(salleMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(SalleCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Salle> specification = createSpecification(criteria);
        return salleRepository.count(specification);
    }

    /**
     * Function to convert {@link SalleCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Salle> createSpecification(SalleCriteria criteria) {
        Specification<Salle> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), Salle_.id),
                    buildStringSpecification(criteria.getCode(), Salle_.code),
                    buildStringSpecification(criteria.getNom(), Salle_.nom),
                    buildStringSpecification(criteria.getBatiment(), Salle_.batiment),
                    buildRangeSpecification(criteria.getCapacite(), Salle_.capacite),
                    buildSpecification(criteria.getType(), Salle_.type),
                    buildSpecification(criteria.getReservee(), Salle_.reservee),
                    buildSpecification(criteria.getReservationsId(), root ->
                        root.join(Salle_.reservationses, JoinType.LEFT).get(Reservation_.id)
                    )
                )
            );
        }
        return specification;
    }
}
