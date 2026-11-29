import { Component, computed, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { StatCard } from '../../components/stat-card/stat-card';
import { Task } from '../../models/task.model';
import { User } from '../../models/user.model';
import { ProfileService } from '../../services/profile';
import { SessionService } from '../../services/session';
import { TaskService } from '../../services/task';
import { extractErrorMessage } from '../../utils/http-error';
import { EMAIL_PATTERN, notBlank } from '../../validators/form-validators';

@Component({
  imports: [ReactiveFormsModule, StatCard],
  selector: 'app-profile',
  styleUrl: './profile.css',
  templateUrl: './profile.html',
})
export class Profile {
  private readonly profileService = inject(ProfileService);
  private readonly taskService = inject(TaskService);
  private readonly session = inject(SessionService);
  private readonly router = inject(Router);

  protected readonly user = signal<User | null>(null);
  protected readonly tasks = signal<Task[]>([]);
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly isEditing = signal(false);
  protected readonly isConfirmingDeletion = signal(false);
  protected readonly errorMessage = signal<string | null>(null);

  protected readonly totalTasks = computed(() => this.tasks().length);
  protected readonly completedTasks = computed(
    () => this.tasks().filter((task) => task.status === 'completed').length,
  );

  protected readonly form = new FormGroup({
    name: new FormControl('', {
      nonNullable: true,
      validators: [notBlank, Validators.maxLength(75)],
    }),
    email: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(EMAIL_PATTERN)],
    }),
  });

  async ngOnInit(): Promise<void> {
    try {
      const [user, tasks] = await Promise.all([
        firstValueFrom(this.profileService.getProfile()),
        firstValueFrom(this.taskService.list()),
      ]);
      this.user.set(user);
      this.tasks.set(tasks);
    } catch (error) {
      this.errorMessage.set(extractErrorMessage(error));
    } finally {
      this.loading.set(false);
    }
  }

  protected startEditing(user: User): void {
    this.form.setValue({ name: user.name, email: user.email });
    this.errorMessage.set(null);
    this.isEditing.set(true);
  }

  protected cancelEditing(): void {
    this.errorMessage.set(null);
    this.isEditing.set(false);
  }

  protected async saveProfile(): Promise<void> {
    if (this.form.invalid) {
      return;
    }
    const { name, email } = this.form.getRawValue();
    this.saving.set(true);
    this.errorMessage.set(null);
    try {
      const updatedUser = await firstValueFrom(
        this.profileService.updateProfile({ name: name.trim(), email: email.trim() }),
      );
      this.user.set(updatedUser);
      this.isEditing.set(false);
    } catch (error) {
      this.errorMessage.set(extractErrorMessage(error));
    } finally {
      this.saving.set(false);
    }
  }

  protected async deleteAccount(): Promise<void> {
    this.saving.set(true);
    this.errorMessage.set(null);
    try {
      await firstValueFrom(this.profileService.deleteAccount());
      this.session.clear();
      await this.router.navigateByUrl('/');
    } catch (error) {
      this.errorMessage.set(extractErrorMessage(error));
    } finally {
      this.saving.set(false);
    }
  }
}
