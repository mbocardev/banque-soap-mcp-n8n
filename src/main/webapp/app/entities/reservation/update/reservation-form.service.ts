import { Service } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config';
import { IReservation, NewReservation } from '../reservation.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IReservation for edit and NewReservationFormGroupInput for create.
 */
type ReservationFormGroupInput = IReservation | PartialWithRequiredKeyOf<NewReservation>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IReservation | NewReservation> = Omit<T, 'dateCreation'> & {
  dateCreation?: string | null;
};

type ReservationFormRawValue = FormValueOf<IReservation>;

type NewReservationFormRawValue = FormValueOf<NewReservation>;

type ReservationFormDefaults = Pick<NewReservation, 'id' | 'dateCreation'>;

type ReservationFormGroupContent = {
  id: FormControl<ReservationFormRawValue['id'] | NewReservation['id']>;
  jour: FormControl<ReservationFormRawValue['jour']>;
  email: FormControl<ReservationFormRawValue['email']>;
  dateCreation: FormControl<ReservationFormRawValue['dateCreation']>;
  salle: FormControl<ReservationFormRawValue['salle']>;
  utilisateur: FormControl<ReservationFormRawValue['utilisateur']>;
};

export type ReservationFormGroup = FormGroup<ReservationFormGroupContent>;

@Service()
export class ReservationFormService {
  createReservationFormGroup(reservation?: ReservationFormGroupInput): ReservationFormGroup {
    const reservationRawValue = this.convertReservationToReservationRawValue({
      ...this.getFormDefaults(),
      ...(reservation ?? { id: null }),
    });

    return new FormGroup<ReservationFormGroupContent>({
      id: new FormControl(
        { value: reservationRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      jour: new FormControl(reservationRawValue.jour, {
        validators: [Validators.required],
      }),
      email: new FormControl(reservationRawValue.email, {
        validators: [
          Validators.required,
          Validators.pattern('^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$'), // NOSONAR
        ],
      }),
      dateCreation: new FormControl(reservationRawValue.dateCreation),
      salle: new FormControl(reservationRawValue.salle, {
        validators: [Validators.required],
      }),
      utilisateur: new FormControl(reservationRawValue.utilisateur),
    });
  }

  getReservation(form: ReservationFormGroup): IReservation | NewReservation {
    return this.convertReservationRawValueToReservation(form.getRawValue());
  }

  resetForm(form: ReservationFormGroup, reservation: ReservationFormGroupInput): void {
    const reservationRawValue = this.convertReservationToReservationRawValue({ ...this.getFormDefaults(), ...reservation });
    form.reset({
      ...reservationRawValue,
      id: { value: reservationRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): ReservationFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      dateCreation: currentTime,
    };
  }

  private convertReservationRawValueToReservation(
    rawReservation: ReservationFormRawValue | NewReservationFormRawValue,
  ): IReservation | NewReservation {
    return {
      ...rawReservation,
      dateCreation: dayjs(rawReservation.dateCreation, DATE_TIME_FORMAT),
    };
  }

  private convertReservationToReservationRawValue(
    reservation: IReservation | (Partial<NewReservation> & ReservationFormDefaults),
  ): ReservationFormRawValue | PartialWithRequiredKeyOf<NewReservationFormRawValue> {
    return {
      ...reservation,
      dateCreation: reservation.dateCreation ? reservation.dateCreation.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
