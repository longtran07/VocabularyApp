import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { SessionDetail, Annotation } from '../../models/session-detail.model';
import { SessionService } from '../../services/session/session.service';
import { FormsModule } from '@angular/forms';
import { TextReaderService } from '../../services/text-reader/text-reader.service';

@Component({
  selector: 'app-session-detail',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './session-detail.html',
  styleUrls: ['./session-detail.scss']
})
export class SessionDetailComponent implements OnInit {
  isEditMode = false;
  sessionDetail: SessionDetail | null = null;
  existingAnnotations: Annotation[] = [];
  newAnnotations: Annotation[] = [];
  isLoading = false;
  selectedText = ''; 
  private storedSelection: Selection | null = null;
  private storedRange: Range | null = null;
  errorMessage = '';
  showAnnotationPopup = false;
  selectedTextData: {
    text: string;
    startPosition: number;
    endPosition: number;
  } | null = null;

  annotationForm = {
    word: '',
    vietnameseMeaning: '',
    pronunciationIpa: '',
    highlightColor: 'yellow'
  };


  // UI states
  currentZoom = 100;
  isContextPanelOpen = false;

  // Highlighted text với annotations
  highlightedText = '';

  constructor(
    private route: ActivatedRoute,
    private sessionService: SessionService,
     private textReaderService: TextReaderService
  ) { }

  ngOnInit(): void {
    const sessionId = Number(this.route.snapshot.paramMap.get('id'));
    if (sessionId) {
      this.loadSessionDetail(sessionId);
    }
  }

  loadSessionDetail(sessionId: number): void {
    this.isLoading = true;

    this.sessionService.getSessionDetail(sessionId).subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.sessionDetail = response.data;
          this.processTextWithAnnotations();
        }
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Lỗi khi load session detail:', error);
        this.errorMessage = 'Không thể tải session. Vui lòng thử lại.';
        this.isLoading = false;
      }
    });
  }

  // Xử lý text với annotations để tạo highlights
  processTextWithAnnotations(): void {
    if (!this.sessionDetail) return;

    const text = this.sessionDetail?.session.originalText || ''; // ✅ CORRECT
    const annotations = [...this.sessionDetail.annotations].sort(
      (a, b) => a.startPosition - b.startPosition
    );

    let result = '';
    let lastIndex = 0;

    annotations.forEach(annotation => {
      // Text trước annotation
      result += this.escapeHtml(text.substring(lastIndex, annotation.startPosition));

      // Highlighted text
      result += `<span class="highlight highlight-${annotation.highlightColor}" 
                       data-word="${annotation.word}"
                       data-meaning="${annotation.vietnameseMeaning}"
                       data-pronunciation="${annotation.pronunciationIpa}"
                       data-annotation-id="${annotation.annotationId}">
                   ${this.escapeHtml(annotation.selectedText)}
                 </span>`;

      lastIndex = annotation.endPosition;
    });

    // Text còn lại
    result += this.escapeHtml(text.substring(lastIndex));

    this.highlightedText = result;
  }

  escapeHtml(text: string): string {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
  }

  // Zoom controls
  zoomIn(): void {
    this.currentZoom = Math.min(200, this.currentZoom + 10);
  }

  zoomOut(): void {
    this.currentZoom = Math.max(50, this.currentZoom - 10);
  }

  resetZoom(): void {
    this.currentZoom = 100;
  }

  // UI toggles
  toggleContextPanel(): void {
    this.isContextPanelOpen = !this.isContextPanelOpen;
  }

  // Utility methods
  formatDate(dateString: string): string {
    const date = new Date(dateString);
    return date.toLocaleDateString('vi-VN', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  formatReadingTime(minutes: number): string {
    if (minutes < 1) return '< 1 phút';
    return `${minutes} phút`;
  }

  getDifficultyLabel(level: number): string {
    const labels = ['Rất dễ', 'Dễ', 'Trung bình', 'Khó', 'Rất khó'];
    return labels[level] || 'Chưa xác định';
  }

  getDifficultyColor(level: number): string {
    const colors = ['green', 'blue', 'yellow', 'orange', 'red'];
    return colors[level] || 'gray';
  }

  // Actions
  editSession(): void {
    console.log('Edit session:', this.sessionDetail?.session.id);
    // TODO: Navigate to edit page
  }



  deleteSession(): void {
    if (confirm('Bạn có chắc muốn xóa session này?')) {
      console.log('Delete session:', this.sessionDetail?.session.id);
      // TODO: Call delete API
    }
  }

  exportSession(): void {
    console.log('Export session');
    // TODO: Export functionality
  }

  goBack(): void {
    window.history.back();
  }
  // ==================== EDIT MODE METHODS ====================

  toggleEditMode(): void {
    this.isEditMode = !this.isEditMode;

    if (this.isEditMode) {
      this.newAnnotations = [];
      alert('Edit mode enabled. Select text to highlight new words.');
    } else {
      // Cancel edit
      if (this.newAnnotations.length > 0) {
        if (!confirm('Discard unsaved changes?')) {
          this.isEditMode = true;
          return;
        }
      }
      this.newAnnotations = [];
    }
  }


  calculatePosition(node: Node, offset: number): number {
    if (!this.sessionDetail) return 0;

    const text = this.sessionDetail.session.originalText;
    const beforeText = this.getTextBeforeNode(node, offset);
    return text.indexOf(beforeText);
  }

  getTextBeforeNode(node: Node, offset: number): string {
    // Simplified implementation
    // You might need more robust implementation based on your HTML structure
    return '';
  }

  closeAnnotationPopup(): void {
    this.showAnnotationPopup = false;
    this.selectedTextData = null;
    this.resetAnnotationForm();

    // Clear stored selection
    this.storedSelection = null;
    this.storedRange = null;

    if (window.getSelection) {
      window.getSelection()?.removeAllRanges();
    }
  }

  resetAnnotationForm(): void {
    this.annotationForm = {
      word: '',
      vietnameseMeaning: '',
      pronunciationIpa: '',
      highlightColor: 'yellow'
    };
  }

  saveAnnotation(): void {
    const { startPos, endPos } = this.getSelectionOffsets(); // Dùng method từ TextReader

    if (startPos === -1 || endPos === -1) {
      alert('Không thể xác định vị trí text');
      return;
    }

    const newAnnotation: Annotation = {
      startPosition: startPos,
      endPosition: endPos,
      selectedText: this.selectedText,
      word: this.annotationForm.word,
      pronunciationIpa: this.annotationForm.pronunciationIpa,
      vietnameseMeaning: this.annotationForm.vietnameseMeaning,
      highlightColor: this.annotationForm.highlightColor,
      personalDifficulty: null,
      annotationId: Date.now()
    };

    this.newAnnotations.push(newAnnotation);
    this.reprocessText();
    this.closeAnnotationPopup();

    // Clear stored selection
    this.storedSelection = null;
    this.storedRange = null;
  }


  reprocessText(): void {
    if (!this.sessionDetail) return;

    const allAnnotations = [
      ...this.sessionDetail.annotations,
      ...this.newAnnotations
    ].sort((a, b) => a.startPosition - b.startPosition);

    this.sessionDetail = {
      ...this.sessionDetail,
      annotations: allAnnotations
    };

    this.processTextWithAnnotations();
  }

onTextSelect(event: MouseEvent): void {
  if (!this.isEditMode) return; // Thêm check này
  
  const selection = window.getSelection();
  if (!selection || selection.toString().trim().length === 0) {
    this.showAnnotationPopup = false;
    return;
  }

  const selectedText = selection.toString().trim();
  if (selectedText.length === 0) {
    return;
  }

  // Store selection và range
  this.storedSelection = selection;
  this.storedRange = selection.getRangeAt(0).cloneRange();
  this.selectedText = selectedText;
  

  this.annotationForm.word = selectedText;
  
  this.showAnnotationPopup = true;
}


  getSelectionOffsets(): { startPos: number; endPos: number } {
    // ✅ Dùng stored selection thay vì current selection
    if (!this.storedRange) {
      console.error('No stored selection range');
      return { startPos: -1, endPos: -1 };
    }

    const textEditor = document.getElementById('textEditor');
    if (!textEditor) {
      return { startPos: -1, endPos: -1 };
    }

    try {
      // ✅ Tính offset từ stored range
      const preSelectionRange = document.createRange();
      preSelectionRange.selectNodeContents(textEditor);
      preSelectionRange.setEnd(this.storedRange.startContainer, this.storedRange.startOffset);

      const startPos = preSelectionRange.toString().length;
      const endPos = startPos + this.storedRange.toString().length;

      console.log('Calculated offsets:', {
        startPos,
        endPos,
        selectedText: this.storedRange.toString(),
        originalTextLength: this.sessionDetail?.session.originalText.length || 0,
actualTextAtPosition: this.sessionDetail?.session.originalText.substring(startPos, endPos) || ''
      });

      // ✅ Validate positions
      if (startPos >= endPos) {
        console.error('Invalid positions: startPos >= endPos', { startPos, endPos });
        return { startPos: -1, endPos: -1 };
      }

      return { startPos, endPos };
    } catch (error) {
      console.error('Error calculating selection offsets:', error);
      return { startPos: -1, endPos: -1 };
    }
  }

  saveChanges(): void {
  if (this.newAnnotations.length === 0) {
    alert('No new annotations to save!');
    return;
  }
  
  if (!confirm(`Save ${this.newAnnotations.length} new annotations?`)) {
    return;
  }
  
  const sessionId = this.sessionDetail?.session.id;
  if (!sessionId) return;
  
  // Gọi API từng annotation
  const savePromises = this.newAnnotations.map(annotation => {
    return this.textReaderService.saveAnnotation({
      sessionId: sessionId,
      selectedText: annotation.selectedText,
      startPosition: annotation.startPosition,
      endPosition: annotation.endPosition,
      vietnameseMeaning: annotation.vietnameseMeaning,
      ipa: annotation.pronunciationIpa,
      note: ''
    }).toPromise();
  });
  
  Promise.all(savePromises).then(() => {
    alert('Lưu annotation thành công!');
    this.newAnnotations = [];
    this.isEditMode = false;
    this.loadSessionDetail(sessionId);
  }).catch(error => {
    console.error('Error:', error);
    alert('Lỗi khi lưu annotation');
  });
}


  resetFormData(): void {
  this.annotationForm = {
    word: '',
    vietnameseMeaning: '',
    pronunciationIpa: '',
    highlightColor: 'yellow'
  };
}

  removeNewAnnotation(annotation: Annotation): void {
    const index = this.newAnnotations.findIndex(a => a.annotationId === annotation.annotationId);
    if (index > -1) {
      this.newAnnotations.splice(index, 1);
      this.reprocessText();
    }
  }

}
