export type TaskStatus = 'completed' | 'not_completed';

export interface Task {
  id: string;
  title: string;
  content: string;
  status: TaskStatus;
  createdAt: string;
  updatedAt: string;
}

export interface TaskPayload {
  title: string;
  content: string;
  status?: TaskStatus;
}