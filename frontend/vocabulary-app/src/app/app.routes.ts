import { Routes } from '@angular/router';
import { MainLayout } from './layouts/main-layout/main-layout';
import { Home } from './pages/home/home';
import { Practice } from './pages/practice/practice';
import { SessionComponent } from './pages/session/session';
import { Register } from './layouts/auth-layouts/register/register';
import { Login } from './layouts/auth-layouts/login/login';
import { TextReader } from './pages/text-reader/text-reader';
import { SessionDetailComponent } from './pages/session-detail/session-detail';
import { VocabularyComponent } from './pages/vocabulary/vocabulary';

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

      { path: 'session', component: SessionComponent },
      { path: 'sessions/new', component: TextReader },   
      { path: 'sessions/:id', component: SessionDetailComponent },

      { path: 'vocabulary', component: VocabularyComponent },
      { path: 'practice', component: Practice },
    ]
  },

  // Redirect nếu route không tồn tại
  { path: '**', redirectTo: '', pathMatch: 'full' }
];