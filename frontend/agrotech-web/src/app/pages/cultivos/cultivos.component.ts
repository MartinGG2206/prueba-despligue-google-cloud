import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';

import { Cultivo, Finca } from '../../models/domain.models';
import { CultivoPayload, CultivoService } from '../../services/cultivo.service';
import { FincaService } from '../../services/finca.service';
import { getErrorMessage } from '../../utils/error.util';

@Component({
  selector: 'app-cultivos',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './cultivos.component.html',
  styleUrl: './cultivos.component.scss',
})
export class CultivosComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly cdr = inject(ChangeDetectorRef);

  cultivos: Cultivo[] = [];
  fincas: Finca[] = [];
  errorMessage = '';
  successMessage = '';
  editingId: number | null = null;
  loading = false;

  readonly form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required]],
    tipo: ['', [Validators.required]],
    fechaSiembra: ['', [Validators.required]],
    estado: ['Activo', [Validators.required]],
    fincaId: [0, [Validators.required, Validators.min(1)]],
  });

  constructor(
    private readonly cultivoService: CultivoService,
    private readonly fincaService: FincaService,
  ) {}

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.loading = true;
    forkJoin({
      fincas: this.fincaService.getAll(),
      cultivos: this.cultivoService.getAll(),
    }).subscribe({
      next: ({ fincas, cultivos }) => {
        this.loading = false;
        this.fincas = fincas;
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

    const payload = this.form.getRawValue() as CultivoPayload;
    const request = this.editingId
      ? this.cultivoService.update(this.editingId, payload)
      : this.cultivoService.create(payload);

    this.errorMessage = '';
    this.successMessage = '';

    request.subscribe({
      next: () => {
        this.successMessage = this.editingId ? 'Cultivo actualizado.' : 'Cultivo creado.';
        this.resetForm();
        this.loadData();
      },
      error: (error: unknown) => {
        this.errorMessage = getErrorMessage(error);
        this.cdr.detectChanges();
      },
    });
  }

  edit(cultivo: Cultivo): void {
    this.editingId = cultivo.id;
    this.form.patchValue({
      nombre: cultivo.nombre,
      tipo: cultivo.tipo,
      fechaSiembra: cultivo.fechaSiembra,
      estado: cultivo.estado,
      fincaId: cultivo.fincaId,
    });
  }

  remove(id: number): void {
    if (!confirm('¿Eliminar este cultivo?')) {
      return;
    }

    this.cultivoService.delete(id).subscribe({
      next: () => {
        this.successMessage = 'Cultivo eliminado.';
        this.loadData();
      },
      error: (error: unknown) => {
        this.errorMessage = getErrorMessage(error);
        this.cdr.detectChanges();
      },
    });
  }

  resetForm(): void {
    this.editingId = null;
    this.form.reset({
      nombre: '',
      tipo: '',
      fechaSiembra: '',
      estado: 'Activo',
      fincaId: 0,
    });
  }
}
