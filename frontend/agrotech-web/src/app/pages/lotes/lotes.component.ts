import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { Cultivo, Lote } from '../../models/domain.models';
import { CultivoService } from '../../services/cultivo.service';
import { LotePayload, LoteService } from '../../services/lote.service';
import { getErrorMessage } from '../../utils/error.util';

@Component({
  selector: 'app-lotes',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './lotes.component.html',
  styleUrl: './lotes.component.scss',
})
export class LotesComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly cdr = inject(ChangeDetectorRef);

  lotes: Lote[] = [];
  cultivos: Cultivo[] = [];
  errorMessage = '';
  successMessage = '';
  editingId: number | null = null;
  loading = false;

  readonly form = this.fb.nonNullable.group({
    codigo: ['', [Validators.required]],
    cultivoId: [0, [Validators.required, Validators.min(1)]],
    area: [0, [Validators.required, Validators.min(0.01)]],
    fechaCreacion: ['', [Validators.required]],
    estado: ['Disponible', [Validators.required]],
  });

  constructor(
    private readonly loteService: LoteService,
    private readonly cultivoService: CultivoService,
  ) {}

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.loading = true;
    forkJoin({
      lotes: this.loteService.getAll(),
      cultivos: this.cultivoService.getAll(),
    }).subscribe({
      next: ({ lotes, cultivos }) => {
        this.loading = false;
        this.lotes = lotes;
        this.cultivos = cultivos;
        this.cdr.detectChanges();
      },
      error: (error: unknown) => {
        this.loading = false;
        this.errorMessage = getErrorMessage(error);
        this.cdr.detectChanges();
      },
    });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const payload = this.form.getRawValue() as LotePayload;
    const request = this.editingId
      ? this.loteService.update(this.editingId, payload)
      : this.loteService.create(payload);

    request.subscribe({
      next: () => {
        this.successMessage = this.editingId ? 'Lote actualizado.' : 'Lote creado.';
        this.errorMessage = '';
        this.resetForm();
        this.loadData();
      },
      error: (error: unknown) => {
        this.errorMessage = getErrorMessage(error);
        this.successMessage = '';
        this.cdr.detectChanges();
      },
    });
  }

  edit(lote: Lote): void {
    this.editingId = lote.id;
    this.form.patchValue({
      codigo: lote.codigo,
      cultivoId: lote.cultivoId,
      area: lote.area,
      fechaCreacion: lote.fechaCreacion,
      estado: lote.estado,
    });
  }

  remove(id: number): void {
    if (!confirm('¿Eliminar este lote?')) {
      return;
    }

    this.loteService.delete(id).subscribe({
      next: () => {
        this.successMessage = 'Lote eliminado.';
        this.errorMessage = '';
        this.loadData();
      },
      error: (error: unknown) => {
        this.errorMessage = getErrorMessage(error);
        this.successMessage = '';
        this.cdr.detectChanges();
      },
    });
  }

  resetForm(): void {
    this.editingId = null;
    this.form.reset({
      codigo: '',
      cultivoId: 0,
      area: 0,
      fechaCreacion: '',
      estado: 'Disponible',
    });
  }
}
