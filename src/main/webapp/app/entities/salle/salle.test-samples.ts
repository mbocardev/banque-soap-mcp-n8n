import { ISalle, NewSalle } from './salle.model';

export const sampleWithRequiredData: ISalle = {
  id: 3810,
  code: 'puisque intrépide',
  nom: 'plouf que',
  reservee: false,
};

export const sampleWithPartialData: ISalle = {
  id: 14869,
  code: 'alors',
  nom: 'où de sorte que délégation',
  capacite: 8476,
  reservee: true,
};

export const sampleWithFullData: ISalle = {
  id: 19516,
  code: 'ha loufoque membre t',
  nom: 'ouille',
  batiment: 'pourvu que',
  capacite: 21780,
  type: 'REUNION',
  reservee: true,
};

export const sampleWithNewData: NewSalle = {
  code: 'taire insuffisamment',
  nom: 'hystérique membre du personnel',
  reservee: false,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
