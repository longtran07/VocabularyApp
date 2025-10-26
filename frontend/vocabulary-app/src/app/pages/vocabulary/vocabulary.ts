import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Vocabulary, VocabularySearchParams } from '../../models/vocabulary.model';
import { VocabularyService } from '../../services/vocabulary/vocabulary.service';

interface FilterOption {
  value: string;
  label: string;
}


@Component({
  selector: 'app-vocabulary',
  imports: [CommonModule, FormsModule],
  templateUrl: './vocabulary.html',
  styleUrl: './vocabulary.scss'
})
export class VocabularyComponent  implements OnInit {
  Math = Math;
  
  // Data
  vocabularies: Vocabulary[] = [];
  
  // Pagination
  currentPage = 0;
  pageSize = 20;
  totalElements = 0;
  totalPages = 0;
  
  // Loading & Error
  isLoading = false;
  errorMessage = '';
  
  // UI States
  isSidebarOpen = true;
  selectedVocabs = new Set<number>();
  isAllSelected = false;
  expandedRows = new Set<number>();
  activeDropdownId: number | null = null;
  
  // Search & Filters
  searchTerm = '';
  selectedDifficulty = 3;
  selectedWordTypes: string[] = [];
  minOccurrences = 0;
  maxOccurrences = 100;
  
  // Filter options (Dynamic data)
  wordTypeOptions: FilterOption[] = [
    { value: 'noun', label: 'Noun' },
    { value: 'verb', label: 'Verb' },
    { value: 'adjective', label: 'Adjective' },
    { value: 'adverb', label: 'Adverb' },
    { value: 'pronoun', label: 'Pronoun' },
    { value: 'preposition', label: 'Preposition' },
    { value: 'conjunction', label: 'Conjunction' }
  ];
  
  difficultyLabels: string[] = ['Beginner', 'Elementary', 'Intermediate', 'Advanced', 'Expert'];

  constructor(
    private vocabularyService: VocabularyService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadVocabularies();
  }

  loadVocabularies(): void {
    this.isLoading = true;
    this.errorMessage = '';
    
    const params: VocabularySearchParams = {
      page: this.currentPage,
      size: this.pageSize,
      content: this.searchTerm || undefined,
      wordType: this.selectedWordTypes.join(',') || undefined,
      difficultyLevel: this.selectedDifficulty,
      minOccurrences: this.minOccurrences,
      maxOccurrences: this.maxOccurrences
    };

    this.vocabularyService.searchVocabulary(params).subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.vocabularies = response.data.content;
          this.totalElements = response.data.totalElements;
          this.totalPages = response.data.totalPages;
          this.currentPage = response.data.number;
        }
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Error loading vocabularies:', error);
        this.errorMessage = 'Không thể tải dữ liệu. Vui lòng thử lại.';
        this.isLoading = false;
      }
    });
  }

  // Search
  onSearch(): void {
    this.currentPage = 0;
    this.loadVocabularies();
  }

  // Filters
  onDifficultyChange(value: number): void {
    this.selectedDifficulty = value;
    this.currentPage = 0;
    this.loadVocabularies();
  }

  onWordTypeToggle(wordType: string): void {
    const index = this.selectedWordTypes.indexOf(wordType);
    if (index > -1) {
      this.selectedWordTypes.splice(index, 1);
    } else {
      this.selectedWordTypes.push(wordType);
    }
    this.currentPage = 0;
    this.loadVocabularies();
  }

  isWordTypeSelected(wordType: string): boolean {
    return this.selectedWordTypes.includes(wordType);
  }

  onOccurrencesChange(): void {
    this.currentPage = 0;
    this.loadVocabularies();
  }

  clearAllFilters(): void {
    this.searchTerm = '';
    this.selectedDifficulty = 3;
    this.selectedWordTypes = [];
    this.minOccurrences = 0;
    this.maxOccurrences = 100;
    this.currentPage = 0;
    this.loadVocabularies();
  }

  hasActiveFilters(): boolean {
    return this.searchTerm !== '' || 
           this.selectedWordTypes.length > 0 ||
           this.minOccurrences > 0 ||
           this.maxOccurrences < 100;
  }

  // UI Methods
  toggleSidebar(): void {
    this.isSidebarOpen = !this.isSidebarOpen;
  }

  toggleRowExpansion(vocabId: number): void {
    if (this.expandedRows.has(vocabId)) {
      this.expandedRows.delete(vocabId);
    } else {
      this.expandedRows.add(vocabId);
    }
  }

  isRowExpanded(vocabId: number): boolean {
    return this.expandedRows.has(vocabId);
  }

  toggleDropdown(vocabId: number, event: Event): void {
    event.stopPropagation();
    this.activeDropdownId = this.activeDropdownId === vocabId ? null : vocabId;
  }

  // Selection
  toggleSelection(vocabId: number): void {
    if (this.selectedVocabs.has(vocabId)) {
      this.selectedVocabs.delete(vocabId);
    } else {
      this.selectedVocabs.add(vocabId);
    }
    this.updateAllSelectedState();
  }

  toggleSelectAll(): void {
    if (this.isAllSelected) {
      this.selectedVocabs.clear();
    } else {
      this.vocabularies.forEach(vocab => this.selectedVocabs.add(vocab.vocabularyId));
    }
    this.updateAllSelectedState();
  }

  updateAllSelectedState(): void {
    this.isAllSelected = this.vocabularies.length > 0 && 
                         this.vocabularies.every(vocab => this.selectedVocabs.has(vocab.vocabularyId));
  }

  isSelected(vocabId: number): boolean {
    return this.selectedVocabs.has(vocabId);
  }

  // Pagination
  goToPage(page: number): void {
    if (page >= 0 && page < this.totalPages) {
      this.currentPage = page;
      this.loadVocabularies();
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

  getPageNumbers(): number[] {
    const pages: number[] = [];
    const maxPagesToShow = 5;
    
    let startPage = Math.max(0, this.currentPage - Math.floor(maxPagesToShow / 2));
    let endPage = Math.min(this.totalPages - 1, startPage + maxPagesToShow - 1);
    
    if (endPage - startPage < maxPagesToShow - 1) {
      startPage = Math.max(0, endPage - maxPagesToShow + 1);
    }
    
    for (let i = startPage; i <= endPage; i++) {
      pages.push(i);
    }
    
    return pages;
  }

  // Utility
  scrollToTop(): void {
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  getDifficultyLabel(level: number): string {
    return this.difficultyLabels[level - 1] || 'Intermediate';
  }

  getPrimaryMeaning(vocab: Vocabulary): string {
    if (vocab.primaryMeaning) {
      return vocab.primaryMeaning;
    }
    if (vocab.allMeanings && vocab.allMeanings.length > 0) {
      // Remove [EN] prefix if exists
      return vocab.allMeanings[0].replace(/^\[EN\]\s*/, '');
    }
    return 'N/A';
  }

  getMeaningsCount(vocab: Vocabulary): number {
    return vocab.allMeanings ? vocab.allMeanings.length : 0;
  }

  // Actions
  editVocab(vocabId: number): void {
    console.log('Edit vocabulary:', vocabId);
    this.activeDropdownId = null;
    // TODO: Navigate to edit page
  }

  deleteVocab(vocabId: number): void {
    if (confirm('Bạn có chắc muốn xóa từ này?')) {
      this.vocabularyService.deleteVocabulary(vocabId).subscribe({
        next: () => {
          this.loadVocabularies();
        },
        error: (error) => {
          console.error('Error deleting vocabulary:', error);
          alert('Không thể xóa từ. Vui lòng thử lại.');
        }
      });
    }
    this.activeDropdownId = null;
  }

  bulkDelete(): void {
    if (this.selectedVocabs.size === 0) return;
    
    if (confirm(`Bạn có chắc muốn xóa ${this.selectedVocabs.size} từ đã chọn?`)) {
      const ids = Array.from(this.selectedVocabs);
      this.vocabularyService.bulkDelete(ids).subscribe({
        next: () => {
          this.selectedVocabs.clear();
          this.loadVocabularies();
        },
        error: (error) => {
          console.error('Error bulk deleting:', error);
          alert('Không thể xóa. Vui lòng thử lại.');
        }
      });
    }
  }

  playAudio(word: string): void {
    console.log('Playing audio for:', word);
    // TODO: Implement audio playback
  }
}
