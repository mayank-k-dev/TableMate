import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  MenuCategory,
  MenuItem,
  DiningTable,
  Customer,
  Reservation,
  DashboardSummary,
  ReservationAnalytics
} from '../models/models';
@Injectable({providedIn:'root'}) export class ApiService {
 private http=inject(HttpClient); private base=environment.apiBaseUrl;
 list<T>(path:string):Observable<T[]>{return this.http.get<T[]>(`${this.base}/${path}`)}
 get<T>(path:string,id:number):Observable<T>{return this.http.get<T>(`${this.base}/${path}/${id}`)}
 create<T>(path:string,value:unknown):Observable<T>{return this.http.post<T>(`${this.base}/${path}`,value)}
 update<T>(path:string,id:number,value:unknown):Observable<T>{return this.http.put<T>(`${this.base}/${path}/${id}`,value)}
 remove(path:string,id:number):Observable<void>{return this.http.delete<void>(`${this.base}/${path}/${id}`)}
 categories(){return this.list<MenuCategory>('menu-categories')} items(){return this.list<MenuItem>('menu-items')} tables(){return this.list<DiningTable>('dining-tables')} customers(){return this.list<Customer>('customers')} reservations(){return this.list<Reservation>('reservations')}
 availability(date:string,startTime:string,endTime:string,guestCount:number){const params=new HttpParams().set('date',date).set('startTime',startTime).set('endTime',endTime).set('guestCount',guestCount);return this.http.get<DiningTable[]>(`${this.base}/reservations/availability`,{params})}
 createReservation(value:Reservation){return this.http.post<Reservation>(`${this.base}/reservations`,value)}
 changeReservationStatus(id:number,status:string){return this.http.patch<Reservation>(`${this.base}/reservations/${id}/status`,null,{params:{status}})}
 summary():Observable<DashboardSummary>{return this.http.get<DashboardSummary>(`${this.base}/dashboard/summary`)}
 analytics(range='ALL',startDate?:string,endDate?:string):Observable<ReservationAnalytics>{
  let params=new HttpParams().set('range',range);
  if(startDate&&endDate){params=params.set('startDate',startDate).set('endDate',endDate)}
  return this.http.get<ReservationAnalytics>(`${this.base}/dashboard/analytics`,{params});
 }
}
