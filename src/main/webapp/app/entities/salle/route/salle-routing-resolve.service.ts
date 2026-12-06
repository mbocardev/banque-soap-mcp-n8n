import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, catchError, of } from 'rxjs';

import { ISalle } from '../salle.model';
import { SalleService } from '../service/salle.service';

const salleResolve = (route: ActivatedRouteSnapshot): Observable<null | ISalle> => {
  const { id } = route.params;
  if (id) {
    const router = inject(Router);
    const service = inject(SalleService);
    return service.find(id).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status === 404) {
          router.navigate(['404']);
        } else {
          router.navigate(['error']);
        }
        return EMPTY;
      }),
    );
  }

  return of(null);
};

export default salleResolve;
