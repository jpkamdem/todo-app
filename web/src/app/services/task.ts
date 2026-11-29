import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../config/api.config';
import { Task, TaskPayload } from '../models/task.model';

@Injectable({ providedIn: 'root' })
export class TaskService {
  private readonly http = inject(HttpClient);
  private readonly tasksUrl = `${API_URL}/tasks`;

  list(): Observable<Task[]> {
    return this.http.get<Task[]>(this.tasksUrl);
  }

  create(title: string): Observable<Task> {
    const payload: TaskPayload = { title, content: '' };
    return this.http.post<Task>(this.tasksUrl, payload);
  }

  markCompleted(task: Task): Observable<Task> {
    const payload: TaskPayload = { title: task.title, content: task.content, status: 'completed' };
    return this.http.put<Task>(`${this.tasksUrl}/${task.id}`, payload);
  }

  remove(taskId: string): Observable<void> {
    return this.http.delete<void>(`${this.tasksUrl}/${taskId}`);
  }
}
