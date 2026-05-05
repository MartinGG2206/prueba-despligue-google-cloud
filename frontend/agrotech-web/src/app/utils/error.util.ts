import { HttpErrorResponse } from '@angular/common/http';

import { ApiErrorPayload } from '../models/domain.models';

export function getErrorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    const payload = error.error as ApiErrorPayload | string | null;

    if (typeof payload === 'string' && payload.trim()) {
      return payload;
    }

    if (payload && typeof payload === 'object') {
      if (payload.message) {
        return payload.message;
      }

      if (payload.validationErrors) {
        return Object.values(payload.validationErrors).join(' ');
      }
    }

    if (error.message) {
      return error.message;
    }
  }

  return 'No fue posible completar la solicitud.';
}
