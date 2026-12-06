import { Service } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { ISalle, NewSalle } from '../salle.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ISalle for edit and NewSalleFormGroupInput for create.
 */
type SalleFormGroupInput = ISalle | PartialWithRequiredKeyOf<NewSalle>;

type SalleFormDefaults = Pick<NewSalle, 'id' | 'reservee'>;

type SalleFormGroupContent = {
  id: FormControl<ISalle['id'] | NewSalle['id']>;
  code: FormControl<ISalle['code']>;
  nom: FormControl<ISalle['nom']>;
  batiment: FormControl<ISalle['batiment']>;
  capacite: FormControl<ISalle['capacite']>;
  type: FormControl<ISalle['type']>;
  reservee: FormControl<ISalle['reservee']>;
};

export type SalleFormGroup = FormGroup<SalleFormGroupContent>;

@Service()
export class SalleFormService {
  createSalleFormGroup(salle?: SalleFormGroupInput): SalleFormGroup {
    const salleRawValue = {
      ...this.getFormDefaults(),
      ...(salle ?? { id: null }),
    };

    return new FormGroup<SalleFormGroupContent>({
      id: new FormControl(
        { value: salleRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      code: new FormControl(salleRawValue.code, {
        validators: [Validators.required, Validators.maxLength(20)],
      }),
      nom: new FormControl(salleRawValue.nom, {
        validators: [Validators.required, Validators.maxLength(100)],
      }),
      batiment: new FormControl(salleRawValue.batiment, {
        validators: [Validators.maxLength(50)],
      }),
      capacite: new FormControl(salleRawValue.capacite, {
        validators: [Validators.min(1)],
      }),
      type: new FormControl(salleRawValue.type),
      reservee: new FormControl(salleRawValue.reservee, {
        validators: [Validators.required],
      }),
    });
  }

  getSalle(form: SalleFormGroup): ISalle | NewSalle {
    return form.getRawValue();
  }

  resetForm(form: SalleFormGroup, salle: SalleFormGroupInput): void {
    const salleRawValue = { ...this.getFormDefaults(), ...salle };
    form.reset({
      ...salleRawValue,
      id: { value: salleRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): SalleFormDefaults {
    return {
      id: null,
      reservee: false,
    };
  }
}
