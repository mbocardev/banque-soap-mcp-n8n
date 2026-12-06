import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Service, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { serverApiUrl } from 'app/config';
import { createRequestOption } from 'app/core/request';
import { ISalle, NewSalle } from '../salle.model';

export type PartialUpdateSalle = Partial<ISalle> & Pick<ISalle, 'id'>;

@Service()
export class SallesService {
  readonly sallesParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(undefined);
  readonly sallesResource = httpResource<ISalle[]>(() => {
    const params = this.sallesParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of salle that have been fetched. It is updated when the sallesResource emits a new value.
   * In case of error while fetching the salles, the signal is set to an empty array.
   */
  readonly salles = computed(() => (this.sallesResource.hasValue() ? this.sallesResource.value() : []));
  protected readonly resourceUrl = `${serverApiUrl}api/salles`;
}

@Service()
export class SalleService extends SallesService {
  protected readonly http = inject(HttpClient);

  create(salle: NewSalle): Observable<ISalle> {
    return this.http.post<ISalle>(this.resourceUrl, salle);
  }

  update(salle: ISalle): Observable<ISalle> {
    return this.http.put<ISalle>(`${this.resourceUrl}/${encodeURIComponent(this.getSalleIdentifier(salle))}`, salle);
  }

  partialUpdate(salle: PartialUpdateSalle): Observable<ISalle> {
    return this.http.patch<ISalle>(`${this.resourceUrl}/${encodeURIComponent(this.getSalleIdentifier(salle))}`, salle);
  }

  find(id: number): Observable<ISalle> {
    return this.http.get<ISalle>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<ISalle[]>> {
    const options = createRequestOption(req);
    return this.http.get<ISalle[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getSalleIdentifier(salle: Pick<ISalle, 'id'>): number {
    return salle.id;
  }

  compareSalle(o1: Pick<ISalle, 'id'> | null, o2: Pick<ISalle, 'id'> | null): boolean {
    return o1 && o2 ? this.getSalleIdentifier(o1) === this.getSalleIdentifier(o2) : o1 === o2;
  }

  addSalleToCollectionIfMissing<Type extends Pick<ISalle, 'id'>>(
    salleCollection: Type[],
    ...sallesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const salles: Type[] = sallesToCheck.filter(salleItem => salleItem !== null && salleItem !== undefined);
    if (salles.length > 0) {
      const salleCollectionIdentifiers = salleCollection.map(salleItem => this.getSalleIdentifier(salleItem));
      const sallesToAdd = salles.filter(salleItem => {
        const salleIdentifier = this.getSalleIdentifier(salleItem);
        if (salleCollectionIdentifiers.includes(salleIdentifier)) {
          return false;
        }
        salleCollectionIdentifiers.push(salleIdentifier);
        return true;
      });
      return [...sallesToAdd, ...salleCollection];
    }
    return salleCollection;
  }
}
