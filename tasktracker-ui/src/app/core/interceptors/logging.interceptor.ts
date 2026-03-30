import { HttpInterceptorFn, HttpResponse, HttpErrorResponse } from '@angular/common/http';
import { tap, catchError } from 'rxjs/operators';
import { throwError } from 'rxjs';
import { ERROR_MESSAGES } from '../../shared/constants/app.constants';

export const loggingInterceptor: HttpInterceptorFn = (req, next) => {

  const startTime = Date.now();

  // Log Request
  console.group(`HTTP Request — ${req.method} ${req.url}`);
  console.log('URL     :', req.url);
  console.log('Method  :', req.method);
  console.log('Headers :', req.headers.keys());
  if (req.body) console.log('Body    :', req.body);
  console.groupEnd();

  return next(req).pipe(

    // Log Response
    tap(event => {
      if (event instanceof HttpResponse) {
        const duration = Date.now() - startTime;
        console.group(`HTTP Response — ${req.method} ${req.url}`);
        console.log('Status  :', event.status);
        console.log('Duration:', `${duration}ms`);
        console.log('Body    :', event.body);
        console.groupEnd();
      }
    }),

    // Handle Errors globally
    catchError((error: HttpErrorResponse) => {
      const duration = Date.now() - startTime;

      console.group(`HTTP Error — ${req.method} ${req.url}`);
      console.error('Status  :', error.status);
      console.error('Duration:', `${duration}ms`);
      console.error('Message :', error.message);
      console.error('Error   :', error.error);
      console.groupEnd();

      // Handle specific error codes
      let errorMessage = '';

      switch (error.status) {
        case 400:
          errorMessage = error.error?.message || 'Bad request!';
          break;
        case 401:
          errorMessage = 'Session expired! Please login again.';
          break;
        case 403:
          errorMessage = 'You do not have permission to perform this action!';
          break;
        case 404:
          errorMessage = 'Requested resource not found!';
          break;
        case 500:
          errorMessage = 'Server error! Please try again later.';
          break;
        default:
          errorMessage = 'Something went wrong!';
      }

      // Return clean error
      return throwError(() => ({
        ...error,
        userMessage: errorMessage
      }));
    })
  );
};
