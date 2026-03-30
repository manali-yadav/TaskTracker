import { Component, OnInit, Inject, PLATFORM_ID, ChangeDetectorRef } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/auth.service';
import { TaskService } from '../../core/services/task.service';
import { TaskResponse, TaskStatus, TaskPriority, TaskRequest } from '../../shared/models/task.model';
import { ERROR_MESSAGES, SUCCESS_MESSAGES, LABELS } from '../../shared/constants/app.constants';
@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit {

  userName: string = '';
  userInitials: string = '';
  isAdmin: boolean = false;

  allTasks: TaskResponse[] = [];
  filteredTasks: TaskResponse[] = [];
  employees: any[] = [];

  activeTab: string = 'all';
  showCreateForm: boolean = false;
  errorMessage: string = '';
  successMessage: string = '';
  assignToMyself: boolean = false;

  // Filters
  searchTitle: string = '';
  filterStatus: string = '';
  filterEmployee: string = '';
  filterPriority: string = '';

  // Sorting
  sortColumn: string = '';
  sortDirection: 'asc' | 'desc' = 'asc';

  //status history
  showHistoryModal: boolean = false;
  selectedTask: TaskResponse | null = null;

  taskStatuses = Object.values(TaskStatus);
  taskPriorities = Object.values(TaskPriority);

  newTask: TaskRequest = {
    title: '',
    description: '',
    priority: TaskPriority.MEDIUM,
    dueDate: '',
    assignedTo: 0
  };

  constructor(
    private authService: AuthService,
    private taskService: TaskService,
    private router: Router,
    private cdr: ChangeDetectorRef,
    @Inject(PLATFORM_ID) private platformId: Object
  ) {}

  ngOnInit() {
    this.userName = this.authService.getName() || '';
    this.userInitials = this.userName.split(' ')
      .map(n => n[0]).join('').toUpperCase().slice(0, 2);
    this.isAdmin = this.authService.isAdmin();

    if (isPlatformBrowser(this.platformId)) {
      this.loadDashboard();
      if (this.isAdmin) this.loadEmployees();
    }

    if (isPlatformBrowser(this.platformId)) {
        this.loadDashboard();

        setInterval(() => {
          this.loadDashboard(); // refresh data only
        }, 30000);
      }
  }

 loadDashboard() {
   this.taskService.getDashboard().subscribe({
     next: (data) => {
       if (this.isAdmin) {
         this.allTasks = data.tasksICreated || [];
       } else {
         this.allTasks = data.myTasks || [];
       }
       this.applyFilters();
       this.cdr.detectChanges();
     },
     error: (err) => {
       this.errorMessage = err.userMessage || ERROR_MESSAGES.LOAD_DASHBOARD;
       this.cdr.detectChanges();
     }
   });
 }

  loadEmployees() {
    this.taskService.getAllEmployees().subscribe({
      next: (data) => {
        this.employees = data;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err.userMessage || ERROR_MESSAGES.LOAD_EMPLOYEES;
      }
    });
  }

  // ── Tabs ──
  setTab(tab: string) {
    this.activeTab = tab;
    this.applyFilters();
  }

  getTabTasks(tab: string): TaskResponse[] {
    if (tab === 'overdue') return this.allTasks.filter(t => t.isOverdue && t.status !== TaskStatus.DONE);
    if (tab === 'open') return this.allTasks.filter(t => t.status === TaskStatus.OPEN);
    if (tab === 'inprogress') return this.allTasks.filter(t => t.status === TaskStatus.IN_PROGRESS);
    if (tab === 'done') return this.allTasks.filter(t => t.status === TaskStatus.DONE);
    return this.allTasks;
  }

  // ── Filters ──
  applyFilters() {
    let tasks = this.getTabTasks(this.activeTab);

    if (this.searchTitle) {
      tasks = tasks.filter(t =>
        t.title.toLowerCase().includes(this.searchTitle.toLowerCase()));
    }

    if (this.filterStatus) {
      tasks = tasks.filter(t => t.status === this.filterStatus);
    }

    if (this.filterPriority) {
      tasks = tasks.filter(t => t.priority === this.filterPriority);
    }

    if (this.filterEmployee) {
      tasks = tasks.filter(t =>
        t.assignedToName.toLowerCase()
          .includes(this.filterEmployee.toLowerCase()));
    }

    this.filteredTasks = this.applySorting(tasks);
    this.cdr.detectChanges();
  }

  clearFilters() {
    this.searchTitle = '';
    this.filterStatus = '';
    this.filterPriority = '';
    this.filterEmployee = '';
    this.applyFilters();
  }

  // ── Sorting ──
  sortBy(column: string) {
    if (this.sortColumn === column) {
      this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortColumn = column;
      this.sortDirection = 'asc';
    }
    this.applyFilters();
  }

  applySorting(tasks: TaskResponse[]): TaskResponse[] {
    if (!this.sortColumn) return tasks;
    return [...tasks].sort((a, b) => {
      let valA: any = '';
      let valB: any = '';

      if (this.sortColumn === 'assignedToName') {
        valA = a.assignedToName; valB = b.assignedToName;
      } else if (this.sortColumn === 'dueDate') {
        valA = new Date(a.dueDate); valB = new Date(b.dueDate);
      } else if (this.sortColumn === 'priority') {
        const order = { HIGH: 1, MEDIUM: 2, LOW: 3 };
        valA = order[a.priority]; valB = order[b.priority];
      } else if (this.sortColumn === 'status') {
        valA = a.status; valB = b.status;
      }

      if (valA < valB) return this.sortDirection === 'asc' ? -1 : 1;
      if (valA > valB) return this.sortDirection === 'asc' ? 1 : -1;
      return 0;
    });
  }

  getSortIcon(column: string): string {
    if (this.sortColumn !== column) return '↕';
    return this.sortDirection === 'asc' ? '↑' : '↓';
  }

  // ── Stats ──
  get totalTasks() { return this.allTasks.length; }
  get openTasks() { return this.allTasks.filter(t => t.status === TaskStatus.OPEN).length; }
  get inProgressTasks() { return this.allTasks.filter(t => t.status === TaskStatus.IN_PROGRESS).length; }
  get doneTasks() { return this.allTasks.filter(t => t.status === TaskStatus.DONE).length; }
  get overdueTasks() { return this.allTasks.filter(t => t.isOverdue && t.status !== TaskStatus.DONE).length; }

  // ── Task Actions ──

  createTask() {
    if (this.assignToMyself) this.newTask.assignedTo = 0;
    this.taskService.createTask(this.newTask).subscribe({
      next: () => {
        this.successMessage = SUCCESS_MESSAGES.TASK_CREATED;
        this.showCreateForm = false;
        this.assignToMyself = false;
        this.resetForm();
        this.loadDashboard();
        setTimeout(() => this.successMessage = '', 3000);
      },
      error: (err) => {
        this.errorMessage = err.userMessage || ERROR_MESSAGES.CREATE_TASK;
      }
    });
  }



updateStatus(taskId: number, status: TaskStatus) {
  this.taskService.updateTaskStatus(taskId, status).subscribe({
    next: () => { this.loadDashboard(); },
    error: (err) => {
      this.errorMessage = err.userMessage || ERROR_MESSAGES.UPDATE_STATUS;
    }
  });
}

deleteTask(taskId: number) {
  if (confirm('Are you sure you want to delete this task?')) {
    this.taskService.deleteTask(taskId).subscribe({
      next: () => {
        this.successMessage = SUCCESS_MESSAGES.TASK_DELETED;
        this.loadDashboard();
        setTimeout(() => this.successMessage = '', 3000);
      },
      error: (err) => {
        this.errorMessage = err.userMessage || ERROR_MESSAGES.DELETE_TASK;
      }
    });
  }
}



  onAssignToMyselfChange() {
    if (this.assignToMyself) this.newTask.assignedTo = 0;
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  resetForm() {
    this.newTask = {
      title: '', description: '',
      priority: TaskPriority.MEDIUM,
      dueDate: '', assignedTo: 0
    };
  }

  getStatusClass(status: TaskStatus): string {
    switch(status) {
      case TaskStatus.OPEN: return 'status-open';
      case TaskStatus.IN_PROGRESS: return 'status-inprogress';
      case TaskStatus.DONE: return 'status-done';
      default: return '';
    }
  }

  getPriorityClass(priority: TaskPriority): string {
    switch(priority) {
      case TaskPriority.HIGH: return 'priority-high';
      case TaskPriority.MEDIUM: return 'priority-medium';
      case TaskPriority.LOW: return 'priority-low';
      default: return '';
    }
  }
  openHistory(task: TaskResponse) {
    this.taskService.getTaskHistory(task.id).subscribe({
      next: (data) => {
        this.selectedTask = data;
        this.showHistoryModal = true;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err.userMessage || 'Failed to load task history!';
      }
    });
  }

  closeHistory() {
    this.showHistoryModal = false;
    this.selectedTask = null;
  }

  formatDate(date: string): string {
    if (!date) return 'Not yet';
    return new Date(date).toLocaleString('en-IN', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }
}
