import dayjs from 'dayjs/esm';

import { ISalle } from 'app/entities/salle/salle.model';
import { IUser } from 'app/entities/user/user.model';

export interface IReservation {
  id: number;
  jour?: dayjs.Dayjs | null;
  email?: string | null;
  dateCreation?: dayjs.Dayjs | null;
  salle?: Pick<ISalle, 'id' | 'code'> | null;
  utilisateur?: Pick<IUser, 'id' | 'login'> | null;
}

export type NewReservation = Omit<IReservation, 'id'> & { id: null };
