import { beforeEach, describe, expect, it, vi } from 'vitest';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { ISalle } from '../salle.model';
import { SalleService } from '../service/salle.service';

import { SalleFormService } from './salle-form.service';
import { SalleUpdate } from './salle-update';

describe('Salle Management Update Component', () => {
  let comp: SalleUpdate;
  let fixture: ComponentFixture<SalleUpdate>;
  let activatedRoute: ActivatedRoute;
  let salleFormService: SalleFormService;
  let salleService: SalleService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideTranslateService(),
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    });

    fixture = TestBed.createComponent(SalleUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    salleFormService = TestBed.inject(SalleFormService);
    salleService = TestBed.inject(SalleService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const salle: ISalle = { id: 15770 };

      activatedRoute.data = of({ salle });
      comp.ngOnInit();

      expect(comp.salle).toEqual(salle);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<ISalle>();
      const salle = { id: 8161 };
      vi.spyOn(salleFormService, 'getSalle').mockReturnValue(salle);
      vi.spyOn(salleService, 'update').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ salle });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(salle);
      saveSubject.complete();

      // THEN
      expect(salleFormService.getSalle).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(salleService.update).toHaveBeenCalledWith(expect.objectContaining(salle));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<ISalle>();
      const salle = { id: 8161 };
      vi.spyOn(salleFormService, 'getSalle').mockReturnValue({ id: null });
      vi.spyOn(salleService, 'create').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ salle: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(salle);
      saveSubject.complete();

      // THEN
      expect(salleFormService.getSalle).toHaveBeenCalled();
      expect(salleService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<ISalle>();
      const salle = { id: 8161 };
      vi.spyOn(salleService, 'update').mockReturnValue(saveSubject);
      vi.spyOn(comp, 'previousState');
      activatedRoute.data = of({ salle });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(salleService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
