import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { forkJoin } from 'rxjs';

import { Bloque, BlockchainValidationResponse } from '../../models/domain.models';
import { BlockchainService } from '../../services/blockchain.service';
import { getErrorMessage } from '../../utils/error.util';

@Component({
  selector: 'app-blockchain-viewer',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './blockchain-viewer.component.html',
  styleUrl: './blockchain-viewer.component.scss',
})
export class BlockchainViewerComponent implements OnInit {
  blocks: Bloque[] = [];
  validation: BlockchainValidationResponse | null = null;
  loading = false;
  errorMessage = '';

  constructor(
    private readonly blockchainService: BlockchainService,
    private readonly cdr: ChangeDetectorRef,
  ) {}

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.loading = true;
    this.errorMessage = '';

    forkJoin({
      blocks: this.blockchainService.getBlocks(),
      validation: this.blockchainService.validate(),
    }).subscribe({
      next: ({ blocks, validation }) => {
        this.loading = false;
        this.blocks = blocks;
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
