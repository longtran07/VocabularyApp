1. Text Input & Display (US1)

      Backend cần: API tạo reading session mới với text content
      
      Frontend cần: Text area với placeholder, word counting, format display
      
      Database: Insert vào reading_sessions table

2. Text Selection & Highlighting (US2)

    Backend cần: Không cần API (pure frontend logic)
    
    Frontend cần: JavaScript Selection API, highlight CSS, click handlers
    
    Database: Không cần

3. Annotation Popup & Save (US3)

    Backend cần: API lưu annotation + vocabulary word
    
    Frontend cần: Modal popup, form validation, API calls
    
    Database: Insert vào text_annotations + vocabulary + word_definitions

   4. Audio Pronunciation (US4 + US5)

    Backend cần: API lấy pronunciation data + TTS service

    Frontend cần: Audio player, Web Speech API integration

    Database: Query từ vocabulary table

🔌 APIs Cần Viết cho Epic 1
1. Session Management APIs

POST /api/sessions
- Input: { originalText }  
- Output: { sessionId, wordCount, createdAt, newWordsCount }
- Logic: Tạo reading session mới, count words

GET /api/sessions/{id}
- Output: {     SessionInfo session; List<AnnotationInfo> annotations;}
- Logic: Load session với tất cả annotations để restore highlights
2. Annotation APIs

POST /api/annotations
- Input: { sessionId, selectedText, startPos, endPos, vietnameseMeaning, ipa, note }
- Output: { annotationId, vocabularyId, highlightColor }
- Logic: 
  * Check if word exists in vocabulary table
  * Create new vocabulary + definition if not exists
  * Create text_annotation record
  * Return data để frontend update highlight

GET /api/sessions/{id}/annotations  
- Output: [{ annotationId, selectedText, startPos, endPos, vocabulary }]
- Logic: Load tất cả annotations của session để restore highlights

DELETE /api/annotations/{id}
- Logic: Xóa annotation (user có thể undo highlight)
3. Vocabulary APIs

GET /api/vocabulary/search?q={word}
- Output: { exists, meanings[], pronunciation }  
- Logic: Auto-suggest khi user type trong annotation popup

GET /api/vocabulary/{id}/pronunciation
- Output: { ipa, audioUrl, ttsAvailable }
- Logic: Data cho pronunciation button
4. Dictionary Integration API

GET /api/dictionary/{word}
- Output: { word, definitions[], pronunciation, examples[] }
- Logic: Fetch từ external dictionary API (Oxford, Free Dictionary)
- Cache results trong database
5. Text-to-Speech API

POST /api/tts/generate
- Input: { text, voice, speed }
- Output: { audioUrl, duration }
- Logic: Generate audio file, return URL để frontend play
🗄️ Database Operations cho Epic 1
Khi tạo session mới (US1):
sql
INSERT INTO reading_sessions (user_id, title, original_text, word_count) 
VALUES (?, ?, ?, ?)
Khi save annotation (US3):
sql
-- Check vocabulary exists
SELECT id FROM vocabulary WHERE word_lowercase = LOWER(?)

-- If not exists, create new
INSERT INTO vocabulary (word, word_lowercase, pronunciation_ipa)
VALUES (?, LOWER(?), ?)

-- Create definition
INSERT INTO word_definitions (vocabulary_id, definition_vietnamese, is_primary)
VALUES (?, ?, true)

-- Create annotation  
INSERT INTO text_annotations (reading_session_id, vocabulary_id, selected_text, start_position, end_position, context_before, context_after)
VALUES (?, ?, ?, ?, ?, ?, ?)

-- Update session word count
UPDATE reading_sessions SET new_words_count = new_words_count + 1 WHERE id = ?
Khi load session (restore highlights):
sql
SELECT ta.*, v.word, v.pronunciation_ipa, wd.definition_vietnamese
FROM text_annotations ta
JOIN vocabulary v ON ta.vocabulary_id = v.id  
JOIN word_definitions wd ON v.id = wd.vocabulary_id AND wd.is_primary = true
WHERE ta.reading_session_id = ?
ORDER BY ta.start_position
⚡ Logic Flow cho Epic 1
US1 Flow: Paste Text
User paste text → Frontend count words → Call POST /api/sessions

Backend tạo session → Return sessionId

Frontend store sessionId để dùng cho annotations

US2 Flow: Select Text
User click/drag text → Frontend get selection range

Apply temporary highlight CSS

Show annotation popup tại vị trí cursor

US3 Flow: Save Annotation
User fill form → Frontend call POST /api/annotations

Backend check/create vocabulary → Save annotation

Return annotation data → Frontend update permanent highlight + add to word panel

US4/US5 Flow: Pronunciation
User click speaker icon → Frontend call GET /api/vocabulary/{id}/pronunciation

Backend return pronunciation data

Frontend play audio (Web Speech API hoặc audio file)

🎯 Ưu tiên Implementation
Phase 1: Cơ bản
POST /api/sessions (tạo session)

POST /api/annotations (lưu từ mới)

GET /api/sessions/{id}/annotations (restore highlights)

Phase 2: Nâng cao
GET /api/dictionary/{word} (auto-suggest meanings)

POST /api/tts/generate (pronunciation)

DELETE /api/annotations/{id} (xóa annotation)