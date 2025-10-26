import { Component, OnInit } from '@angular/core';
import { SessionSearchParams } from '../../models/session-search-params';
import { Session } from '../../models/reading-session';
import { SessionService } from '../../services/session/session.service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';

@Component({
  selector: 'app-session-list',
  templateUrl: './session.html',
  imports: [CommonModule, FormsModule, RouterModule], 
  styleUrls: ['./session.scss']
})

export class SessionComponent implements OnInit {
  // Data
  sessions: Session[] = [];

  Math = Math;
  
  // Pagination
  currentPage = 0;
  pageSize = 12;
  totalElements = 0;
  totalPages = 0;
  
  // Loading & Error states
  isLoading = false;
  errorMessage = '';
  
  // Search & Filter
  searchTerm = '';
  selectedDateRange = '';
  
  // UI states
  selectedSessions = new Set<number>();
  isAllSelected = false;
  isSidebarOpen = true;

  constructor(
    private sessionService: SessionService,
    private router: Router) {}

  ngOnInit(): void {
    this.loadSessions();
  }

  // Load data từ API
  loadSessions(): void {
    this.isLoading = true;
    this.errorMessage = '';
    
    const params: SessionSearchParams = {
      page: this.currentPage,
      size: this.pageSize,
      content: this.searchTerm || undefined
    };

    this.sessionService.searchSessions(params).subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.sessions = response.data.content;
          this.totalElements = response.data.totalElements;
          this.totalPages = response.data.totalPages;
          this.currentPage = response.data.number;
        }
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Lỗi khi load sessions:', error);
        this.errorMessage = 'Không thể tải dữ liệu. Vui lòng thử lại.';
        this.isLoading = false;
      }
    });
  }

  // Search
  onSearch(): void {
    this.currentPage = 0; // Reset về trang đầu khi search
    this.loadSessions();
  }

  // Pagination methods
  goToPage(page: number): void {
    if (page >= 0 && page < this.totalPages) {
      this.currentPage = page;
      this.loadSessions();
      this.scrollToTop();
    }
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.goToPage(this.currentPage + 1);
    }
  }

  previousPage(): void {
    if (this.currentPage > 0) {
      this.goToPage(this.currentPage - 1);
    }
  }

  firstPage(): void {
    this.goToPage(0);
  }

  lastPage(): void {
    this.goToPage(this.totalPages - 1);
  }

  // Tạo array các số trang để hiển thị pagination
  getPageNumbers(): number[] {
    const pages: number[] = [];
    const maxPagesToShow = 5;
    
    let startPage = Math.max(0, this.currentPage - Math.floor(maxPagesToShow / 2));
    let endPage = Math.min(this.totalPages - 1, startPage + maxPagesToShow - 1);
    
    // Adjust startPage nếu endPage đã chạm trang cuối
    if (endPage - startPage < maxPagesToShow - 1) {
      startPage = Math.max(0, endPage - maxPagesToShow + 1);
    }
    
    for (let i = startPage; i <= endPage; i++) {
      pages.push(i);
    }
    
    return pages;
  }

  // Selection methods
  toggleSelection(sessionId: number): void {
    if (this.selectedSessions.has(sessionId)) {
      this.selectedSessions.delete(sessionId);
    } else {
      this.selectedSessions.add(sessionId);
    }
    this.updateAllSelectedState();
  }

  toggleSelectAll(): void {
    if (this.isAllSelected) {
      this.selectedSessions.clear();
    } else {
      this.sessions.forEach(session => this.selectedSessions.add(session.id));
    }
    this.updateAllSelectedState();
  }

  updateAllSelectedState(): void {
    this.isAllSelected = this.sessions.length > 0 && 
                         this.sessions.every(session => this.selectedSessions.has(session.id));
  }

  isSelected(sessionId: number): boolean {
    return this.selectedSessions.has(sessionId);
  }

  // Utility methods
  formatDate(dateString: string): string {
    const date = new Date(dateString);
    return date.toLocaleDateString('vi-VN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit'
    });
  }

  getRelativeTime(dateString: string): string {
    const date = new Date(dateString);
    const now = new Date();
    const diffInMs = now.getTime() - date.getTime();
    const diffInDays = Math.floor(diffInMs / (1000 * 60 * 60 * 24));
    
    if (diffInDays === 0) return 'To day';
    if (diffInDays === 1) return 'Yesterday';
    if (diffInDays < 7) return `${diffInDays} days ago`;
    if (diffInDays < 30) return `${Math.floor(diffInDays / 7)} weeks ago`;
    return `${Math.floor(diffInDays / 30)} months ago`;
  }

  truncateText(text: string, maxLength: number = 60): string {
    return text.length > maxLength ? text.substring(0, maxLength) + '...' : text;
  }

  scrollToTop(): void {
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  deleteSession(sessionId: number): void {
    if (confirm('Bạn có chắc muốn xóa session này?')) {
      console.log('Delete session:', sessionId);
      // TODO: Call delete API
    }
  }

  deleteSelected(): void {
    if (this.selectedSessions.size === 0) return;
    
    if (confirm(`Bạn có chắc muốn xóa ${this.selectedSessions.size} sessions đã chọn?`)) {
      console.log('Delete sessions:', Array.from(this.selectedSessions));
      // TODO: Call bulk delete API
    }
  }

  viewSession(sessionId: number): void {
    this.router.navigate(['/sessions', sessionId]);
  }

  createNewSession(): void {
  this.router.navigate(['/sessions/new']);
}

editSession(sessionId: number): void {
  this.router.navigate(['/sessions', sessionId, 'edit']);
}

  toggleSidebar(): void {
    this.isSidebarOpen = !this.isSidebarOpen;
  }

    clearAllFilters(): void {
    this.searchTerm = '';
    this.currentPage = 0;
    this.loadSessions();
  }

  hasActiveFilters(): boolean {
    return this.searchTerm !== '';
  }


}
