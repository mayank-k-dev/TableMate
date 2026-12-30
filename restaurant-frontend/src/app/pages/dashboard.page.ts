import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { finalize } from 'rxjs';
import { ApiService } from '../services/api.service';
import { DashboardSummary, ReservationAnalytics } from '../models/models';
import { ReservationAnalyticsComponent } from '../components/reservation-analytics.component';

@Component({
  standalone: true,
  imports: [CommonModule, ReservationAnalyticsComponent],
  template: `
    <section class="page">
      <div class="page-head">
        <div>
          <span class="eyebrow">OVERVIEW</span>
          <h1>Dashboard</h1>
          <p class="muted">A live overview of today's restaurant operations.</p>
        </div>
        <button class="btn" (click)="load()" [disabled]="loading() || analyticsLoading()">↻ Refresh</button>
      </div>

      <div class="stats">
        <div class="stat">
          <span>Today's reservations</span>
          <b>{{ summary()?.todayReservations ?? '—' }}</b>
          <small>Bookings on today's date</small>
        </div>
        <div class="stat">
          <span>Dining tables</span>
          <b>{{ summary()?.totalTables ?? '—' }}</b>
          <small>{{ summary()?.activeTables ?? 0 }} active tables</small>
        </div>
        <div class="stat">
          <span>Customers</span>
          <b>{{ summary()?.totalCustomers ?? '—' }}</b>
          <small>Registered customers</small>
        </div>
        <div class="stat">
          <span>Menu items</span>
          <b>{{ summary()?.totalMenuItems ?? '—' }}</b>
          <small>Items in catalogue</small>
        </div>
      </div>

      <app-reservation-analytics
        [analytics]="analytics()"
        [loading]="analyticsLoading()"
        [selectedRange]="selectedRange()"
        (rangeChange)="onRangeChange($event)"
      />

      <div class="panel">
        <div class="panel-head">
          <div>
            <h2>Getting started</h2>
            <p class="muted">Set up your restaurant before accepting reservations.</p>
          </div>
          <span class="pill">Quick guide</span>
        </div>
        <div class="steps">
          <div><b>01</b><strong>Create menu categories</strong><span>Organise your menu into sections.</span></div>
          <div><b>02</b><strong>Add dining tables</strong><span>Set table numbers and seating capacity.</span></div>
          <div><b>03</b><strong>Register customers</strong><span>Save contact details for bookings.</span></div>
          <div><b>04</b><strong>Manage reservations</strong><span>Check availability and confirm bookings.</span></div>
        </div>
      </div>

      <p class="error" *ngIf="error()">{{ error() }}</p>
    </section>
  `
})
export class DashboardPage implements OnInit {
  private readonly api = inject(ApiService);

  readonly summary = signal<DashboardSummary | null>(null);
  readonly analytics = signal<ReservationAnalytics | null>(null);
  readonly selectedRange = signal('ALL');
  readonly loading = signal(false);
  readonly analyticsLoading = signal(false);
  readonly error = signal('');

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loadSummary();
    this.loadAnalytics(this.selectedRange());
  }

  onRangeChange(range: string): void {
    this.selectedRange.set(range);
    this.loadAnalytics(range);
  }

  private loadSummary(): void {
    this.loading.set(true);
    this.api
      .summary()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: summary => {
          this.summary.set(summary);
          this.error.set('');
        },
        error: () => {
          this.error.set('Could not load dashboard. Ensure Spring Boot and MySQL are running.');
        }
      });
  }

  private loadAnalytics(range: string): void {
    this.analyticsLoading.set(true);
    this.api
      .analytics(range)
      .pipe(finalize(() => this.analyticsLoading.set(false)))
      .subscribe({
        next: analytics => {
          this.analytics.set(analytics);
          this.error.set('');
        },
        error: () => {
          this.error.set('Could not load reservation analytics. Ensure Spring Boot and MySQL are running.');
        }
      });
  }
}
