import dayjs from 'dayjs/esm';

import { IReservation, NewReservation } from './reservation.model';

export const sampleWithRequiredData: IReservation = {
  id: 30105,
  jour: dayjs('2026-10-23'),
  email: 'w@m=e.>:[',
};

export const sampleWithPartialData: IReservation = {
  id: 23424,
  jour: dayjs('2026-10-23'),
  email: "ZO3@'\\./M",
  dateCreation: dayjs('2026-10-23T08:01'),
};

export const sampleWithFullData: IReservation = {
  id: 27073,
  jour: dayjs('2026-10-22'),
  email: '-^cU@bax:x.n.!Z!',
  dateCreation: dayjs('2026-10-22T17:27'),
};

export const sampleWithNewData: NewReservation = {
  jour: dayjs('2026-10-23'),
  email: 'K\\ijB@TGV:X.IS',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
