import { TypeSalle } from 'app/entities/enumerations/type-salle.model';

export interface ISalle {
  id: number;
  code?: string | null;
  nom?: string | null;
  batiment?: string | null;
  capacite?: number | null;
  type?: keyof typeof TypeSalle | null;
  reservee?: boolean | null;
}

export type NewSalle = Omit<ISalle, 'id'> & { id: null };
