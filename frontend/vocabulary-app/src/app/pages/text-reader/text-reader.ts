import { Component, OnInit, HostListener } from '@angular/core';
import { CommonModule, NgIf, NgForOf, NgStyle } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap } from 'rxjs/operators';
import { TextReaderService } from '../../services/text-reader/text-reader.service';

@Component({
  selector: 'app-text-reader',
  standalone: true,
  imports: [CommonModule, FormsModule, NgIf, NgForOf],
  templateUrl: './text-reader.html',
  styleUrls: ['./text-reader.scss']
})
export class TextReader implements OnInit {

  originalText: string = ''; // Text gốc (plain text, không highlight)
  renderedText: string = ''; // Text có highlight (html)
  wordCount: number = 0;
  readingTime: number = 0;
  sidebarCollapsed: boolean = false;

  newWords: any[] = [];

  showAnnotationPopup: boolean = false;


  selectedText: string = '';


  sessionId: number | null = null;


    formData = {
    vietnameseMeaning: '',
    englishDefinition: '',
    pronunciation: '',
    personalNote: ''
  };

  constructor(private service: TextReaderService) { }

  ngOnInit(): void {
  
    if (this.sessionId) {
      this.loadSession(this.sessionId);
    }
  }

  toggleSidebar(): void {
    this.sidebarCollapsed = !this.sidebarCollapsed;
  }

  onImport(): void {
    alert('Tính năng import file sẽ hoàn thiện sau.');
  }

  onClear(): void {
    this.originalText = '';
    this.renderedText = '';
    this.wordCount = 0;
    this.readingTime = 0;
    this.newWords = [];
    this.showAnnotationPopup = false;
    this.selectedText = '';

    this.resetFormData();

     const editor = document.getElementById('textEditor');
  if (editor) {
    editor.innerHTML = '';
  }
  }

  onSaveSession(): void {
    if (!this.originalText) {
      alert('Không có nội dung để lưu!');
      return;
    }
    const data = {
      originalText: this.originalText,
      annotations: this.newWords,
      // Thêm các trường khác nếu cần như userId, sessionId,...
    };
    this.service.createSession(data).subscribe(
      res => alert('Lưu session thành công!'),
      err => alert('Lỗi khi lưu session, vui lòng thử lại')
    );
  }

  onSaveAll(): void {
    alert('Lưu tất cả từ mới và tiếp tục!');
  }

  @HostListener('document:keydown', ['$event'])
  handleShortcut(event: KeyboardEvent) {

     if (event.key === 'Escape' && this.showAnnotationPopup) {
    this.closeAnnotationPopup();
    event.preventDefault();
    return;
  }

  
    if (
      event.key.toLowerCase() === 't' &&
      event.shiftKey &&
      !this.showAnnotationPopup &&
      (() => {
        const sel = window.getSelection();
        return sel && sel.toString().trim().length > 0;
      })()
    ) {
      this.onTextSelectFromShortcut();
      event.preventDefault();
    }
  }

  onTextSelectFromShortcut(): void {
    const selection = window.getSelection();
    if (!selection || selection.toString().trim().length === 0) {
      this.showAnnotationPopup = false;
      return;
    }

    this.selectedText = selection.toString().trim();
    
    // Reset form data
    this.resetFormData();
    
    // Không cần tính position vì modal fullscreen
    this.showAnnotationPopup = true;
  }

   onTextSelect(event: MouseEvent): void {
    const selection = window.getSelection();
    if (!selection || selection.toString().trim().length === 0) {
      this.showAnnotationPopup = false;
      return;
    }
    
    this.selectedText = selection.toString().trim();
    this.resetFormData();
    this.showAnnotationPopup = true;
  }

  // Reset form về trạng thái ban đầu
  resetFormData(): void {
    this.formData = {
      vietnameseMeaning: '',
      englishDefinition: '',
      pronunciation: '',
      personalNote: ''
    };
  }


 saveAnnotation(): void {
    if (!this.selectedText) {
      alert('Chưa chọn đoạn text nào.');
      return;
    }

    if (!this.formData.vietnameseMeaning.trim()) {
      alert('Vui lòng nhập nghĩa tiếng Việt.');
      return;
    }

    const { startPos, endPos } = this.getSelectionOffsets();

    // Tạo annotation từ form data
    const annotation = {
      word: this.selectedText,
      meaningVietnamese: this.formData.vietnameseMeaning.trim(),
      pronunciationIpa: this.formData.pronunciation.trim(),
      englishDefinition: this.formData.englishDefinition.trim(),
      personalNote: this.formData.personalNote.trim(),
      startPos,
      endPos,
      selectedText: this.selectedText
    };

    this.addAnnotation(annotation);
    this.closeAnnotationPopup();
  }

  closeAnnotationPopup(): void {
    this.showAnnotationPopup = false;
    this.selectedText = '';
    this.resetFormData();
  }

  playSelectedAudio(): void {
    alert(`Playing audio for: ${this.selectedText}`);
    // TODO: Implement TTS hoặc audio API
  }

  loadSession(sessionId: number): void {
    this.service.getSession(sessionId).subscribe(sessionData => {
      this.originalText = sessionData.originalText;
      this.wordCount = sessionData.totalWordCount || 0;
      this.readingTime = this.calculateReadingTime(this.wordCount);
      this.newWords = sessionData.annotations || [];
      this.renderedText = this.renderTextWithHighlights(this.originalText, this.newWords);
    });
  }

  loadAnnotations(): void {
    if (!this.sessionId) return;
    this.service.getAnnotations(this.sessionId).subscribe(annotations => {
      this.newWords = annotations;
      this.renderedText = this.renderTextWithHighlights(this.originalText, this.newWords);
    });
  }

  calculateReadingTime(words: number): number {
    const WORDS_PER_MINUTE = 200;
    return Math.ceil(words / WORDS_PER_MINUTE);
  }

  playAudio(word: any, event: MouseEvent): void {
    event.stopPropagation();
    alert('Chức năng play audio cho từ: ' + word.word);
  }

  deleteWord(annotation: any, event: MouseEvent): void {
    event.stopPropagation();
    if (confirm('Bạn có chắc chắn muốn xóa từ này?')) {
      this.removeAnnotation(annotation);
    }
  }

  onSelectWord(word: any, idx: number): void {
    alert('Chọn từ: ' + word.word);
  }

  addAnnotation(annotation: any): void {
    const exists = this.newWords.some(
      ann =>
        ann.selectedText === annotation.selectedText &&
        ann.startPos === annotation.startPos &&
        ann.endPos === annotation.endPos
    );
    if (!exists) {
      this.newWords.push(annotation);
      this.renderedText = this.renderTextWithHighlights(this.originalText, this.newWords);
    }
  }

  removeAnnotation(annotation: any): void {
    this.newWords = this.newWords.filter(
      ann =>
        !(
          ann.selectedText === annotation.selectedText &&
          ann.startPos === annotation.startPos &&
          ann.endPos === annotation.endPos
        )
    );
    this.renderedText = this.renderTextWithHighlights(this.originalText, this.newWords);
  }

  renderTextWithHighlights(text: string, annotations: any[]): string {
    const sorted = annotations.sort((a, b) => a.startPos - b.startPos);
    let result = '';
    let lastIndex = 0;

    for (const ann of sorted) {
      if (ann.startPos < lastIndex || ann.endPos > text.length) continue;
      result += this.escapeHtml(text.substring(lastIndex, ann.startPos));
      result +=
        `<span class="text-highlight" title="${this.escapeHtml(ann.vietnameseMeaning || '')}">` +
        this.escapeHtml(text.substring(ann.startPos, ann.endPos)) +
        '</span>';
      lastIndex = ann.endPos;
    }

    result += this.escapeHtml(text.substring(lastIndex));
    return result;
  }

  escapeHtml(text: string): string {
    return text.replace(/[&<>"']/g, char => {
      switch (char) {
        case '&':
          return '&amp;';
        case '<':
          return '&lt;';
        case '>':
          return '&gt;';
        case '"':
          return '&quot;';
        case '\'':
          return '&#39;';
        default:
          return char;
      }
    });
  }

  getSelectionOffsets(): { startPos: number; endPos: number } {
    const selection = window.getSelection();
    if (!selection || selection.rangeCount === 0 || !this.originalText) {
      return { startPos: -1, endPos: -1 };
    }

    const selectedText = selection.toString();
    const plainText = this.originalText;

    // Tìm vị trí đầu tiên của selectedText trong originalText
    const startPos = plainText.indexOf(selectedText);
    const endPos = startPos + selectedText.length;

    return { startPos, endPos };
  }
}
