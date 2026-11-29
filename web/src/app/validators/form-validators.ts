import { AbstractControl, ValidationErrors } from '@angular/forms';

/** Same rule as the API: something@domain.tld */
export const EMAIL_PATTERN = /^[^@\s]+@[^@\s]+\.[^@\s]+$/;

/** Rejects empty and whitespace-only strings. */
export function notBlank(control: AbstractControl): ValidationErrors | null {
  const value = control.value;
  return typeof value === 'string' && value.trim().length > 0 ? null : { blank: true };
}