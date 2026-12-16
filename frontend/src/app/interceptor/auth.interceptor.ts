import { inject } from '@angular/core';
import { AuthService } from '../services/authService';
import { environment } from '../../environments/environment';
import { HttpInterceptorFn } from '@angular/common/http';

export const authInterceptor: HttpInterceptorFn  = (req, next) => {

    const authService = inject(AuthService);

    const token = authService.getAccessToken();
    const tokenType = sessionStorage.getItem('tokenType') ?? 'Bearer';

    const isApiRequest = req.url.startsWith(environment.apiUrl);

    const isPublicEndPoint = 
    req.url === `${environment.apiUrl}/api/auth/login` ||
    req.url === `${environment.apiUrl}/api/register`;  

     if (!token || !isApiRequest || isPublicEndPoint) {
    return next(req);
  }

  const authRequest  = req.clone({
    setHeaders: {
    Authorization: `${tokenType} ${token}`   
 }
  })
  return next (authRequest);
}