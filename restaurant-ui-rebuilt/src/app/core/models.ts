export type ReservationStatus = 'BOOKED' | 'CHECKED_IN' | 'CANCELLED' | 'COMPLETED';
export type TableStatus = 'ACTIVE' | 'INACTIVE';
export type AvailabilityStatus = 'AVAILABLE' | 'UNAVAILABLE';

export interface Customer {
  customerId: number;
  customerName: string;
  phone: string;
  email: string | null;
  notes: string | null;
}

export interface DiningTable {
  tableId: number;
  tableNumber: string;
  seatingCapacity: number;
  sectionName: string | null;
  tableStatus: TableStatus;
}

export interface Reservation {
  reservationId: number;
  reservationCode: string;
  customer: Customer;
  diningTable: DiningTable;
  reservationDate: string;
  startTime: string;
  endTime: string;
  guestCount: number;
  status: ReservationStatus;
  specialRequest: string | null;
}

export interface MenuCategory {
  categoryId: number;
  categoryName: string;
  description: string | null;
  active: boolean;
}

export interface MenuItem {
  menuItemId: number;
  itemCode: string;
  itemName: string;
  category: MenuCategory;
  price: number;
  dietaryLabel: string | null;
  availabilityStatus: AvailabilityStatus;
}

export interface DashboardSummary {
  date: string;
  totalTables: number;
  activeTables: number;
  totalReservationsToday: number;
  bookedToday: number;
  checkedInToday: number;
  cancelledToday: number;
  occupiedTablesNow: number;
  totalCustomers: number;
  totalMenuItems: number;
  unavailableMenuItems: number;
}

export interface ReservationRequest {
  customerId: number;
  tableId: number;
  reservationDate: string;
  startTime: string;
  endTime: string;
  guestCount: number;
  status?: ReservationStatus;
  specialRequest: string | null;
}

export interface MenuItemRequest {
  itemCode: string;
  itemName: string;
  categoryId: number;
  price: number;
  dietaryLabel: string | null;
  availabilityStatus: AvailabilityStatus;
}
