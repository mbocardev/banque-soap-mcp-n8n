import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbTooltip } from '@ng-bootstrap/ng-bootstrap/tooltip';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize } from 'rxjs';

import { TypeSalle } from 'app/entities/enumerations/type-salle.model';
import { AlertError } from 'app/shared/alert';
import { TranslateDirective } from 'app/shared/language';
import { ISalle } from '../salle.model';
import { SalleService } from '../service/salle.service';

import { SalleFormGroup, SalleFormService } from './salle-form.service';

@Component({
  selector: 'jhi-salle-update',
  templateUrl: './salle-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbTooltip],
})
export class SalleUpdate implements OnInit {
  readonly isSaving = signal(false);
  salle: ISalle | null = null;
  typeSalleValues = Object.keys(TypeSalle);

  protected salleService = inject(SalleService);
  protected salleFormService = inject(SalleFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: SalleFormGroup = this.salleFormService.createSalleFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ salle }) => {
      this.salle = salle;
      if (salle) {
        this.updateForm(salle);
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const salle = this.salleFormService.getSalle(this.editForm);
    if (salle.id === null) {
      this.subscribeToSaveResponse(this.salleService.create(salle));
    } else {
      this.subscribeToSaveResponse(this.salleService.update(salle));
    }
  }

  protected subscribeToSaveResponse(result: Observable<ISalle | null>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving.set(false);
  }

  protected updateForm(salle: ISalle): void {
    this.salle = salle;
    this.salleFormService.resetForm(this.editForm, salle);
  }
}
