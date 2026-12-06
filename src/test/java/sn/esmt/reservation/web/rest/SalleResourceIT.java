package sn.esmt.reservation.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static sn.esmt.reservation.domain.SalleAsserts.*;
import static sn.esmt.reservation.web.rest.TestUtil.createUpdateProxyForBean;

import jakarta.persistence.EntityManager;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import sn.esmt.reservation.IntegrationTest;
import sn.esmt.reservation.domain.Salle;
import sn.esmt.reservation.domain.enumeration.TypeSalle;
import sn.esmt.reservation.repository.SalleRepository;
import sn.esmt.reservation.service.dto.SalleDTO;
import sn.esmt.reservation.service.mapper.SalleMapper;
import tools.jackson.databind.ObjectMapper;

/**
 * Integration tests for the {@link SalleResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class SalleResourceIT {

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_NOM = "AAAAAAAAAA";
    private static final String UPDATED_NOM = "BBBBBBBBBB";

    private static final String DEFAULT_BATIMENT = "AAAAAAAAAA";
    private static final String UPDATED_BATIMENT = "BBBBBBBBBB";

    private static final Integer DEFAULT_CAPACITE = 1;
    private static final Integer UPDATED_CAPACITE = 2;
    private static final Integer SMALLER_CAPACITE = 1 - 1;

    private static final TypeSalle DEFAULT_TYPE = TypeSalle.COURS;
    private static final TypeSalle UPDATED_TYPE = TypeSalle.TP;

    private static final Boolean DEFAULT_RESERVEE = false;
    private static final Boolean UPDATED_RESERVEE = true;

    private static final String ENTITY_API_URL = "/api/salles";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private SalleRepository salleRepository;

    @Autowired
    private SalleMapper salleMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSalleMockMvc;

    private Salle salle;

    private Salle insertedSalle;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Salle createEntity() {
        return new Salle()
            .code(DEFAULT_CODE)
            .nom(DEFAULT_NOM)
            .batiment(DEFAULT_BATIMENT)
            .capacite(DEFAULT_CAPACITE)
            .type(DEFAULT_TYPE)
            .reservee(DEFAULT_RESERVEE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Salle createUpdatedEntity() {
        return new Salle()
            .code(UPDATED_CODE)
            .nom(UPDATED_NOM)
            .batiment(UPDATED_BATIMENT)
            .capacite(UPDATED_CAPACITE)
            .type(UPDATED_TYPE)
            .reservee(UPDATED_RESERVEE);
    }

    @BeforeEach
    void initTest() {
        salle = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedSalle != null) {
            salleRepository.delete(insertedSalle);
            insertedSalle = null;
        }
    }

    @Test
    @Transactional
    void createSalle() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Salle
        SalleDTO salleDTO = salleMapper.toDto(salle);
        var returnedSalleDTO = om.readValue(
            restSalleMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salleDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            SalleDTO.class
        );

        // Validate the Salle in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedSalle = salleMapper.toEntity(returnedSalleDTO);
        assertSalleUpdatableFieldsEquals(returnedSalle, getPersistedSalle(returnedSalle));

        insertedSalle = returnedSalle;
    }

    @Test
    @Transactional
    void createSalleWithExistingId() throws Exception {
        // Create the Salle with an existing ID
        salle.setId(1L);
        SalleDTO salleDTO = salleMapper.toDto(salle);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restSalleMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salleDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Salle in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        salle.setCode(null);

        // Create the Salle, which fails.
        SalleDTO salleDTO = salleMapper.toDto(salle);

        restSalleMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salleDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        salle.setNom(null);

        // Create the Salle, which fails.
        SalleDTO salleDTO = salleMapper.toDto(salle);

        restSalleMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salleDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkReserveeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        salle.setReservee(null);

        // Create the Salle, which fails.
        SalleDTO salleDTO = salleMapper.toDto(salle);

        restSalleMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salleDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllSalles() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList
        restSalleMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(salle.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].batiment").value(hasItem(DEFAULT_BATIMENT)))
            .andExpect(jsonPath("$.[*].capacite").value(hasItem(DEFAULT_CAPACITE)))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].reservee").value(hasItem(DEFAULT_RESERVEE)));
    }

    @Test
    @Transactional
    void getSalle() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get the salle
        restSalleMockMvc
            .perform(get(ENTITY_API_URL_ID, salle.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(salle.getId().intValue()))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.nom").value(DEFAULT_NOM))
            .andExpect(jsonPath("$.batiment").value(DEFAULT_BATIMENT))
            .andExpect(jsonPath("$.capacite").value(DEFAULT_CAPACITE))
            .andExpect(jsonPath("$.type").value(DEFAULT_TYPE.toString()))
            .andExpect(jsonPath("$.reservee").value(DEFAULT_RESERVEE));
    }

    @Test
    @Transactional
    void getSallesByIdFiltering() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        Long id = salle.getId();

        defaultSalleFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultSalleFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultSalleFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllSallesByCodeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where code equals to
        defaultSalleFiltering("code.equals=" + DEFAULT_CODE, "code.equals=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllSallesByCodeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where code in
        defaultSalleFiltering("code.in=" + DEFAULT_CODE + "," + UPDATED_CODE, "code.in=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllSallesByCodeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where code is not null
        defaultSalleFiltering("code.specified=true", "code.specified=false");
    }

    @Test
    @Transactional
    void getAllSallesByCodeContainsSomething() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where code contains
        defaultSalleFiltering("code.contains=" + DEFAULT_CODE, "code.contains=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllSallesByCodeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where code does not contain
        defaultSalleFiltering("code.doesNotContain=" + UPDATED_CODE, "code.doesNotContain=" + DEFAULT_CODE);
    }

    @Test
    @Transactional
    void getAllSallesByNomIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where nom equals to
        defaultSalleFiltering("nom.equals=" + DEFAULT_NOM, "nom.equals=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllSallesByNomIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where nom in
        defaultSalleFiltering("nom.in=" + DEFAULT_NOM + "," + UPDATED_NOM, "nom.in=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllSallesByNomIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where nom is not null
        defaultSalleFiltering("nom.specified=true", "nom.specified=false");
    }

    @Test
    @Transactional
    void getAllSallesByNomContainsSomething() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where nom contains
        defaultSalleFiltering("nom.contains=" + DEFAULT_NOM, "nom.contains=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllSallesByNomNotContainsSomething() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where nom does not contain
        defaultSalleFiltering("nom.doesNotContain=" + UPDATED_NOM, "nom.doesNotContain=" + DEFAULT_NOM);
    }

    @Test
    @Transactional
    void getAllSallesByBatimentIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where batiment equals to
        defaultSalleFiltering("batiment.equals=" + DEFAULT_BATIMENT, "batiment.equals=" + UPDATED_BATIMENT);
    }

    @Test
    @Transactional
    void getAllSallesByBatimentIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where batiment in
        defaultSalleFiltering("batiment.in=" + DEFAULT_BATIMENT + "," + UPDATED_BATIMENT, "batiment.in=" + UPDATED_BATIMENT);
    }

    @Test
    @Transactional
    void getAllSallesByBatimentIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where batiment is not null
        defaultSalleFiltering("batiment.specified=true", "batiment.specified=false");
    }

    @Test
    @Transactional
    void getAllSallesByBatimentContainsSomething() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where batiment contains
        defaultSalleFiltering("batiment.contains=" + DEFAULT_BATIMENT, "batiment.contains=" + UPDATED_BATIMENT);
    }

    @Test
    @Transactional
    void getAllSallesByBatimentNotContainsSomething() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where batiment does not contain
        defaultSalleFiltering("batiment.doesNotContain=" + UPDATED_BATIMENT, "batiment.doesNotContain=" + DEFAULT_BATIMENT);
    }

    @Test
    @Transactional
    void getAllSallesByCapaciteIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where capacite equals to
        defaultSalleFiltering("capacite.equals=" + DEFAULT_CAPACITE, "capacite.equals=" + UPDATED_CAPACITE);
    }

    @Test
    @Transactional
    void getAllSallesByCapaciteIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where capacite in
        defaultSalleFiltering("capacite.in=" + DEFAULT_CAPACITE + "," + UPDATED_CAPACITE, "capacite.in=" + UPDATED_CAPACITE);
    }

    @Test
    @Transactional
    void getAllSallesByCapaciteIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where capacite is not null
        defaultSalleFiltering("capacite.specified=true", "capacite.specified=false");
    }

    @Test
    @Transactional
    void getAllSallesByCapaciteIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where capacite is greater than or equal to
        defaultSalleFiltering("capacite.greaterThanOrEqual=" + DEFAULT_CAPACITE, "capacite.greaterThanOrEqual=" + UPDATED_CAPACITE);
    }

    @Test
    @Transactional
    void getAllSallesByCapaciteIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where capacite is less than or equal to
        defaultSalleFiltering("capacite.lessThanOrEqual=" + DEFAULT_CAPACITE, "capacite.lessThanOrEqual=" + SMALLER_CAPACITE);
    }

    @Test
    @Transactional
    void getAllSallesByCapaciteIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where capacite is less than
        defaultSalleFiltering("capacite.lessThan=" + UPDATED_CAPACITE, "capacite.lessThan=" + DEFAULT_CAPACITE);
    }

    @Test
    @Transactional
    void getAllSallesByCapaciteIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where capacite is greater than
        defaultSalleFiltering("capacite.greaterThan=" + SMALLER_CAPACITE, "capacite.greaterThan=" + DEFAULT_CAPACITE);
    }

    @Test
    @Transactional
    void getAllSallesByTypeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where type equals to
        defaultSalleFiltering("type.equals=" + DEFAULT_TYPE, "type.equals=" + UPDATED_TYPE);
    }

    @Test
    @Transactional
    void getAllSallesByTypeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where type in
        defaultSalleFiltering("type.in=" + DEFAULT_TYPE + "," + UPDATED_TYPE, "type.in=" + UPDATED_TYPE);
    }

    @Test
    @Transactional
    void getAllSallesByTypeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where type is not null
        defaultSalleFiltering("type.specified=true", "type.specified=false");
    }

    @Test
    @Transactional
    void getAllSallesByReserveeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where reservee equals to
        defaultSalleFiltering("reservee.equals=" + DEFAULT_RESERVEE, "reservee.equals=" + UPDATED_RESERVEE);
    }

    @Test
    @Transactional
    void getAllSallesByReserveeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where reservee in
        defaultSalleFiltering("reservee.in=" + DEFAULT_RESERVEE + "," + UPDATED_RESERVEE, "reservee.in=" + UPDATED_RESERVEE);
    }

    @Test
    @Transactional
    void getAllSallesByReserveeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        // Get all the salleList where reservee is not null
        defaultSalleFiltering("reservee.specified=true", "reservee.specified=false");
    }

    private void defaultSalleFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultSalleShouldBeFound(shouldBeFound);
        defaultSalleShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultSalleShouldBeFound(String filter) throws Exception {
        restSalleMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(salle.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].batiment").value(hasItem(DEFAULT_BATIMENT)))
            .andExpect(jsonPath("$.[*].capacite").value(hasItem(DEFAULT_CAPACITE)))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].reservee").value(hasItem(DEFAULT_RESERVEE)));

        // Check, that the count call also returns 1
        restSalleMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultSalleShouldNotBeFound(String filter) throws Exception {
        restSalleMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restSalleMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingSalle() throws Exception {
        // Get the salle
        restSalleMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSalle() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the salle
        Salle updatedSalle = salleRepository.findById(salle.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedSalle are not directly saved in db
        em.detach(updatedSalle);
        updatedSalle
            .code(UPDATED_CODE)
            .nom(UPDATED_NOM)
            .batiment(UPDATED_BATIMENT)
            .capacite(UPDATED_CAPACITE)
            .type(UPDATED_TYPE)
            .reservee(UPDATED_RESERVEE);
        SalleDTO salleDTO = salleMapper.toDto(updatedSalle);

        restSalleMockMvc
            .perform(
                put(ENTITY_API_URL_ID, salleDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salleDTO))
            )
            .andExpect(status().isOk());

        // Validate the Salle in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedSalleToMatchAllProperties(updatedSalle);
    }

    @Test
    @Transactional
    void putNonExistingSalle() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        salle.setId(longCount.incrementAndGet());

        // Create the Salle
        SalleDTO salleDTO = salleMapper.toDto(salle);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSalleMockMvc
            .perform(
                put(ENTITY_API_URL_ID, salleDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salleDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Salle in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchSalle() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        salle.setId(longCount.incrementAndGet());

        // Create the Salle
        SalleDTO salleDTO = salleMapper.toDto(salle);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSalleMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(salleDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Salle in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSalle() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        salle.setId(longCount.incrementAndGet());

        // Create the Salle
        SalleDTO salleDTO = salleMapper.toDto(salle);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSalleMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salleDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Salle in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateSalleWithPatch() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the salle using partial update
        Salle partialUpdatedSalle = new Salle();
        partialUpdatedSalle.setId(salle.getId());

        partialUpdatedSalle.nom(UPDATED_NOM).type(UPDATED_TYPE);

        restSalleMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSalle.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSalle))
            )
            .andExpect(status().isOk());

        // Validate the Salle in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSalleUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedSalle, salle), getPersistedSalle(salle));
    }

    @Test
    @Transactional
    void fullUpdateSalleWithPatch() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the salle using partial update
        Salle partialUpdatedSalle = new Salle();
        partialUpdatedSalle.setId(salle.getId());

        partialUpdatedSalle
            .code(UPDATED_CODE)
            .nom(UPDATED_NOM)
            .batiment(UPDATED_BATIMENT)
            .capacite(UPDATED_CAPACITE)
            .type(UPDATED_TYPE)
            .reservee(UPDATED_RESERVEE);

        restSalleMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSalle.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSalle))
            )
            .andExpect(status().isOk());

        // Validate the Salle in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSalleUpdatableFieldsEquals(partialUpdatedSalle, getPersistedSalle(partialUpdatedSalle));
    }

    @Test
    @Transactional
    void patchNonExistingSalle() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        salle.setId(longCount.incrementAndGet());

        // Create the Salle
        SalleDTO salleDTO = salleMapper.toDto(salle);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSalleMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, salleDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(salleDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Salle in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSalle() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        salle.setId(longCount.incrementAndGet());

        // Create the Salle
        SalleDTO salleDTO = salleMapper.toDto(salle);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSalleMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(salleDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Salle in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSalle() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        salle.setId(longCount.incrementAndGet());

        // Create the Salle
        SalleDTO salleDTO = salleMapper.toDto(salle);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSalleMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(salleDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Salle in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteSalle() throws Exception {
        // Initialize the database
        insertedSalle = salleRepository.saveAndFlush(salle);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the salle
        restSalleMockMvc
            .perform(delete(ENTITY_API_URL_ID, salle.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return salleRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected Salle getPersistedSalle(Salle salle) {
        return salleRepository.findById(salle.getId()).orElseThrow();
    }

    protected void assertPersistedSalleToMatchAllProperties(Salle expectedSalle) {
        assertSalleAllPropertiesEquals(expectedSalle, getPersistedSalle(expectedSalle));
    }

    protected void assertPersistedSalleToMatchUpdatableProperties(Salle expectedSalle) {
        assertSalleAllUpdatablePropertiesEquals(expectedSalle, getPersistedSalle(expectedSalle));
    }
}
