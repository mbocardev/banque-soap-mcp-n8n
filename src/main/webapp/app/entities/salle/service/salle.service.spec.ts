import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { ISalle } from '../salle.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../salle.test-samples';

import { SalleService } from './salle.service';

const requireRestSample: ISalle = {
  ...sampleWithRequiredData,
};

describe('Salle Service', () => {
  let service: SalleService;
  let httpMock: HttpTestingController;
  let expectedResult: ISalle | ISalle[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(SalleService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  describe('Service methods', () => {
    it('should find an element', () => {
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.find(123).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should create a Salle', () => {
      const salle = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(salle).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a Salle', () => {
      const salle = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(salle).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a Salle', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of Salle', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a Salle', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests).toHaveLength(1);
    });

    describe('addSalleToCollectionIfMissing', () => {
      it('should add a Salle to an empty array', () => {
        const salle: ISalle = sampleWithRequiredData;
        expectedResult = service.addSalleToCollectionIfMissing([], salle);
        expect(expectedResult).toEqual([salle]);
      });

      it('should not add a Salle to an array that contains it', () => {
        const salle: ISalle = sampleWithRequiredData;
        const salleCollection: ISalle[] = [
          {
            ...salle,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addSalleToCollectionIfMissing(salleCollection, salle);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a Salle to an array that doesn't contain it", () => {
        const salle: ISalle = sampleWithRequiredData;
        const salleCollection: ISalle[] = [sampleWithPartialData];
        expectedResult = service.addSalleToCollectionIfMissing(salleCollection, salle);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(salle);
      });

      it('should add only unique Salle to an array', () => {
        const salleArray: ISalle[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const salleCollection: ISalle[] = [sampleWithRequiredData];
        expectedResult = service.addSalleToCollectionIfMissing(salleCollection, ...salleArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const salle: ISalle = sampleWithRequiredData;
        const salle2: ISalle = sampleWithPartialData;
        expectedResult = service.addSalleToCollectionIfMissing([], salle, salle2);
        expect(expectedResult).toEqual([salle, salle2]);
      });

      it('should accept null and undefined values', () => {
        const salle: ISalle = sampleWithRequiredData;
        expectedResult = service.addSalleToCollectionIfMissing([], null, salle, undefined);
        expect(expectedResult).toEqual([salle]);
      });

      it('should return initial array if no Salle is added', () => {
        const salleCollection: ISalle[] = [sampleWithRequiredData];
        expectedResult = service.addSalleToCollectionIfMissing(salleCollection, undefined, null);
        expect(expectedResult).toEqual(salleCollection);
      });
    });

    describe('compareSalle', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareSalle(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 8161 };
        const entity2 = null;

        const compareResult1 = service.compareSalle(entity1, entity2);
        const compareResult2 = service.compareSalle(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 8161 };
        const entity2 = { id: 15770 };

        const compareResult1 = service.compareSalle(entity1, entity2);
        const compareResult2 = service.compareSalle(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return true if primaryKey matches', () => {
        const entity1 = { id: 8161 };
        const entity2 = { id: 8161 };

        const compareResult1 = service.compareSalle(entity1, entity2);
        const compareResult2 = service.compareSalle(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
