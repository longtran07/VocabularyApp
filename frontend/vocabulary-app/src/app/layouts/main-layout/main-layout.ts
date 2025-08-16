import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { HeaderComponent } from '../../shared/header/header';

@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [RouterOutlet, HeaderComponent],
  template: `
    <div class="min-h-screen bg-gray-50">
      <!-- Header -->
      <app-header></app-header>
      
      <!-- Main Content với padding-top để tránh bị header che -->
      <main class="pt-16">
        <router-outlet></router-outlet>
      </main>
    </div>
  `, // Đóng template string đúng cách
  styleUrl: './main-layout.scss'
})
export class MainLayout {}
