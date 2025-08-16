import { Routes } from '@angular/router';
import { MainLayout } from './layouts/main-layout/main-layout';
import { Home } from './pages/home/home';
import { Vocabulary } from './pages/vocabulary/vocabulary';
import { Practice } from './pages/practice/practice';
import { Session } from './pages/session/session';
import { Register } from './layouts/auth-layouts/register/register';
import { Login } from './layouts/auth-layouts/login/login';
import { TextReader } from './pages/text-reader/text-reader';

export const routes: Routes = [
  // Auth routes (không dùng layout chính)
  { path: 'login', component: Login },
  { path: 'register', component: Register },

  // Main layout routes
  {
    path: '',
    component: MainLayout,
    children: [
      { path: '', component: Home },
      { path: 'session', component: Session },
      { path: 'vocabulary', component: Vocabulary },
      { path: 'practice', component: Practice },
      { path: 'text-reader', component: TextReader}
    ]
  },

  // Redirect nếu route không tồn tại
  { path: '**', redirectTo: '', pathMatch: 'full' }
];