import { Component } from '@angular/core';
import { AuthService } from './core/auth.service';
import { AuthResponse } from './core/models';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css'],
})
export class AppComponent {
  user: AuthResponse | null = null;

  constructor(public readonly auth: AuthService) {
    this.auth.currentUser$.subscribe((u) => (this.user = u));
  }
}
