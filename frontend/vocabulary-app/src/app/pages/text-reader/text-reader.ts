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


  private storedSelection: Selection | null = null;
  private storedRange: Range | null = null;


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
    this.sessionId = null; // ✅ Reset sessionId

    this.resetFormData();

    const editor = document.getElementById('textEditor');
    if (editor) {
      editor.innerHTML = '<p class="text-gray-500 italic">Paste your reading material here or click \'Import File\' to upload...</p>';
      editor.setAttribute('contenteditable', 'true'); // ✅ Re-enable editing
      editor.style.backgroundColor = '';
    }
  }


  onSaveSession(): void {
    if (!this.originalText) {
      alert('Không có nội dung để lưu!');
      return;
    }

    const data = {
      originalText: this.originalText,
      title: null // Optional title
    };

    this.service.createSession(data).subscribe(
      (res: any) => {
        this.sessionId = res.data.id; // ✅ Lưu sessionId
        alert('Lưu session thành công!');

        // ✅ Disable textarea để không cho edit nữa
        const textArea = document.querySelector('textarea');
        if (textArea) textArea.disabled = true;
      },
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

    if (!this.originalText || this.originalText.trim().length === 0) {
      alert('Vui lòng nhập text trước khi highlight!');
      return;
    }

    const selectedText = selection.toString().trim();
    if (selectedText.length === 0) {
      return;
    }

    // ✅ FIX: Store selection và range ngay lập tức
    this.storedSelection = selection;
    this.storedRange = selection.getRangeAt(0).cloneRange();
    this.selectedText = selectedText;

    console.log('Selection stored:', {
      selectedText: selectedText,
      rangeStart: this.storedRange.startOffset,
      rangeEnd: this.storedRange.endOffset
    });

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

  onTextChange(): void {
    console.log('Text changed:', this.originalText); // ✅ Debug

    // ✅ Ngăn không cho edit nếu đã có session
    if (this.sessionId) {
      // Reset về text gốc nếu user cố gắng edit
      const textArea = document.querySelector('textarea') as HTMLTextAreaElement;
      if (textArea) {
        textArea.value = this.originalText;
        textArea.disabled = true;
      }
      alert('Không thể chỉnh sửa text sau khi đã tạo session!');
      return;
    }

    // Update word count when text changes
    if (this.originalText) {
      this.wordCount = this.originalText.split(/\s+/).filter(word => word.length > 0).length;
      this.readingTime = this.calculateReadingTime(this.wordCount);
    }
  }

  onContentChange(event: Event): void {
    const target = event.target as HTMLElement;

    // ✅ Ngăn không cho edit nếu đã có session
    if (this.sessionId) {
      alert('Không thể chỉnh sửa text sau khi đã tạo session!');
      // Reset về originalText
      target.innerHTML = this.renderedText;
      return;
    }

    // ✅ Cập nhật originalText từ innerText (plain text)
    this.originalText = target.innerText || '';

    // Update word count
    if (this.originalText) {
      this.wordCount = this.originalText.split(/\s+/).filter(word => word.length > 0).length;
      this.readingTime = this.calculateReadingTime(this.wordCount);
    }

    console.log('Content changed:', this.originalText);
  }

  onContentPaste(event: ClipboardEvent): void {
    if (this.sessionId) {
      event.preventDefault();
      alert('Không thể chỉnh sửa text sau khi đã tạo session!');
      return;
    }

    // ✅ Lấy plain text từ clipboard
    event.preventDefault();
    const paste = event.clipboardData?.getData('text/plain') || '';

    // Insert plain text
    const target = event.target as HTMLElement;
    target.innerText = paste;

    // Update originalText
    this.originalText = paste;
    this.renderedText = paste; // Reset rendered text to plain

    // Update stats
    this.wordCount = this.originalText.split(/\s+/).filter(word => word.length > 0).length;
    this.readingTime = this.calculateReadingTime(this.wordCount);

    console.log('Pasted text:', this.originalText);
  }





  saveAnnotation(): void {
    console.log('Save annotation called:', {
      selectedText: this.selectedText,
      originalText: this.originalText,
      sessionId: this.sessionId
    });

    if (!this.selectedText) {
      alert('Chưa chọn đoạn text nào.');
      return;
    }

    if (!this.formData.vietnameseMeaning.trim()) {
      alert('Vui lòng nhập nghĩa tiếng Việt.');
      return;
    }

    // ✅ FIX: Sync originalText trước khi kiểm tra
    this.syncOriginalTextFromEditor();

    if (!this.originalText || this.originalText.trim().length === 0) {
      alert('Không có nội dung text để tạo annotation!');
      return;
    }

    // ✅ Tạo session trước nếu chưa có
    if (!this.sessionId) {
      this.createSessionThenSaveAnnotation();
      return;
    }

    this.performSaveAnnotation();
  }

  createSessionThenSaveAnnotation(): void {
    const data = {
      originalText: this.originalText,
      title: null
    };

    this.service.createSession(data).subscribe(
      (res: any) => {
        this.sessionId = res.data.id;
        console.log('Session created:', this.sessionId);

        // ✅ Disable contenteditable
        const textEditor = document.getElementById('textEditor');
        if (textEditor) {
          textEditor.setAttribute('contenteditable', 'false');
          textEditor.style.backgroundColor = '#f8f9fa';
        }

        // ✅ Sau khi có session, save annotation
        this.performSaveAnnotation();
      },
      err => {
        alert('Lỗi khi tạo session');
        console.error(err);
      }
    );
  }


  performSaveAnnotation(): void {
    this.syncOriginalTextFromEditor();

    const { startPos, endPos } = this.getSelectionOffsets();

    if (startPos === -1 || endPos === -1) {
      alert('Không thể xác định vị trí text được chọn');
      return;
    }

    if (startPos >= endPos) {
      alert('Vui lòng bôi đen text trước khi lưu annotation');
      console.error('Invalid positions:', { startPos, endPos });
      return;
    }

    const requestData = {
      sessionId: this.sessionId,
      selectedText: this.selectedText,
      startPosition: startPos,
      endPosition: endPos,
      vietnameseMeaning: this.formData.vietnameseMeaning.trim(),
      ipa: this.formData.pronunciation.trim(),
      note: this.formData.personalNote.trim()
    };

    // ✅ Gọi API backend
    this.service.saveAnnotation(requestData).subscribe(
      (response: any) => {
        // ✅ Add annotation với data từ response
        const annotation = {
          selectedText: response.data.selectedText,
          startPos: response.data.startPosition,
          endPos: response.data.endPosition,
          vietnameseMeaning: response.data.vocabulary.vietnameseMeaning,
          word: response.data.selectedText,
          annotationId: response.data.annotationId // ✅ Lưu ID để delete sau
        };

        this.addAnnotation(annotation);
        this.closeAnnotationPopup();
        alert('Lưu annotation thành công!');
      },
      error => {
        alert('Lỗi khi lưu annotation');
        console.error(error);
      }
    );
    this.storedSelection = null;
    this.storedRange = null;
  }




  closeAnnotationPopup(): void {
    this.showAnnotationPopup = false;
    this.selectedText = '';
    this.resetFormData();

    this.storedSelection = null;
    this.storedRange = null;

    if (window.getSelection) {
      window.getSelection()?.removeAllRanges();
    }
  }

  playSelectedAudio(): void {
    alert(`Playing audio for: ${this.selectedText}`);
    // TODO: Implement TTS hoặc audio API
  }

  loadSession(sessionId: number): void {
    this.service.getSession(sessionId).subscribe(
      (response: any) => {
        const sessionData = response.data;
        this.originalText = sessionData.originalText;
        this.wordCount = sessionData.totalWordCount || 0;
        this.readingTime = this.calculateReadingTime(this.wordCount);
        this.sessionId = sessionData.id;

        // ✅ Load annotations sau khi có session
        this.loadAnnotations();
      },
      error => console.error('Error loading session:', error)
    );
  }

  loadAnnotations(): void {
    if (!this.sessionId) return;

    this.service.getAnnotations(this.sessionId).subscribe(
      (response: any) => {
        // ✅ FIX: Phải map annotationId để có thể delete
        this.newWords = response.data.map((ann: any) => ({
          selectedText: ann.selectedText,
          startPos: ann.startPosition,
          endPos: ann.endPosition,
          vietnameseMeaning: ann.vocabulary?.vietnameseMeaning || '',
          word: ann.selectedText,
          annotationId: ann.annotationId // ✅ ADD field này
        }));

        this.renderedText = this.renderTextWithHighlights(this.originalText, this.newWords);
      },
      error => console.error('Error loading annotations:', error)
    );
  }

  syncOriginalTextFromEditor(): void {
    const textEditor = document.getElementById('textEditor');
    if (textEditor) {
      this.originalText = textEditor.innerText || '';
    }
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
    if (!confirm('Bạn có chắc chắn muốn xóa từ này?')) return;

    // ✅ Cần annotationId từ backend
    if (!annotation.annotationId) {
      alert('Không tìm thấy ID annotation');
      return;
    }

    this.service.deleteAnnotation(annotation.annotationId).subscribe(
      () => {
        this.removeAnnotation(annotation);
        alert('Xóa annotation thành công!');
      },
      error => {
        alert('Lỗi khi xóa annotation');
        console.error(error);
      }
    );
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

      // ✅ Force DOM update với delay để tránh contenteditable conflict
      setTimeout(() => {
        const editor = document.getElementById('textEditor');
        if (editor) {
          editor.setAttribute('contenteditable', 'false');
          // Force innerHTML update nếu cần
          if (editor.innerHTML !== this.renderedText) {
            editor.innerHTML = this.renderedText;
          }
        }
      }, 0);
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
        originalTextLength: this.originalText.length,
        actualTextAtPosition: this.originalText.substring(startPos, endPos)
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

  goBack(): void {
    window.history.back();
  }


}
