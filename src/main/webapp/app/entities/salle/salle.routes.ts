import { Routes } from '@angular/router';

import { ASC } from 'app/config';
import { userRouteAccessService } from 'app/core/auth';

import SalleResolve from './route/salle-routing-resolve.service';

const salleRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/salle').then(m => m.Salle),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/salle-detail').then(m => m.SalleDetail),
    resolve: {
      salle: SalleResolve,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/salle-update').then(m => m.SalleUpdate),
    resolve: {
      salle: SalleResolve,
    },
    canActivate: [userRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/salle-update').then(m => m.SalleUpdate),
    resolve: {
      salle: SalleResolve,
    },
    canActivate: [userRouteAccessService],
  },
];

export default salleRoute;
