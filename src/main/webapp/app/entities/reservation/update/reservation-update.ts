import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbInputDatepicker } from '@ng-bootstrap/ng-bootstrap/datepicker';
import { NgbTooltip } from '@ng-bootstrap/ng-bootstrap/tooltip';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { ISalle } from 'app/entities/salle/salle.model';
import { SalleService } from 'app/entities/salle/service/salle.service';
import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { AlertError } from 'app/shared/alert';
import { TranslateDirective } from 'app/shared/language';

import { IReservation } from '../reservation.model';
import { ReservationService } from '../service/reservation.service';

import { ReservationFormGroup, ReservationFormService } from './reservation-form.service';

@Component({
  selector: 'jhi-reservation-update',
  templateUrl: './reservation-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbInputDatepicker, NgbTooltip],
})
export class ReservationUpdate implements OnInit {
  readonly isSaving = signal(false);
  reservation: IReservation | null = null;

  sallesSharedCollection = signal<ISalle[]>([]);
  usersSharedCollection = signal<IUser[]>([]);

  protected reservationService = inject(ReservationService);
  protected reservationFormService = inject(ReservationFormService);
  protected salleService = inject(SalleService);
  protected userService = inject(UserService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: ReservationFormGroup = this.reservationFormService.createReservationFormGroup();

  compareSalle = (o1: ISalle | null, o2: ISalle | null): boolean => this.salleService.compareSalle(o1, o2);

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ reservation }) => {
      this.reservation = reservation;
      if (reservation) {
        this.updateForm(reservation);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const reservation = this.reservationFormService.getReservation(this.editForm);
    if (reservation.id === null) {
      this.subscribeToSaveResponse(this.reservationService.create(reservation));
    } else {
      this.subscribeToSaveResponse(this.reservationService.update(reservation));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IReservation | null>): void {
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

  protected updateForm(reservation: IReservation): void {
    this.reservation = reservation;
    this.reservationFormService.resetForm(this.editForm, reservation);

    this.sallesSharedCollection.update(salles => this.salleService.addSalleToCollectionIfMissing<ISalle>(salles, reservation.salle));
    this.usersSharedCollection.update(users => this.userService.addUserToCollectionIfMissing<IUser>(users, reservation.utilisateur));
  }

  protected loadRelationshipsOptions(): void {
    this.salleService
      .query()
      .pipe(map((res: HttpResponse<ISalle[]>) => res.body ?? []))
      .pipe(map((salles: ISalle[]) => this.salleService.addSalleToCollectionIfMissing<ISalle>(salles, this.reservation?.salle)))
      .subscribe((salles: ISalle[]) => this.sallesSharedCollection.set(salles));

    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(map((users: IUser[]) => this.userService.addUserToCollectionIfMissing<IUser>(users, this.reservation?.utilisateur)))
      .subscribe((users: IUser[]) => this.usersSharedCollection.set(users));
  }
}
