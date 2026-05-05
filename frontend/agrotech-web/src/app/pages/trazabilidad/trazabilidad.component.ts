import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { EventoTrazabilidad, Lote } from '../../models/domain.models';
import { LoteService } from '../../services/lote.service';
import { EventoPayload, TrazabilidadService } from '../../services/trazabilidad.service';
import { getErrorMessage } from '../../utils/error.util';

@Component({
  selector: 'app-trazabilidad',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, DatePipe],
  templateUrl: './trazabilidad.component.html',
  styleUrl: './trazabilidad.component.scss',
})
export class TrazabilidadComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly cdr = inject(ChangeDetectorRef);

  loteId = 0;
  lote: Lote | null = null;
  eventos: EventoTrazabilidad[] = [];
  loading = false;
  errorMessage = '';
  successMessage = '';

  readonly form = this.fb.nonNullable.group({
    tipoEvento: ['', [Validators.required]],
    descripcion: ['', [Validators.required, Validators.minLength(5)]],
    responsable: ['', [Validators.required]],
    fechaEvento: [''],
  });

  constructor(
    private readonly route: ActivatedRoute,
    private readonly loteService: LoteService,
    private readonly trazabilidadService: TrazabilidadService,
  ) {}

  ngOnInit(): void {
    const routeId = Number(this.route.snapshot.paramMap.get('loteId'));
    if (!Number.isFinite(routeId) || routeId <= 0) {
      this.errorMessage = 'El lote indicado no es valido.';
      this.cdr.detectChanges();
      return;
    }

    this.loteId = routeId;
    this.loadData();
  }

  loadData(): void {
    this.loading = true;
    this.errorMessage = '';

    forkJoin({
      lote: this.loteService.getById(this.loteId),
      eventos: this.trazabilidadService.getHistoryByLote(this.loteId),
    }).subscribe({
      next: ({ lote, eventos }) => {
        this.loading = false;
        this.lote = lote;
        this.eventos = eventos;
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

    const raw = this.form.getRawValue();
    const payload: EventoPayload = {
      loteId: this.loteId,
      tipoEvento: raw.tipoEvento,
      descripcion: raw.descripcion,
      responsable: raw.responsable,
      fechaEvento: raw.fechaEvento || null,
    };

    this.trazabilidadService.registerEvent(payload).subscribe({
      next: (event) => {
        this.successMessage = `Evento registrado. Bloque #${event.bloqueIndice} generado.`;
        this.errorMessage = '';
        this.form.reset({
          tipoEvento: '',
          descripcion: '',
          responsable: '',
          fechaEvento: '',
        });
        this.loadData();
      },
      error: (error: unknown) => {
        this.errorMessage = getErrorMessage(error);
        this.successMessage = '';
        this.cdr.detectChanges();
      },
    });
  }
}
