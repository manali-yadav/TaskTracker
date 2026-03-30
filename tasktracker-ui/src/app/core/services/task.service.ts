import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { TaskRequest, TaskResponse, TaskStatus } from '../../shared/models/task.model';
@Injectable({
  providedIn: 'root'
})
export class TaskService {

  private baseUrl = 'http://localhost:8081/api/tasks';

  constructor(private http: HttpClient) {}

  getAllEmployees(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/employees`);
  }

  createTask(request: TaskRequest): Observable<TaskResponse> {
    return this.http.post<TaskResponse>(`${this.baseUrl}`, request);
  }

  getCreatedTasks(): Observable<TaskResponse[]> {
    return this.http.get<TaskResponse[]>(`${this.baseUrl}/created`);
  }

  getAssignedTasks(): Observable<TaskResponse[]> {
    return this.http.get<TaskResponse[]>(`${this.baseUrl}/assigned`);
  }

  getDashboard(): Observable<any> {
    return this.http.get<any>(`${this.baseUrl}/dashboard`);
  }

  updateTask(id: number, request: TaskRequest): Observable<TaskResponse> {
    return this.http.put<TaskResponse>(`${this.baseUrl}/${id}`, request);
  }

  updateTaskStatus(id: number, status: TaskStatus): Observable<TaskResponse> {
    return this.http.patch<TaskResponse>(
      `${this.baseUrl}/${id}/status?status=${status}`, {}
    );
  }

  deleteTask(id: number): Observable<string> {
    return this.http.delete<string>(`${this.baseUrl}/${id}`,
      { responseType: 'text' as 'json' });
  }

  getTaskHistory(id :number) :Observable<TaskResponse>
  {
    return this.http.get<TaskResponse>(`${this.baseUrl}/${id}/history`);
  }
}
