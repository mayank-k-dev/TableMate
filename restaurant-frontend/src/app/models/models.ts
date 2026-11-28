export interface MenuCategory {categoryId?:number;categoryName:string;description?:string;active?:boolean}
export interface MenuItem {itemId?:number;itemCode:string;itemName:string;category:{categoryId:number};price:number;dietaryLabel?:string;availabilityStatus?:boolean}
export interface DiningTable {tableId?:number;tableNumber:string;seatingCapacity:number;sectionName?:string;tableStatus:string}
export interface Customer {customerId?:number;customerName:string;phone:string;email?:string;notes?:string}
export interface Reservation {reservationId?:number;reservationCode?:string;customer:{customerId:number};diningTable:{tableId:number};reservationDate:string;startTime:string;endTime:string;guestCount:number;status:string;specialRequest?:string}
