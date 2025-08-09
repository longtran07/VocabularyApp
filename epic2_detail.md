🎯 Cần làm gì trong Epic 2
1. Word Panel Real-time (US6)
Backend cần: API lấy danh sách từ mới trong session hiện tại

Frontend cần: Side panel component, real-time update khi add word

Database: Query text_annotations join vocabulary theo session

2. Save Complete Session (US7)
Backend cần: API update session metadata + finalize

Frontend cần: Save button, session naming popup, success confirmation

Database: Update reading_sessions với title, tags, completion status

3. View Saved Session (US8)
Backend cần: API load session đầy đủ với text + highlights

Frontend cần: Read-only text viewer, restored highlighting, word panel

Database: Load session + annotations + vocabulary data

🔌 APIs Cần Viết cho Epic 2
1. Session Word Panel APIs
text
GET /api/sessions/{id}/words
- Output: [{ vocabularyId, word, meaning, pronunciation, addedAt }]
- Logic: Lấy tất cả từ mới đã add trong session này, real-time

GET /api/sessions/{id}/stats
- Output: { totalWords, newWordsCount, readingTime, difficulty }
- Logic: Thống kê session để hiển thị trong panel
2. Session Finalization APIs
text
PUT /api/sessions/{id}/finalize
- Input: { title, tags[], notes, estimatedDifficulty }
- Output: { sessionId, finalTitle, wordsSaved, completedAt }
- Logic: 
  * Update session metadata
  * Mark session as completed
  * Calculate final statistics
  * Trigger achievement checks

POST /api/sessions/{id}/duplicate
- Output: { newSessionId }
- Logic: Tạo session mới với cùng text để học lại
3. Session Viewing APIs
text
GET /api/sessions/{id}/full
- Output: { 
    session: { id, title, originalText, createdAt },
    annotations: [{ startPos, endPos, selectedText, vocabulary }],
    statistics: { wordCount, readingTime, difficulty }
  }
- Logic: Load complete session data để restore view

GET /api/sessions/{id}/export
- Output: File download (PDF, HTML, JSON)
- Logic: Export session với highlights để print/share
4. Word Panel Management APIs
text
DELETE /api/sessions/{id}/words/{vocabularyId}
- Logic: Remove word khỏi session này (keep vocabulary, chỉ xóa annotation)

PUT /api/sessions/{id}/words/{vocabularyId}/difficulty
- Input: { personalDifficulty: 1-5 }
- Logic: User đánh giá độ khó của từ trong context này
🗄️ Database Operations cho Epic 2
Khi lấy word panel (US6):
sql
SELECT v.id, v.word, v.pronunciation_ipa, wd.definition_vietnamese, 
       ta.annotation_timestamp, ta.personal_difficulty
FROM text_annotations ta
JOIN vocabulary v ON ta.vocabulary_id = v.id
JOIN word_definitions wd ON v.id = wd.vocabulary_id AND wd.is_primary = true  
WHERE ta.reading_session_id = ?
ORDER BY ta.annotation_timestamp DESC
Khi finalize session (US7):
sql
UPDATE reading_sessions 
SET title = ?, tags = ?, notes = ?, 
    estimated_difficulty = ?, completed_at = CURRENT_TIMESTAMP,
    final_word_count = (SELECT COUNT(*) FROM text_annotations WHERE reading_session_id = ?)
WHERE id = ?
Khi load saved session (US8):
sql
-- Get session info
SELECT * FROM reading_sessions WHERE id = ?

-- Get all annotations with vocabulary
SELECT ta.start_position, ta.end_position, ta.selected_text,
       v.word, v.pronunciation_ipa, wd.definition_vietnamese,
       ta.highlight_color, ta.personal_difficulty
FROM text_annotations ta  
JOIN vocabulary v ON ta.vocabulary_id = v.id
JOIN word_definitions wd ON v.id = wd.vocabulary_id AND wd.is_primary = true
WHERE ta.reading_session_id = ?
ORDER BY ta.start_position
⚡ Logic Flow cho Epic 2
US6 Flow: Word Panel Updates
User add annotation (Epic 1) → Frontend immediately update word panel

Real-time call GET /api/sessions/{id}/words để refresh data

Panel hiển thị: word, meaning, audio button, remove option

Sort theo thời gian thêm (mới nhất trước)

US7 Flow: Save Session
User click "Save Session" → Show modal popup

Form: Session title, tags (IELTS, Business...), personal notes

Call PUT /api/sessions/{id}/finalize với metadata

Backend update database → Return confirmation

Frontend show success message + redirect to Session Summary

US8 Flow: View Saved Session
User click session từ History → Call GET /api/sessions/{id}/full

Backend return complete session data

Frontend render read-only text viewer

Apply all saved highlights với đúng màu + position

Side panel show word list với current learning status

🎯 Additional Features cho Epic 2
Session States
text
- DRAFT: Đang soạn, chưa save
- COMPLETED: Đã save, có thể view lại
- ARCHIVED: Ẩn khỏi main list
Session Metadata
text
- title: User-defined hoặc auto-generated
- tags: Array of strings để categorize
- source: manual, pdf, web_article
- difficulty: 1-5 scale
- reading_time: Tracked time spent
- notes: Personal comments về session
Real-time Updates
text
- Word count updates as user adds annotations
- Reading time tracker (start khi paste text, pause khi idle)
- Auto-save draft every 30 seconds
🔄 Integration với Epic 1
Data Flow:
Epic 1 tạo session → Epic 2 manage session lifecycle

Epic 1 add annotations → Epic 2 update word panel real-time

Epic 1 highlight words → Epic 2 preserve highlights khi save

Epic 2 finalize session → Data ready cho Epic 4 (Review)

Shared Components:
Text highlighting system

Word pronunciation functionality

Vocabulary data structure

📊 Success Metrics cho Epic 2
Backend Performance:
GET /api/sessions/{id}/words response < 200ms

Session save operation < 500ms

Full session load < 1s

Frontend UX:
Word panel updates instantly khi add word

Session save không mất data khi network issue

Highlight restoration 100% accurate khi load saved session