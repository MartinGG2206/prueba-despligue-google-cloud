import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { Cultivo } from '../models/domain.models';

export type CultivoPayload = Omit<Cultivo, 'id' | 'fincaNombre'>;

@Injectable({ providedIn: 'root' })
export class CultivoService {
  private readonly apiUrl = `${environment.apiUrl}/cultivos`;

  constructor(private readonly http: HttpClient) {}

  getAll(): Observable<Cultivo[]> {
    return this.http.get<Cultivo[]>(this.apiUrl);
  }

  getById(id: number): Observable<Cultivo> {
    return this.http.get<Cultivo>(`${this.apiUrl}/${id}`);
  }

  create(payload: CultivoPayload): Observable<Cultivo> {
    return this.http.post<Cultivo>(this.apiUrl, payload);
  }

  update(id: number, payload: CultivoPayload): Observable<Cultivo> {
    return this.http.put<Cultivo>(`${this.apiUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
