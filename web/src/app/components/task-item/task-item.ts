import { Component, computed, input, output } from '@angular/core';
import { Task } from '../../models/task.model';

@Component({
  imports: [],
  selector: 'app-task-item',
  styleUrl: './task-item.css',
  templateUrl: './task-item.html',
})
export class TaskItem {
  readonly task = input.required<Task>();
  readonly completeRequested = output<Task>();
  readonly deleteRequested = output<Task>();

  protected isCompleted = computed(() => this.task().status === 'completed');
}
