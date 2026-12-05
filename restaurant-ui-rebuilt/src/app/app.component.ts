import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { ApiService } from './core/api.service';
import {
  Customer, DashboardSummary, DiningTable, MenuCategory, MenuItem,
  MenuItemRequest, Reservation, ReservationRequest, ReservationStatus
} from './core/models';

type Section = 'dashboard' | 'reservations' | 'customers' | 'tables' | 'categories' | 'menu';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <header class="header">
      <h1>Restaurant Management</h1>
      <nav>
        <button (click)="go('dashboard')">Home</button>
        <button (click)="go('reservations')">Reservations</button>
        <button (click)="go('customers')">Customers</button>
        <button (click)="go('tables')">Tables</button>
        <button (click)="go('categories')">Categories</button>
        <button (click)="go('menu')">Menu</button>
      </nav>
    </header>

    <main class="page">
      <div class="page-heading">
        <h2>{{ pageTitle }}</h2>
        <button type="button" (click)="reload()">Refresh</button>
      </div>

      @if (message) { <p class="success">{{ message }}</p> }
      @if (error) { <p class="error">{{ error }}</p> }
      @if (loading) { <p>Loading...</p> }

      @if (section === 'dashboard') {
        @if (summary; as s) {
          <p>Reservations today: <strong>{{ s.totalReservationsToday }}</strong></p>
          <p>Tables occupied: <strong>{{ s.occupiedTablesNow }} / {{ s.activeTables }}</strong></p>
          <p>Total customers: <strong>{{ s.totalCustomers }}</strong></p>
          <p>Menu items: <strong>{{ s.totalMenuItems }}</strong></p>
        }
        <h3>Today's reservations</h3>
        <table>
          <thead><tr><th>Code</th><th>Customer</th><th>Table</th><th>Time</th><th>Guests</th><th>Status</th></tr></thead>
          <tbody>
            @for (r of todayReservations; track r.reservationId) {
              <tr><td>{{ r.reservationCode }}</td><td>{{ r.customer.customerName }}</td><td>{{ r.diningTable.tableNumber }}</td><td>{{ time(r.startTime) }} - {{ time(r.endTime) }}</td><td>{{ r.guestCount }}</td><td>{{ pretty(r.status) }}</td></tr>
            } @empty { <tr><td colspan="6">No reservations today.</td></tr> }
          </tbody>
        </table>
      }

      @if (section === 'reservations') {
        <button (click)="openReservation()">Add reservation</button>
        <button (click)="exportReservations()">Export Reservations</button>
        @if (showReservationForm) {
          <form class="edit-form" (ngSubmit)="saveReservation()">
            <label>Customer<select required name="customerId" [(ngModel)]="reservationForm.customerId"><option [ngValue]="0">Select customer</option>@for (c of customers; track c.customerId) { <option [ngValue]="c.customerId">{{ c.customerName }} ({{ c.phone }})</option> }</select></label>
            <label>Table<select required name="tableId" [(ngModel)]="reservationForm.tableId"><option [ngValue]="0">Select table</option>@for (t of tables; track t.tableId) { @if (t.tableStatus === 'ACTIVE') { <option [ngValue]="t.tableId">{{ t.tableNumber }} ({{ t.seatingCapacity }} seats)</option> } }</select></label>
            <label>Date<input required type="date" name="reservationDate" [min]="today" [(ngModel)]="reservationForm.reservationDate"></label>
            <label>Guests<input required type="number" min="1" name="guestCount" [(ngModel)]="reservationForm.guestCount"></label>
            <label>Start time<input required type="time" name="startTime" [(ngModel)]="reservationForm.startTime"></label>
            <label>End time<input required type="time" name="endTime" [(ngModel)]="reservationForm.endTime"></label>
            <label>Special request<input name="specialRequest" [(ngModel)]="reservationForm.specialRequest"></label>
            <div class="form-buttons"><button type="button" (click)="checkAvailability()">Check availability</button><span>{{ availabilityText }}</span><button type="button" (click)="closeForms()">Cancel</button><button [disabled]="saving">Save</button></div>
            @if (availableTables.length) { <p>Available tables: @for (t of availableTables; track t.tableId) { {{ t.tableNumber }}; }</p> }
          </form>
        }
        <div class="filters"><input placeholder="Search code or customer" [(ngModel)]="reservationSearch"><input type="date" [(ngModel)]="reservationDateFilter"><select [(ngModel)]="reservationStatusFilter"><option value="">All statuses</option>@for (s of reservationStatuses; track s) { <option [value]="s">{{ pretty(s) }}</option> }</select></div>
        <table><thead><tr><th>Code</th><th>Customer</th><th>Table</th><th>Date</th><th>Time</th><th>Guests</th><th>Status</th><th>Actions</th></tr></thead><tbody>
          @for (r of filteredReservations; track r.reservationId) {
            <tr><td>{{ r.reservationCode }}</td><td>{{ r.customer.customerName }}</td><td>{{ r.diningTable.tableNumber }}</td><td>{{ r.reservationDate }}</td><td>{{ time(r.startTime) }} - {{ time(r.endTime) }}</td><td>{{ r.guestCount }}</td><td>{{ pretty(r.status) }}</td><td>
              @if (r.status === 'BOOKED') { <button (click)="reservationAction(r, 'check-in')">Check in</button><button (click)="editReservation(r)">Edit</button><button (click)="reservationAction(r, 'cancel')">Cancel</button> }
              @if (r.status === 'CHECKED_IN') { <button (click)="reservationAction(r, 'complete')">Complete</button><button (click)="reservationAction(r, 'cancel')">Cancel</button> }
              @if (r.status === 'BOOKED' || r.status === 'CANCELLED') { <button (click)="deleteReservation(r)">Delete</button> }
            </td></tr>
          } @empty { <tr><td colspan="8">No reservations found.</td></tr> }
        </tbody></table>
      }

      @if (section === 'customers') {
        <button (click)="openCustomer()">Add customer</button>
        @if (showCustomerForm) {
          <form class="edit-form" (ngSubmit)="saveCustomer()">
            <label>Name<input required name="customerName" [(ngModel)]="customerForm.customerName"></label>
            <label>Phone<input required pattern="[0-9]{10}" maxlength="10" name="phone" [(ngModel)]="customerForm.phone"></label>
            <label>Email<input type="email" name="email" [(ngModel)]="customerForm.email"></label>
            <label>Notes<input name="notes" [(ngModel)]="customerForm.notes"></label>
            <button type="button" (click)="closeForms()">Cancel</button><button [disabled]="saving">Save customer</button>
          </form>
        }
        <input class="search" placeholder="Search customers" [(ngModel)]="customerSearch">
        <table><thead><tr><th>Name</th><th>Phone</th><th>Email</th><th>Notes</th><th>Actions</th></tr></thead><tbody>
          @for (c of filteredCustomers; track c.customerId) { <tr><td>{{ c.customerName }}</td><td>{{ c.phone }}</td><td>{{ c.email || '-' }}</td><td>{{ c.notes || '-' }}</td><td><button (click)="editCustomer(c)">Edit</button><button (click)="deleteCustomer(c)">Delete</button></td></tr> } @empty { <tr><td colspan="5">No customers found.</td></tr> }
        </tbody></table>
      }

      @if (section === 'tables') {
        <button (click)="openTable()">Add table</button>
        @if (showTableForm) {
          <form class="edit-form" (ngSubmit)="saveTable()">
            <label>Table number<input required name="tableNumber" [(ngModel)]="tableForm.tableNumber"></label>
            <label>Capacity<input required type="number" min="1" name="seatingCapacity" [(ngModel)]="tableForm.seatingCapacity"></label>
            <label>Section<input name="sectionName" [(ngModel)]="tableForm.sectionName"></label>
            <label>Status<select name="tableStatus" [(ngModel)]="tableForm.tableStatus"><option value="ACTIVE">Active</option><option value="INACTIVE">Inactive</option></select></label>
            <button type="button" (click)="closeForms()">Cancel</button><button [disabled]="saving">Save table</button>
          </form>
        }
        <select [(ngModel)]="tableStatusFilter"><option value="">All tables</option><option value="ACTIVE">Active</option><option value="INACTIVE">Inactive</option></select>
        <table><thead><tr><th>Table</th><th>Section</th><th>Capacity</th><th>Status</th><th>Actions</th></tr></thead><tbody>
          @for (t of filteredTables; track t.tableId) { <tr><td>{{ t.tableNumber }}</td><td>{{ t.sectionName || '-' }}</td><td>{{ t.seatingCapacity }}</td><td>{{ pretty(t.tableStatus) }}</td><td><button (click)="editTable(t)">Edit</button><button (click)="deleteTable(t)">Delete / deactivate</button></td></tr> } @empty { <tr><td colspan="5">No tables found.</td></tr> }
        </tbody></table>
      }

      @if (section === 'categories') {
        <button (click)="openCategory()">Add category</button>
        @if (showCategoryForm) {
          <form class="edit-form" (ngSubmit)="saveCategory()">
            <label>Name<input required name="categoryName" [(ngModel)]="categoryForm.categoryName"></label>
            <label>Description<input name="description" [(ngModel)]="categoryForm.description"></label>
            <label><input type="checkbox" name="active" [(ngModel)]="categoryForm.active"> Active</label>
            <button type="button" (click)="closeForms()">Cancel</button><button [disabled]="saving">Save category</button>
          </form>
        }
        <table><thead><tr><th>Category</th><th>Description</th><th>Status</th><th>Actions</th></tr></thead><tbody>
          @for (c of categories; track c.categoryId) { <tr><td>{{ c.categoryName }}</td><td>{{ c.description || '-' }}</td><td>{{ c.active ? 'Active' : 'Inactive' }}</td><td><button (click)="editCategory(c)">Edit</button><button (click)="deleteCategory(c)">Delete</button></td></tr> } @empty { <tr><td colspan="4">No categories found.</td></tr> }
        </tbody></table>
      }

      @if (section === 'menu') {
        <button (click)="openMenuItem()">Add menu item</button>
        @if (showMenuForm) {
          <form class="edit-form" (ngSubmit)="saveMenuItem()">
            <label>Item code<input required name="itemCode" [(ngModel)]="menuForm.itemCode"></label>
            <label>Item name<input required name="itemName" [(ngModel)]="menuForm.itemName"></label>
            <label>Category<select required name="categoryId" [(ngModel)]="menuForm.categoryId"><option [ngValue]="0">Select category</option>@for (c of categories; track c.categoryId) { @if (c.active) { <option [ngValue]="c.categoryId">{{ c.categoryName }}</option> } }</select></label>
            <label>Price<input required type="number" min="0.01" step="0.01" name="price" [(ngModel)]="menuForm.price"></label>
            <label>Dietary label<input name="dietaryLabel" [(ngModel)]="menuForm.dietaryLabel"></label>
            <label>Availability<select name="availabilityStatus" [(ngModel)]="menuForm.availabilityStatus"><option value="AVAILABLE">Available</option><option value="UNAVAILABLE">Unavailable</option></select></label>
            <button type="button" (click)="closeForms()">Cancel</button><button [disabled]="saving">Save item</button>
          </form>
        }
        <div class="filters"><input placeholder="Search menu" [(ngModel)]="menuSearch"><select [(ngModel)]="menuCategoryFilter"><option [ngValue]="0">All categories</option>@for (c of categories; track c.categoryId) { <option [ngValue]="c.categoryId">{{ c.categoryName }}</option> }</select></div>
        <table><thead><tr><th>Item</th><th>Code</th><th>Category</th><th>Price</th><th>Dietary</th><th>Availability</th><th>Actions</th></tr></thead><tbody>
          @for (m of filteredMenuItems; track m.menuItemId) { <tr><td>{{ m.itemName }}</td><td>{{ m.itemCode }}</td><td>{{ m.category.categoryName }}</td><td>₹{{ m.price | number:'1.2-2' }}</td><td>{{ m.dietaryLabel || '-' }}</td><td>{{ pretty(m.availabilityStatus) }}</td><td><button (click)="editMenuItem(m)">Edit</button><button (click)="deleteMenuItem(m)">Delete</button></td></tr> } @empty { <tr><td colspan="7">No menu items found.</td></tr> }
        </tbody></table>
      }
    </main>
  `
})
export class AppComponent implements OnInit {
  private readonly api = inject(ApiService);
  section: Section = 'dashboard';
  loading = false;
  saving = false;
  error = '';
  message = '';
  today = this.localToday();
  summary: DashboardSummary | null = null;

  customers: Customer[] = [];
  tables: DiningTable[] = [];
  reservations: Reservation[] = [];
  categories: MenuCategory[] = [];
  menuItems: MenuItem[] = [];

  reservationStatuses: ReservationStatus[] = ['BOOKED', 'CHECKED_IN', 'CANCELLED', 'COMPLETED'];
  reservationSearch = '';
  reservationDateFilter = '';
  reservationStatusFilter = '';
  customerSearch = '';
  tableStatusFilter = '';
  menuSearch = '';
  menuCategoryFilter = 0;
  availableTables: DiningTable[] = [];
  availabilityText = '';

  showReservationForm = false;
  showCustomerForm = false;
  showTableForm = false;
  showCategoryForm = false;
  showMenuForm = false;
  editingReservationId: number | null = null;
  editingCustomerId: number | null = null;
  editingTableId: number | null = null;
  editingCategoryId: number | null = null;
  editingMenuItemId: number | null = null;

  reservationForm = this.emptyReservationForm();
  customerForm = this.emptyCustomerForm();
  tableForm = this.emptyTableForm();
  categoryForm = this.emptyCategoryForm();
  menuForm = this.emptyMenuForm();

  get pageTitle(): string {
    const titles: Record<Section, string> = { dashboard: 'Overview', reservations: 'Reservations', customers: 'Customers', tables: 'Dining tables', categories: 'Menu categories', menu: 'Menu items' };
    return titles[this.section];
  }
  get todayReservations(): Reservation[] { return this.reservations.filter(r => r.reservationDate === this.today).sort((a, b) => a.startTime.localeCompare(b.startTime)); }
  get filteredReservations(): Reservation[] {
    const q = this.reservationSearch.trim().toLowerCase();
    return this.reservations.filter(r => (!q || `${r.reservationCode} ${r.customer?.customerName ?? ''} ${r.customer?.phone ?? ''}`.toLowerCase().includes(q)) && (!this.reservationDateFilter || r.reservationDate === this.reservationDateFilter) && (!this.reservationStatusFilter || r.status === this.reservationStatusFilter)).sort((a, b) => b.reservationDate.localeCompare(a.reservationDate) || a.startTime.localeCompare(b.startTime));
  }
  get filteredCustomers(): Customer[] { const q = this.customerSearch.toLowerCase().trim(); return this.customers.filter(c => !q || `${c.customerName} ${c.phone}`.toLowerCase().includes(q)); }
  get filteredTables(): DiningTable[] { return this.tables.filter(t => !this.tableStatusFilter || t.tableStatus === this.tableStatusFilter); }
  get filteredMenuItems(): MenuItem[] { const q = this.menuSearch.toLowerCase().trim(); return this.menuItems.filter(m => (!q || `${m.itemName} ${m.itemCode} ${m.category?.categoryName ?? ''}`.toLowerCase().includes(q)) && (!this.menuCategoryFilter || m.category?.categoryId === this.menuCategoryFilter)); }

  ngOnInit(): void { this.reload(); }
  go(section: Section): void { this.section = section; this.closeForms(); this.error = ''; this.message = ''; }
  reload(): void {
    this.loading = true; this.error = '';
    this.api.get<DashboardSummary>('dashboard/summary').subscribe({ next: x => this.summary = x, error: e => this.setError(e) });
    this.api.get<Reservation[]>('reservations').subscribe({ next: x => this.reservations = x ?? [], error: e => this.setError(e) });
    this.api.get<Customer[]>('customers').subscribe({ next: x => this.customers = x ?? [], error: e => this.setError(e) });
    this.api.get<DiningTable[]>('dining-tables').subscribe({ next: x => this.tables = x ?? [], error: e => this.setError(e) });
    this.api.get<MenuCategory[]>('menu-categories').subscribe({ next: x => this.categories = x ?? [], error: e => this.setError(e) });
    this.api.get<MenuItem[]>('menu-items').subscribe({ next: x => { this.menuItems = x ?? []; this.loading = false; }, error: e => { this.loading = false; this.setError(e); } });
  }

  exportReservations(): void {
  if (this.reservations.length === 0) {
    alert('No reservations to export!');
    return;
  }

  const headers = [
    'Reservation Code',
    'Customer',
    'Table',
    'Date',
    'Start Time',
    'End Time',
    'Guests',
    'Status'
  ];

  const rows = this.reservations.map(r => [
    r.reservationCode,
    r.customer.customerName,
    r.diningTable.tableNumber,
    r.reservationDate,
    r.startTime,
    r.endTime,
    r.guestCount,
    r.status
  ]);

  const csv = [headers, ...rows]
    .map(row =>
      row.map(value =>
        `"${String(value ?? '').replace(/"/g, '""')}"`
      ).join(',')
    )
    .join('\n');

  const blob = new Blob(['\uFEFF' + csv], {
    type: 'text/csv;charset=utf-8;'
  });

  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');

  link.href = url;
  link.download = 'reservations.csv';
  link.click();

  URL.revokeObjectURL(url);
}

  openReservation(): void { this.closeForms(); this.editingReservationId = null; this.reservationForm = this.emptyReservationForm(); this.showReservationForm = true; }
  editReservation(r: Reservation): void { this.closeForms(); this.editingReservationId = r.reservationId; this.reservationForm = { customerId: r.customer.customerId, tableId: r.diningTable.tableId, reservationDate: r.reservationDate, startTime: r.startTime.slice(0, 5), endTime: r.endTime.slice(0, 5), guestCount: r.guestCount, specialRequest: r.specialRequest ?? '' }; this.showReservationForm = true; }
  saveReservation(): void {
    const f = this.reservationForm;
    if (!f.customerId || !f.tableId || !f.reservationDate || !f.startTime || !f.endTime || f.endTime <= f.startTime || f.guestCount < 1) { this.error = 'Please complete the required fields. End time must be after start time.'; return; }
    const body: ReservationRequest = { customerId: Number(f.customerId), tableId: Number(f.tableId), reservationDate: f.reservationDate, startTime: f.startTime, endTime: f.endTime, guestCount: Number(f.guestCount), specialRequest: f.specialRequest.trim() || null };
    this.saving = true; this.error = '';
    const request = this.editingReservationId ? this.api.put<Reservation>(`reservations/${this.editingReservationId}`, body) : this.api.post<Reservation>('reservations', body);
    request.subscribe({ next: r => { this.saving = false; this.closeForms(); this.message = `Reservation ${r.reservationCode} saved.`; this.reload(); }, error: e => { this.saving = false; this.setError(e); } });
  }
  checkAvailability(): void {
    const f = this.reservationForm;
    if (!f.reservationDate || !f.startTime || !f.endTime || f.endTime <= f.startTime || f.guestCount < 1) { this.availabilityText = 'Enter a valid date, time range, and guest count first.'; return; }
    this.availabilityText = 'Checking…'; this.availableTables = [];
    this.api.get<DiningTable[]>('reservations/availability', { date: f.reservationDate, startTime: f.startTime, endTime: f.endTime, guests: f.guestCount }).subscribe({ next: x => { this.availableTables = x ?? []; this.availabilityText = this.availableTables.length ? `${this.availableTables.length} table(s) available.` : 'No tables available for this time.'; }, error: e => { this.availabilityText = ''; this.setError(e); } });
  }
  reservationAction(r: Reservation, action: 'check-in' | 'cancel' | 'complete'): void {
    const labels = { 'check-in': 'check in', cancel: 'cancel', complete: 'complete' };
    if (!confirm(`Are you sure you want to ${labels[action]} ${r.reservationCode}?`)) return;
    this.api.putEmpty<Reservation>(`reservations/${r.reservationId}/${action}`).subscribe({ next: () => { this.message = `${r.reservationCode} updated.`; this.reload(); }, error: e => this.setError(e) });
  }
  deleteReservation(r: Reservation): void { if (!confirm(`Delete reservation ${r.reservationCode}?`)) return; this.api.delete<void>(`reservations/${r.reservationId}`).subscribe({ next: () => { this.message = 'Reservation deleted.'; this.reload(); }, error: e => this.setError(e) }); }

  openCustomer(): void { this.closeForms(); this.editingCustomerId = null; this.customerForm = this.emptyCustomerForm(); this.showCustomerForm = true; }
  editCustomer(c: Customer): void { this.closeForms(); this.editingCustomerId = c.customerId; this.customerForm = { customerName: c.customerName, phone: c.phone, email: c.email ?? '', notes: c.notes ?? '' }; this.showCustomerForm = true; }
  saveCustomer(): void { const body = { ...this.customerForm, email: this.customerForm.email.trim() || null, notes: this.customerForm.notes.trim() || null }; this.saveEntity('customers', this.editingCustomerId, body, 'Customer'); }
  deleteCustomer(c: Customer): void { if (!confirm(`Delete customer ${c.customerName}? Customers with reservation history cannot be deleted.`)) return; this.deleteEntity(`customers/${c.customerId}`, 'Customer deleted.'); }

  openTable(): void { this.closeForms(); this.editingTableId = null; this.tableForm = this.emptyTableForm(); this.showTableForm = true; }
  editTable(t: DiningTable): void { this.closeForms(); this.editingTableId = t.tableId; this.tableForm = { tableNumber: t.tableNumber, seatingCapacity: t.seatingCapacity, sectionName: t.sectionName ?? '', tableStatus: t.tableStatus }; this.showTableForm = true; }
  saveTable(): void { const body = { ...this.tableForm, seatingCapacity: Number(this.tableForm.seatingCapacity), sectionName: this.tableForm.sectionName.trim() || null }; this.saveEntity('dining-tables', this.editingTableId, body, 'Table'); }
  deleteTable(t: DiningTable): void { if (!confirm(`Delete or deactivate table ${t.tableNumber}? Tables with reservation history are deactivated by the backend.`)) return; this.api.delete<{ action: string; message: string }>(`dining-tables/${t.tableId}`).subscribe({ next: x => { this.message = x.message; this.reload(); }, error: e => this.setError(e) }); }

  openCategory(): void { this.closeForms(); this.editingCategoryId = null; this.categoryForm = this.emptyCategoryForm(); this.showCategoryForm = true; }
  editCategory(c: MenuCategory): void { this.closeForms(); this.editingCategoryId = c.categoryId; this.categoryForm = { categoryName: c.categoryName, description: c.description ?? '', active: c.active }; this.showCategoryForm = true; }
  saveCategory(): void { const body = { ...this.categoryForm, description: this.categoryForm.description.trim() || null }; this.saveEntity('menu-categories', this.editingCategoryId, body, 'Category'); }
  deleteCategory(c: MenuCategory): void { if (!confirm(`Delete category ${c.categoryName}? Categories containing menu items cannot be deleted; deactivate them instead.`)) return; this.deleteEntity(`menu-categories/${c.categoryId}`, 'Category deleted.'); }

  openMenuItem(): void { this.closeForms(); this.editingMenuItemId = null; this.menuForm = this.emptyMenuForm(); this.showMenuForm = true; }
  editMenuItem(m: MenuItem): void { this.closeForms(); this.editingMenuItemId = m.menuItemId; this.menuForm = { itemCode: m.itemCode, itemName: m.itemName, categoryId: m.category.categoryId, price: m.price, dietaryLabel: m.dietaryLabel ?? '', availabilityStatus: m.availabilityStatus }; this.showMenuForm = true; }
  saveMenuItem(): void { const body: MenuItemRequest = { ...this.menuForm, categoryId: Number(this.menuForm.categoryId), price: Number(this.menuForm.price), dietaryLabel: this.menuForm.dietaryLabel.trim() || null }; this.saveEntity('menu-items', this.editingMenuItemId, body, 'Menu item'); }
  deleteMenuItem(m: MenuItem): void { if (!confirm(`Delete menu item ${m.itemName}?`)) return; this.deleteEntity(`menu-items/${m.menuItemId}`, 'Menu item deleted.'); }

  closeForms(): void { this.showReservationForm = this.showCustomerForm = this.showTableForm = this.showCategoryForm = this.showMenuForm = false; this.availabilityText = ''; this.availableTables = []; }
  private saveEntity<T>(path: string, id: number | null, body: unknown, label: string): void {
    this.saving = true; this.error = '';
    const request = id ? this.api.put<T>(`${path}/${id}`, body) : this.api.post<T>(path, body);
    request.subscribe({ next: () => { this.saving = false; this.closeForms(); this.message = `${label} saved.`; this.reload(); }, error: e => { this.saving = false; this.setError(e); } });
  }
  private deleteEntity(path: string, success: string): void { this.api.delete<void>(path).subscribe({ next: () => { this.message = success; this.reload(); }, error: e => this.setError(e) }); }
  private setError(e: unknown): void {
    if (e instanceof HttpErrorResponse) {
      const payload: unknown = e.error;
      if (typeof payload === 'string' && payload.trim()) this.error = payload;
      else if (payload && typeof payload === 'object') {
        const obj = payload as { message?: string; error?: string; errors?: Record<string, string> };
        this.error = obj.message || obj.error || (obj.errors ? Object.values(obj.errors).join(' · ') : '') || `Request failed (${e.status}).`;
      } else this.error = e.status === 0 ? 'Cannot reach the backend. Make sure Spring Boot is running on port 8080.' : `Request failed (${e.status}).`;
    } else this.error = 'Something went wrong. Please try again.';
    this.loading = false;
  }
  private localToday(): string { const d = new Date(); return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`; }
  time(value: string): string { return value?.slice(0, 5) ?? ''; }
  pretty(value: string): string { return value.replaceAll('_', ' ').toLowerCase().replace(/\b\w/g, x => x.toUpperCase()); }
  statusClass(status: string): string { return status === 'BOOKED' || status === 'AVAILABLE' || status === 'ACTIVE' ? 'status status-blue' : status === 'CHECKED_IN' ? 'status status-green' : status === 'CANCELLED' || status === 'UNAVAILABLE' || status === 'INACTIVE' ? 'status status-gray' : 'status status-purple'; }

  private emptyReservationForm() { return { customerId: 0, tableId: 0, reservationDate: this.today, startTime: '19:00', endTime: '20:00', guestCount: 2, specialRequest: '' }; }
  private emptyCustomerForm() { return { customerName: '', phone: '', email: '', notes: '' }; }
  private emptyTableForm() { return { tableNumber: '', seatingCapacity: 2, sectionName: '', tableStatus: 'ACTIVE' as 'ACTIVE' | 'INACTIVE' }; }
  private emptyCategoryForm() { return { categoryName: '', description: '', active: true }; }
  private emptyMenuForm() { return { itemCode: '', itemName: '', categoryId: 0, price: 0, dietaryLabel: '', availabilityStatus: 'AVAILABLE' as 'AVAILABLE' | 'UNAVAILABLE' }; }
}

