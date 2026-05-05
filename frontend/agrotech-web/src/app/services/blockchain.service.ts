import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { Bloque, BlockchainValidationResponse } from '../models/domain.models';

@Injectable({ providedIn: 'root' })
export class BlockchainService {
  private readonly apiUrl = `${environment.apiUrl}/blockchain`;

  constructor(private readonly http: HttpClient) {}

  getBlocks(): Observable<Bloque[]> {
    return this.http.get<Bloque[]>(this.apiUrl);
  }

  validate(): Observable<BlockchainValidationResponse> {
    return this.http.get<BlockchainValidationResponse>(`${this.apiUrl}/validar`);
  }
}
