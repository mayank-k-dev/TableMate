export interface MenuCategory {categoryId?:number;categoryName:string;description?:string;active?:boolean}
export interface MenuItem {itemId?:number;itemCode:string;itemName:string;category:{categoryId:number};price:number;dietaryLabel?:string;availabilityStatus?:boolean}
export interface DiningTable {tableId?:number;tableNumber:string;seatingCapacity:number;sectionName?:string;tableStatus:string}
export interface Customer {customerId?:number;customerName:string;phone:string;email?:string;notes?:string}
export interface Reservation {reservationId?:number;reservationCode?:string;customer:{customerId:number};diningTable:{tableId:number};reservationDate:string;startTime:string;endTime:string;guestCount:number;status:string;specialRequest?:string}

export interface DashboardSummary {
  todayReservations: number;
  totalTables: number;
  activeTables: number;
  totalCustomers: number;
  totalMenuItems: number;
}

export interface AnalyticsSummary {
  totalReservations: number;
  totalGuests: number;
  averagePartySize: number;
  activeReservations: number;
  completionRate: number;
  cancellationRate: number;
}

export interface DailyReservationPoint {
  date: string;
  label: string;
  count: number;
}

export interface StatusDistributionItem {
  status: string;
  label: string;
  count: number;
  percentage: number;
}

export interface MonthlyTrendPoint {
  month: string;
  label: string;
  count: number;
}

export interface GuestCountBucket {
  bucket: string;
  label: string;
  count: number;
}

export interface ReservationAnalytics {
  range: string;
  startDate: string | null;
  endDate: string | null;
  summary: AnalyticsSummary;
  dailyCounts: DailyReservationPoint[];
  statusDistribution: StatusDistributionItem[];
  monthlyTrends: MonthlyTrendPoint[];
  guestCountDistribution: GuestCountBucket[];
}
