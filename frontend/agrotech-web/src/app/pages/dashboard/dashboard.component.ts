import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { Bloque, BlockchainValidationResponse } from '../../models/domain.models';
import { BlockchainService } from '../../services/blockchain.service';
import { CultivoService } from '../../services/cultivo.service';
import { FincaService } from '../../services/finca.service';
import { LoteService } from '../../services/lote.service';
import { getErrorMessage } from '../../utils/error.util';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss',
})
export class DashboardComponent implements OnInit {
  loading = true;
  errorMessage = '';
  recentBlocks: Bloque[] = [];
  validation: BlockchainValidationResponse | null = null;
  stats = {
    fincas: 0,
    cultivos: 0,
    lotes: 0,
    bloques: 0,
  };

  constructor(
    private readonly fincaService: FincaService,
    private readonly cultivoService: CultivoService,
    private readonly loteService: LoteService,
    private readonly blockchainService: BlockchainService,
    private readonly cdr: ChangeDetectorRef,
  ) {}

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {
    this.loading = true;
    this.errorMessage = '';

    forkJoin({
      fincas: this.fincaService.getAll(),
      cultivos: this.cultivoService.getAll(),
      lotes: this.loteService.getAll(),
      bloques: this.blockchainService.getBlocks(),
      validation: this.blockchainService.validate(),
    }).subscribe({
      next: ({ fincas, cultivos, lotes, bloques, validation }) => {
        this.loading = false;
        this.stats = {
          fincas: fincas.length,
          cultivos: cultivos.length,
          lotes: lotes.length,
          bloques: bloques.length,
        };
        this.recentBlocks = [...bloques].reverse().slice(0, 5);
        this.validation = validation;
        this.cdr.detectChanges();
      },
      error: (error: unknown) => {
        this.loading = false;
        this.errorMessage = getErrorMessage(error);
        this.cdr.detectChanges();
      },
    });
  }
}
