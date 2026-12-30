import {
  AfterViewInit,
  Component,
  ElementRef,
  EventEmitter,
  Input,
  NgZone,
  OnChanges,
  OnDestroy,
  Output,
  SimpleChanges,
  ViewChild,
  inject
} from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  Chart,
  ChartConfiguration,
  ChartOptions,
  TooltipItem,
  registerables
} from 'chart.js';
import { ReservationAnalytics } from '../models/models';

Chart.register(...registerables);

type ChartSlot = 'daily' | 'status' | 'monthly' | 'guest';
type DestroyableChart = { destroy(): void };

const RANGE_OPTIONS = [
  { value: 'ALL', label: 'All time' },
  { value: 'LAST_30_DAYS', label: 'Last 30 days' },
  { value: 'LAST_7_DAYS', label: 'Last 7 days' },
  { value: 'THIS_MONTH', label: 'This month' }
] as const;

const STATUS_COLORS: Record<string, string> = {
  CONFIRMED: '#176b4b',
  CHECKED_IN: '#0284c7',
  CANCELLED: '#b64242',
  COMPLETED: '#d97706'
};

@Component({
  selector: 'app-reservation-analytics',
  standalone: true,
  imports: [CommonModule],
  template: `
    <section class="analytics-section" aria-label="Reservation Analytics">
      <div class="analytics-header">
        <div>
          <span class="eyebrow">RESERVATION ANALYTICS</span>
          <h2>Reservation insights &amp; trends</h2>
          <p class="muted">
            Live metrics computed directly from your MySQL reservation records.
          </p>
        </div>

        <div class="range-tabs" role="group" aria-label="Analytics date range">
          <button
            type="button"
            class="range-btn"
            *ngFor="let opt of rangeOptions"
            [class.active]="selectedRange === opt.value"
            [disabled]="loading"
            (click)="selectRange(opt.value)"
          >
            {{ opt.label }}
          </button>
        </div>
      </div>

      <div class="analytics-kpis" *ngIf="analytics as data">
        <div class="kpi-chip">
          <span>Total reservations</span>
          <b>{{ data.summary.totalReservations }}</b>
          <small>{{ data.summary.activeReservations }} active (confirmed / checked-in)</small>
        </div>
        <div class="kpi-chip">
          <span>Total guests</span>
          <b>{{ data.summary.totalGuests }}</b>
          <small>Avg {{ data.summary.averagePartySize | number:'1.1-1' }} guests per booking</small>
        </div>
        <div class="kpi-chip">
          <span>Completion rate</span>
          <b>{{ data.summary.completionRate | number:'1.1-1' }}%</b>
          <small>Share of completed bookings</small>
        </div>
        <div class="kpi-chip">
          <span>Cancellation rate</span>
          <b>{{ data.summary.cancellationRate | number:'1.1-1' }}%</b>
          <small>Share of cancelled bookings</small>
        </div>
      </div>

      <div class="analytics-grid">
        <article class="panel chart-card">
          <div class="panel-head">
            <div>
              <h3>Daily reservation counts</h3>
              <p class="muted">Bookings grouped by reservation date</p>
            </div>
            <span class="pill">Bar chart</span>
          </div>
          <div class="chart-box">
            <canvas #dailyCanvas aria-label="Daily reservation counts bar chart"></canvas>
            <div class="chart-empty" *ngIf="!loading && !hasDailyData">
              No daily reservation records available for this period.
            </div>
            <div class="chart-empty" *ngIf="loading">Loading analytics...</div>
          </div>
        </article>

        <article class="panel chart-card">
          <div class="panel-head">
            <div>
              <h3>Reservation status distribution</h3>
              <p class="muted">Confirmed, Checked-in, Cancelled &amp; Completed</p>
            </div>
            <span class="pill">Pie chart</span>
          </div>
          <div class="chart-box">
            <canvas #statusCanvas aria-label="Reservation status distribution pie chart"></canvas>
            <div class="chart-empty" *ngIf="!loading && !hasStatusData">
              No reservation status records available for this period.
            </div>
            <div class="chart-empty" *ngIf="loading">Loading analytics...</div>
          </div>
        </article>

        <article class="panel chart-card">
          <div class="panel-head">
            <div>
              <h3>Monthly reservation trends</h3>
              <p class="muted">Reservation volume across months</p>
            </div>
            <span class="pill">Line chart</span>
          </div>
          <div class="chart-box">
            <canvas #monthlyCanvas aria-label="Monthly reservation trends line chart"></canvas>
            <div class="chart-empty" *ngIf="!loading && !hasMonthlyData">
              No monthly reservation trend data available for this period.
            </div>
            <div class="chart-empty" *ngIf="loading">Loading analytics...</div>
          </div>
        </article>

        <article class="panel chart-card">
          <div class="panel-head">
            <div>
              <h3>Guest-count distribution</h3>
              <p class="muted">Party size bins (1–2, 3–4, 5–6, 7+ guests)</p>
            </div>
            <span class="pill">Histogram</span>
          </div>
          <div class="chart-box">
            <canvas #guestCanvas aria-label="Guest-count distribution histogram"></canvas>
            <div class="chart-empty" *ngIf="!loading && !hasGuestData">
              No guest-count data available for this period.
            </div>
            <div class="chart-empty" *ngIf="loading">Loading analytics...</div>
          </div>
        </article>
      </div>
    </section>
  `
})
export class ReservationAnalyticsComponent implements AfterViewInit, OnChanges, OnDestroy {
  @Input() analytics: ReservationAnalytics | null = null;
  @Input() loading = false;
  @Input() selectedRange = 'ALL';
  @Output() rangeChange = new EventEmitter<string>();

  @ViewChild('dailyCanvas') dailyCanvas?: ElementRef<HTMLCanvasElement>;
  @ViewChild('statusCanvas') statusCanvas?: ElementRef<HTMLCanvasElement>;
  @ViewChild('monthlyCanvas') monthlyCanvas?: ElementRef<HTMLCanvasElement>;
  @ViewChild('guestCanvas') guestCanvas?: ElementRef<HTMLCanvasElement>;

  readonly rangeOptions = RANGE_OPTIONS;

  private readonly ngZone = inject(NgZone);
  private readonly charts: Partial<Record<ChartSlot, DestroyableChart>> = {};
  private viewReady = false;
  private rafId: number | null = null;

  get hasDailyData(): boolean {
    return (this.analytics?.dailyCounts ?? []).some(point => point.count > 0);
  }

  get hasStatusData(): boolean {
    return (this.analytics?.statusDistribution ?? []).some(item => item.count > 0);
  }

  get hasMonthlyData(): boolean {
    return (this.analytics?.monthlyTrends ?? []).some(point => point.count > 0);
  }

  get hasGuestData(): boolean {
    return (this.analytics?.guestCountDistribution ?? []).some(bucket => bucket.count > 0);
  }

  ngAfterViewInit(): void {
    this.viewReady = true;
    this.scheduleRender();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (this.viewReady && (changes['analytics'] || changes['loading'])) {
      this.scheduleRender();
    }
  }

  ngOnDestroy(): void {
    if (this.rafId !== null) {
      cancelAnimationFrame(this.rafId);
      this.rafId = null;
    }
    this.destroyAllCharts();
  }

  selectRange(range: string): void {
    if (range !== this.selectedRange) {
      this.rangeChange.emit(range);
    }
  }

  private scheduleRender(): void {
    if (this.rafId !== null) {
      cancelAnimationFrame(this.rafId);
      this.rafId = null;
    }
    this.ngZone.runOutsideAngular(() => {
      this.rafId = requestAnimationFrame(() => {
        this.rafId = null;
        this.renderCharts();
      });
    });
  }

  private destroyAllCharts(): void {
    (['daily', 'status', 'monthly', 'guest'] as ChartSlot[]).forEach(slot => this.destroyChart(slot));
  }

  private renderCharts(): void {
    if (!this.analytics || this.loading) {
      if (!this.analytics) {
        this.destroyAllCharts();
      }
      return;
    }

    this.renderDailyChart(this.analytics);
    this.renderStatusChart(this.analytics);
    this.renderMonthlyChart(this.analytics);
    this.renderGuestHistogram(this.analytics);
  }

  private renderDailyChart(data: ReservationAnalytics): void {
    if (!this.hasDailyData || !this.dailyCanvas) {
      this.destroyChart('daily');
      return;
    }

    const points = data.dailyCounts;
    const config: ChartConfiguration<'bar'> = {
      type: 'bar',
      data: {
        labels: points.map(p => p.label),
        datasets: [
          {
            label: 'Reservations',
            data: points.map(p => p.count),
            backgroundColor: '#176b4b',
            hoverBackgroundColor: '#12543b',
            borderRadius: 6,
            borderSkipped: false,
            maxBarThickness: 38
          }
        ]
      },
      options: {
        ...this.cartesianOptions('Date', 'Reservations'),
        plugins: {
          legend: { display: false },
          tooltip: {
            ...this.tooltipStyle(),
            callbacks: {
              title: items => {
                const idx = items[0]?.dataIndex ?? 0;
                return points[idx]?.date ?? '';
              },
              label: item => this.formatBookingCount(item)
            }
          }
        }
      }
    };

    this.mountChart('daily', this.dailyCanvas.nativeElement, config);
  }

  private renderStatusChart(data: ReservationAnalytics): void {
    if (!this.hasStatusData || !this.statusCanvas) {
      this.destroyChart('status');
      return;
    }

    const items = data.statusDistribution;
    const config: ChartConfiguration<'pie'> = {
      type: 'pie',
      data: {
        labels: items.map(i => i.label),
        datasets: [
          {
            data: items.map(i => i.count),
            backgroundColor: items.map(i => STATUS_COLORS[i.status] ?? '#748078'),
            borderColor: '#ffffff',
            borderWidth: 2,
            hoverOffset: 6
          }
        ]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: {
            position: 'bottom',
            labels: {
              usePointStyle: true,
              pointStyle: 'circle',
              padding: 16,
              color: '#18231f',
              font: { family: "'DM Sans', sans-serif", size: 12, weight: 500 }
            }
          },
          tooltip: {
            ...this.tooltipStyle(),
            callbacks: {
              label: item => {
                const entry = items[item.dataIndex];
                if (!entry) {
                  return '';
                }
                return ` ${entry.label}: ${entry.count} (${entry.percentage.toFixed(1)}%)`;
              }
            }
          }
        }
      }
    };

    this.mountChart('status', this.statusCanvas.nativeElement, config);
  }

  private renderMonthlyChart(data: ReservationAnalytics): void {
    if (!this.hasMonthlyData || !this.monthlyCanvas) {
      this.destroyChart('monthly');
      return;
    }

    const points = data.monthlyTrends;
    const config: ChartConfiguration<'line'> = {
      type: 'line',
      data: {
        labels: points.map(p => p.label),
        datasets: [
          {
            label: 'Monthly reservations',
            data: points.map(p => p.count),
            borderColor: '#176b4b',
            backgroundColor: 'rgba(23, 107, 75, 0.12)',
            fill: true,
            tension: 0.32,
            borderWidth: 2.5,
            pointRadius: 5,
            pointHoverRadius: 7,
            pointBackgroundColor: '#176b4b',
            pointBorderColor: '#ffffff',
            pointBorderWidth: 2
          }
        ]
      },
      options: {
        ...this.cartesianOptions('Month', 'Reservations'),
        plugins: {
          legend: { display: false },
          tooltip: {
            ...this.tooltipStyle(),
            callbacks: {
              label: item => this.formatBookingCount(item)
            }
          }
        }
      }
    };

    this.mountChart('monthly', this.monthlyCanvas.nativeElement, config);
  }

  private renderGuestHistogram(data: ReservationAnalytics): void {
    if (!this.hasGuestData || !this.guestCanvas) {
      this.destroyChart('guest');
      return;
    }

    const buckets = data.guestCountDistribution;
    const config: ChartConfiguration<'bar'> = {
      type: 'bar',
      data: {
        labels: buckets.map(b => b.label),
        datasets: [
          {
            label: 'Reservations',
            data: buckets.map(b => b.count),
            backgroundColor: 'rgba(23, 107, 75, 0.86)',
            hoverBackgroundColor: '#12543b',
            borderColor: '#ffffff',
            borderWidth: 1.5,
            borderRadius: 2,
            barPercentage: 1.0,
            categoryPercentage: 1.0
          }
        ]
      },
      options: {
        ...this.cartesianOptions('Party size (guests)', 'Reservations', true),
        plugins: {
          legend: { display: false },
          tooltip: {
            ...this.tooltipStyle(),
            callbacks: {
              label: item => this.formatBookingCount(item)
            }
          }
        }
      }
    };

    this.mountChart('guest', this.guestCanvas.nativeElement, config);
  }

  private cartesianOptions(
    xTitle: string,
    yTitle: string,
    showAxisTitles = false
  ): ChartOptions<'bar'> & ChartOptions<'line'> {
    return {
      responsive: true,
      maintainAspectRatio: false,
      interaction: {
        mode: 'index',
        intersect: false
      },
      scales: {
        x: {
          grid: { display: false },
          border: { color: '#e8ede9' },
          ticks: {
            color: '#748078',
            maxRotation: 0,
            autoSkip: true,
            maxTicksLimit: 10,
            font: { family: "'DM Sans', sans-serif", size: 11 }
          },
          title: {
            display: showAxisTitles,
            text: xTitle,
            color: '#748078',
            font: { family: "'DM Sans', sans-serif", size: 11, weight: 600 }
          }
        },
        y: {
          beginAtZero: true,
          border: { display: false },
          grid: { color: '#edf1ee' },
          ticks: {
            color: '#748078',
            precision: 0,
            font: { family: "'DM Sans', sans-serif", size: 11 }
          },
          title: {
            display: showAxisTitles,
            text: yTitle,
            color: '#748078',
            font: { family: "'DM Sans', sans-serif", size: 11, weight: 600 }
          }
        }
      }
    };
  }

  private tooltipStyle() {
    return {
      backgroundColor: '#122b22',
      titleColor: '#ffffff',
      bodyColor: '#eaf3ed',
      borderColor: '#244b39',
      borderWidth: 1,
      padding: 10,
      cornerRadius: 8,
      displayColors: true
    };
  }

  private formatBookingCount(item: TooltipItem<'bar'> | TooltipItem<'line'>): string {
    const value = Number(item.parsed.y ?? 0);
    return ` ${value} reservation${value === 1 ? '' : 's'}`;
  }

  private mountChart<T extends 'bar' | 'pie' | 'line'>(
    slot: ChartSlot,
    canvas: HTMLCanvasElement,
    config: ChartConfiguration<T>
  ): void {
    this.destroyChart(slot);
    try {
      this.charts[slot] = new Chart(canvas, config);
    } catch (error) {
      console.error(`Failed to render ${slot} chart:`, error);
    }
  }

  private destroyChart(slot: ChartSlot): void {
    const existing = this.charts[slot];
    if (existing) {
      existing.destroy();
      delete this.charts[slot];
    }
  }
}
