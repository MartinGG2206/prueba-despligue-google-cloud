import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { Lote } from '../models/domain.models';

export type LotePayload = Omit<Lote, 'id' | 'cultivoNombre' | 'fincaNombre'>;

@Injectable({ providedIn: 'root' })
export class LoteService {
  private readonly apiUrl = `${environment.apiUrl}/lotes`;

  constructor(private readonly http: HttpClient) {}

  getAll(): Observable<Lote[]> {
    return this.http.get<Lote[]>(this.apiUrl);
  }

  getById(id: number): Observable<Lote> {
    return this.http.get<Lote>(`${this.apiUrl}/${id}`);
  }

  create(payload: LotePayload): Observable<Lote> {
    return this.http.post<Lote>(this.apiUrl, payload);
  }

  update(id: number, payload: LotePayload): Observable<Lote> {
    return this.http.put<Lote>(`${this.apiUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
