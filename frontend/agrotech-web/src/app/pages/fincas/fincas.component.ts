import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { Finca } from '../../models/domain.models';
import { FincaPayload, FincaService } from '../../services/finca.service';
import { getErrorMessage } from '../../utils/error.util';

@Component({
  selector: 'app-fincas',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './fincas.component.html',
  styleUrl: './fincas.component.scss',
})
export class FincasComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly cdr = inject(ChangeDetectorRef);

  fincas: Finca[] = [];
  errorMessage = '';
  successMessage = '';
  editingId: number | null = null;
  loading = false;

  readonly form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.minLength(3)]],
    ubicacion: ['', [Validators.required, Validators.minLength(3)]],
    propietario: ['', [Validators.required, Validators.minLength(3)]],
  });

  constructor(
    private readonly fincaService: FincaService,
  ) {}

  ngOnInit(): void {
    this.loadFincas();
  }

  loadFincas(): void {
    this.loading = true;
    this.fincaService.getAll().subscribe({
      next: (fincas) => {
        this.loading = false;
        this.fincas = fincas;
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

    const payload = this.form.getRawValue() as FincaPayload;
    this.errorMessage = '';
    this.successMessage = '';

    const request = this.editingId
      ? this.fincaService.update(this.editingId, payload)
      : this.fincaService.create(payload);

    request.subscribe({
      next: () => {
        this.successMessage = this.editingId ? 'Finca actualizada.' : 'Finca creada.';
        this.resetForm();
        this.loadFincas();
      },
      error: (error: unknown) => {
        this.errorMessage = getErrorMessage(error);
        this.cdr.detectChanges();
      },
    });
  }

  edit(finca: Finca): void {
    this.editingId = finca.id;
    this.successMessage = '';
    this.form.patchValue(finca);
  }

  remove(id: number): void {
    if (!confirm('¿Eliminar esta finca?')) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';
    this.fincaService.delete(id).subscribe({
      next: () => {
        this.successMessage = 'Finca eliminada.';
        this.loadFincas();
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
      ubicacion: '',
      propietario: '',
    });
  }
}
