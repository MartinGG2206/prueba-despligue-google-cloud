import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { Finca } from '../models/domain.models';

export type FincaPayload = Omit<Finca, 'id'>;

@Injectable({ providedIn: 'root' })
export class FincaService {
  private readonly apiUrl = `${environment.apiUrl}/fincas`;

  constructor(private readonly http: HttpClient) {}

  getAll(): Observable<Finca[]> {
    return this.http.get<Finca[]>(this.apiUrl);
  }

  getById(id: number): Observable<Finca> {
    return this.http.get<Finca>(`${this.apiUrl}/${id}`);
  }

  create(payload: FincaPayload): Observable<Finca> {
    return this.http.post<Finca>(this.apiUrl, payload);
  }

  update(id: number, payload: FincaPayload): Observable<Finca> {
    return this.http.put<Finca>(`${this.apiUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
