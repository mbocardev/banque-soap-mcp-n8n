package sn.esmt.reservation.service.impl;

import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.esmt.reservation.domain.Salle;
import sn.esmt.reservation.repository.SalleRepository;
import sn.esmt.reservation.service.SalleService;
import sn.esmt.reservation.service.dto.SalleDTO;
import sn.esmt.reservation.service.mapper.SalleMapper;

/**
 * Service Implementation for managing {@link sn.esmt.reservation.domain.Salle}.
 */
@Service
@Transactional
public class SalleServiceImpl implements SalleService {

    private static final Logger LOG = LoggerFactory.getLogger(SalleServiceImpl.class);

    private final SalleRepository salleRepository;

    private final SalleMapper salleMapper;

    public SalleServiceImpl(SalleRepository salleRepository, SalleMapper salleMapper) {
        this.salleRepository = salleRepository;
        this.salleMapper = salleMapper;
    }

    @Override
    public SalleDTO save(SalleDTO salleDTO) {
        LOG.debug("Request to save Salle : {}", salleDTO);
        Salle salle = salleMapper.toEntity(salleDTO);
        salle = salleRepository.save(salle);
        return salleMapper.toDto(salle);
    }

    @Override
    public SalleDTO update(SalleDTO salleDTO) {
        LOG.debug("Request to update Salle : {}", salleDTO);
        Salle salle = salleMapper.toEntity(salleDTO);
        salle = salleRepository.save(salle);
        return salleMapper.toDto(salle);
    }

    @Override
    public Optional<SalleDTO> partialUpdate(SalleDTO salleDTO) {
        LOG.debug("Request to partially update Salle : {}", salleDTO);

        return salleRepository
            .findById(salleDTO.getId())
            .map(existingSalle -> {
                salleMapper.partialUpdate(existingSalle, salleDTO);

                return existingSalle;
            })
            .map(salleRepository::save)
            .map(salleMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SalleDTO> findOne(Long id) {
        LOG.debug("Request to get Salle : {}", id);
        return salleRepository.findById(id).map(salleMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Salle : {}", id);
        salleRepository.deleteById(id);
    }
}
