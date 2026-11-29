import { HttpErrorResponse } from '@angular/common/http';

export function extractErrorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    switch (error.status) {
      case 0:
        return "Serveur injoignable. Vérifie que l'API est démarrée.";
      case 401:
        return 'Email ou mot de passe incorrect.';
      case 409:
        return 'Cet email est déjà utilisé.';
    }
    const detail = error.error?.detail;
    if (typeof detail === 'string' && detail.length > 0) {
      return detail;
    }
  }
  return 'Une erreur est survenue. Réessaie.';
}