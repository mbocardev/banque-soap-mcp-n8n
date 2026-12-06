import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Service, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { DATE_FORMAT, serverApiUrl } from 'app/config';
import { createRequestOption } from 'app/core/request';
import { IReservation, NewReservation } from '../reservation.model';

export type PartialUpdateReservation = Partial<IReservation> & Pick<IReservation, 'id'>;

type RestOf<T extends IReservation | NewReservation> = Omit<T, 'jour' | 'dateCreation'> & {
  jour?: string | null;
  dateCreation?: string | null;
};

export type RestReservation = RestOf<IReservation>;

export type NewRestReservation = RestOf<NewReservation>;

export type PartialUpdateRestReservation = RestOf<PartialUpdateReservation>;

@Service()
export class ReservationsService {
  readonly reservationsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly reservationsResource = httpResource<RestReservation[]>(() => {
    const params = this.reservationsParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of reservation that have been fetched. It is updated when the reservationsResource emits a new value.
   * In case of error while fetching the reservations, the signal is set to an empty array.
   */
  readonly reservations = computed(() =>
    (this.reservationsResource.hasValue() ? this.reservationsResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly resourceUrl = `${serverApiUrl}api/reservations`;

  protected convertValueFromServer(restReservation: RestReservation): IReservation {
    return {
      ...restReservation,
      jour: restReservation.jour ? dayjs(restReservation.jour) : undefined,
      dateCreation: restReservation.dateCreation ? dayjs(restReservation.dateCreation) : undefined,
    };
  }
}

@Service()
export class ReservationService extends ReservationsService {
  protected readonly http = inject(HttpClient);

  create(reservation: NewReservation): Observable<IReservation> {
    const copy = this.convertValueFromClient(reservation);
    return this.http.post<RestReservation>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(reservation: IReservation): Observable<IReservation> {
    const copy = this.convertValueFromClient(reservation);
    return this.http
      .put<RestReservation>(`${this.resourceUrl}/${encodeURIComponent(this.getReservationIdentifier(reservation))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(reservation: PartialUpdateReservation): Observable<IReservation> {
    const copy = this.convertValueFromClient(reservation);
    return this.http
      .patch<RestReservation>(`${this.resourceUrl}/${encodeURIComponent(this.getReservationIdentifier(reservation))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IReservation> {
    return this.http
      .get<RestReservation>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IReservation[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestReservation[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getReservationIdentifier(reservation: Pick<IReservation, 'id'>): number {
    return reservation.id;
  }

  compareReservation(o1: Pick<IReservation, 'id'> | null, o2: Pick<IReservation, 'id'> | null): boolean {
    return o1 && o2 ? this.getReservationIdentifier(o1) === this.getReservationIdentifier(o2) : o1 === o2;
  }

  addReservationToCollectionIfMissing<Type extends Pick<IReservation, 'id'>>(
    reservationCollection: Type[],
    ...reservationsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const reservations: Type[] = reservationsToCheck.filter(reservationItem => reservationItem !== null && reservationItem !== undefined);
    if (reservations.length > 0) {
      const reservationCollectionIdentifiers = reservationCollection.map(reservationItem => this.getReservationIdentifier(reservationItem));
      const reservationsToAdd = reservations.filter(reservationItem => {
        const reservationIdentifier = this.getReservationIdentifier(reservationItem);
        if (reservationCollectionIdentifiers.includes(reservationIdentifier)) {
          return false;
        }
        reservationCollectionIdentifiers.push(reservationIdentifier);
        return true;
      });
      return [...reservationsToAdd, ...reservationCollection];
    }
    return reservationCollection;
  }

  protected convertValueFromClient<T extends IReservation | NewReservation | PartialUpdateReservation>(reservation: T): RestOf<T> {
    return {
      ...reservation,
      jour: reservation.jour?.format(DATE_FORMAT) ?? null,
      dateCreation: reservation.dateCreation?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestReservation): IReservation {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestReservation[]): IReservation[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
