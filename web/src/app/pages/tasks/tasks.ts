import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { TaskItem } from '../../components/task-item/task-item';
import { Task } from '../../models/task.model';
import { TaskService } from '../../services/task';
import { extractErrorMessage } from '../../utils/http-error';
import { notBlank } from '../../validators/form-validators';

@Component({
  imports: [ReactiveFormsModule, TaskItem],
  selector: 'app-tasks',
  styleUrl: './tasks.css',
  templateUrl: './tasks.html',
})
export class Tasks {
  private readonly taskService = inject(TaskService);

  protected readonly form = new FormGroup({
    title: new FormControl('', {
      nonNullable: true,
      validators: [notBlank, Validators.maxLength(255)],
    }),
  });

  protected readonly tasks = signal<Task[]>([]);
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly errorMessage = signal<string | null>(null);

  async ngOnInit(): Promise<void> {
    try {
      this.tasks.set(await firstValueFrom(this.taskService.list()));
    } catch (error) {
      this.errorMessage.set(extractErrorMessage(error));
    } finally {
      this.loading.set(false);
    }
  }

  protected async addTask(): Promise<void> {
    if (this.form.invalid) {
      return;
    }
    this.saving.set(true);
    this.errorMessage.set(null);
    try {
      const title = this.form.controls.title.value.trim();
      const createdTask = await firstValueFrom(this.taskService.create(title));
      this.tasks.update((tasks) => [createdTask, ...tasks]);
      this.form.reset();
    } catch (error) {
      this.errorMessage.set(extractErrorMessage(error));
    } finally {
      this.saving.set(false);
    }
  }

  protected async completeTask(task: Task): Promise<void> {
    this.errorMessage.set(null);
    try {
      const updatedTask = await firstValueFrom(this.taskService.markCompleted(task));
      this.tasks.update((tasks) => tasks.map((t) => (t.id === updatedTask.id ? updatedTask : t)));
    } catch (error) {
      this.errorMessage.set(extractErrorMessage(error));
    }
  }

  protected async deleteTask(task: Task): Promise<void> {
    this.errorMessage.set(null);
    try {
      await firstValueFrom(this.taskService.remove(task.id));
      this.tasks.update((tasks) => tasks.filter((t) => t.id !== task.id));
    } catch (error) {
      this.errorMessage.set(extractErrorMessage(error));
    }
  }}
