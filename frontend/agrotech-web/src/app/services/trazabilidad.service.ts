import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { EventoTrazabilidad } from '../models/domain.models';

export interface EventoPayload {
  loteId: number;
  tipoEvento: string;
  descripcion: string;
  responsable: string;
  fechaEvento: string | null;
}

@Injectable({ providedIn: 'root' })
export class TrazabilidadService {
  private readonly apiUrl = `${environment.apiUrl}/trazabilidad`;

  constructor(private readonly http: HttpClient) {}

  registerEvent(payload: EventoPayload): Observable<EventoTrazabilidad> {
    return this.http.post<EventoTrazabilidad>(`${this.apiUrl}/evento`, payload);
  }

  getHistoryByLote(loteId: number): Observable<EventoTrazabilidad[]> {
    return this.http.get<EventoTrazabilidad[]>(`${this.apiUrl}/lote/${loteId}`);
  }
}
