export const API_URLS = {
  AUTH_BASE: 'http://localhost:8081/api/auth',
  TASKS_BASE: 'http://localhost:8081/api/tasks'
};

export const SUCCESS_MESSAGES = {
  TASK_CREATED: 'Task created successfully!',
  TASK_DELETED: 'Task deleted successfully!',
  REGISTER_SUCCESS: 'Registered successfully! Redirecting...'
};

export const ERROR_MESSAGES = {
  LOAD_DASHBOARD: 'Failed to load dashboard!',
  LOAD_EMPLOYEES: 'Failed to load employees!',
  CREATE_TASK: 'Failed to create task!',
  UPDATE_STATUS: 'Failed to update status!',
  DELETE_TASK: 'Failed to delete task!',
  LOGIN_FAILED: 'Login failed!',
  REGISTER_FAILED: 'Registration failed!'
};

export const LABELS = {
  APP_NAME: 'Task Tracker',
  ADMIN: 'Admin',
  EMPLOYEE: 'Employee',
  NO_TASKS: 'No tasks found.',
  NO_TASKS_ASSIGNED: 'No tasks assigned to you yet.',
  NO_TASKS_CREATED: 'No tasks created yet.'
};
