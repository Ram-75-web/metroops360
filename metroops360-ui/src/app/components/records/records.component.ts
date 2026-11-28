import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { MetroRecordService } from '../../services/metro-record.service';
import { StationService } from '../../services/station.service';
import { MetroRecordResponse, PagedResponse } from '../../models/metro-record.model';
import { StationResponse } from '../../models/station.model';
import { User } from '../../models/auth.model';

@Component({
  selector: 'app-records',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './records.component.html',
  styleUrls: ['./records.component.css']
})
export class RecordsComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  public readonly authService = inject(AuthService);
  private readonly recordService = inject(MetroRecordService);
  private readonly stationService = inject(StationService);

  currentUser: User | null = null;
  stations: StationResponse[] = [];
  records: MetroRecordResponse[] = [];

  // Pagination & Search State
  searchTerm = '';
  selectedStationFilter = '';
  currentPage = 0;
  pageSize = 10;
  sortBy = 'id';
  sortDir = 'asc';
  totalElements = 0;
  totalPages = 0;
  isLoading = false;

  // Alerts
  successMessage = '';
  errorMessage = '';

  // Modals state
  showCreateModal = false;
  showEditModal = false;
  showDeleteModal = false;

  selectedRecord: MetroRecordResponse | null = null;

  createForm: FormGroup = this.fb.group({
    recordName: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(100)]],
    stationCode: ['', [Validators.required]]
  });

  editForm: FormGroup = this.fb.group({
    recordName: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(100)]]
  });

  ngOnInit(): void {
    this.currentUser = this.authService.getCurrentUser();
    this.loadStations();
    this.loadRecords();
  }

  loadStations(): void {
    this.stationService.getAllStations().subscribe({
      next: (data) => (this.stations = data),
      error: () => {}
    });
  }

  loadRecords(): void {
    this.isLoading = true;
    this.recordService
      .getRecords(
        this.searchTerm,
        this.selectedStationFilter,
        this.currentPage,
        this.pageSize,
        this.sortBy,
        this.sortDir
      )
      .subscribe({
        next: (page: PagedResponse<MetroRecordResponse>) => {
          this.records = page.content;
          this.totalElements = page.totalElements;
          this.totalPages = page.totalPages;
          this.currentPage = page.pageNo;
          this.isLoading = false;
        },
        error: (err) => {
          this.isLoading = false;
          this.showError(err.error?.message || 'Failed to load metro records');
        }
      });
  }

  onSearch(): void {
    this.currentPage = 0;
    this.loadRecords();
  }

  onResetSearch(): void {
    this.searchTerm = '';
    this.selectedStationFilter = '';
    this.currentPage = 0;
    this.sortBy = 'id';
    this.sortDir = 'asc';
    this.loadRecords();
  }

  onPageChange(newPage: number): void {
    if (newPage >= 0 && newPage < this.totalPages) {
      this.currentPage = newPage;
      this.loadRecords();
    }
  }

  onPageSizeChange(newSize: number): void {
    this.pageSize = newSize;
    this.currentPage = 0;
    this.loadRecords();
  }

  onSortChange(column: string): void {
    if (this.sortBy === column) {
      this.sortDir = this.sortDir === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortBy = column;
      this.sortDir = 'asc';
    }
    this.loadRecords();
  }

  // Authorization checks for UI actions
  canEditRecord(record: MetroRecordResponse): boolean {
    if (this.authService.isAdmin()) return true;
    if (this.authService.isOperator()) {
      return (
        this.authService.getUserStation()?.toUpperCase() ===
        record.stationCode?.toUpperCase()
      );
    }
    return false;
  }

  canDeleteRecord(record: MetroRecordResponse): boolean {
    if (this.authService.isAdmin()) return true;
    if (this.authService.isOperator()) {
      return (
        this.authService.getUserStation()?.toUpperCase() ===
        record.stationCode?.toUpperCase()
      );
    }
    return false;
  }

  // Modal actions
  openCreateModal(): void {
    this.createForm.reset({
      recordName: '',
      stationCode: this.authService.isOperator()
        ? this.authService.getUserStation() || ''
        : ''
    });
    this.showCreateModal = true;
  }

  closeCreateModal(): void {
    this.showCreateModal = false;
  }

  submitCreate(): void {
    if (this.createForm.invalid) {
      this.createForm.markAllAsTouched();
      return;
    }

    this.recordService.createRecord(this.createForm.value).subscribe({
      next: (created) => {
        this.showSuccess(`Record "${created.recordName}" created successfully!`);
        this.closeCreateModal();
        this.loadRecords();
      },
      error: (err) => {
        this.showError(err.error?.message || 'Failed to create record');
      }
    });
  }

  openEditModal(record: MetroRecordResponse): void {
    this.selectedRecord = record;
    this.editForm.setValue({
      recordName: record.recordName
    });
    this.showEditModal = true;
  }

  closeEditModal(): void {
    this.showEditModal = false;
    this.selectedRecord = null;
  }

  submitEdit(): void {
    if (this.editForm.invalid || !this.selectedRecord) {
      this.editForm.markAllAsTouched();
      return;
    }

    this.recordService
      .updateRecord(this.selectedRecord.id, this.editForm.value)
      .subscribe({
        next: (updated) => {
          this.showSuccess(`Record #${updated.id} updated successfully!`);
          this.closeEditModal();
          this.loadRecords();
        },
        error: (err) => {
          this.showError(err.error?.message || 'Failed to update record');
        }
      });
  }

  openDeleteModal(record: MetroRecordResponse): void {
    this.selectedRecord = record;
    this.showDeleteModal = true;
  }

  closeDeleteModal(): void {
    this.showDeleteModal = false;
    this.selectedRecord = null;
  }

  confirmDelete(): void {
    if (!this.selectedRecord) return;

    const id = this.selectedRecord.id;
    this.recordService.deleteRecord(id).subscribe({
      next: () => {
        this.showSuccess(`Record #${id} deleted successfully!`);
        this.closeDeleteModal();
        this.loadRecords();
      },
      error: (err) => {
        this.showError(err.error?.message || 'Failed to delete record');
        this.closeDeleteModal();
      }
    });
  }

  logout(): void {
    this.authService.logout();
  }

  private showSuccess(msg: string): void {
    this.successMessage = msg;
    setTimeout(() => (this.successMessage = ''), 4000);
  }

  private showError(msg: string): void {
    this.errorMessage = msg;
    setTimeout(() => (this.errorMessage = ''), 6000);
  }
}
