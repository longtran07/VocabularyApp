Cần làm gì trong Epic 3
1. Manual Vocabulary Entry (US9)
Backend cần: API thêm từ mới hoàn toàn thủ công (không qua text reader)

Frontend cần: Form page với tất cả fields, validation, auto-suggest

Database: Insert vào vocabulary + word_definitions với complete data

2. Vocabulary Bank Management (US10)
Backend cần: API search/filter/CRUD vocabulary với advanced queries

Frontend cần: Data table với pagination, filters, bulk actions

Database: Complex queries với multiple conditions, sorting, full-text search

3. Dictionary API Integration (US11)
Backend cần: API tích hợp external dictionary services

Frontend cần: Auto-suggest button, API result display

Database: Cache dictionary results, update vocabulary data

🔌 APIs Cần Viết cho Epic 3
1. Manual Vocabulary APIs
text
POST /api/vocabulary
- Input: { 
    word, partOfSpeech, pronunciationIPA, 
    vietnameseMeaning, englishDefinition, 
    synonyms[], antonyms[], examples[], 
    difficultyLevel, personalTags[] 
  }
- Output: { vocabularyId, created, definitionIds[] }
- Logic: Validate word uniqueness, create vocabulary + definitions

PUT /api/vocabulary/{id}
- Input: Same as POST + update fields
- Output: { updated, changes[] }
- Logic: Update vocabulary + definitions, maintain history

DELETE /api/vocabulary/{id}
- Logic: 
  * Check if word used in any sessions
  * Soft delete if used, hard delete if not
  * Update learning progress accordingly
2. Vocabulary Bank Query APIs
text
GET /api/vocabulary
- Query params: {
    page, pageSize, sortBy, sortOrder,
    search, // Full-text search
    status[], // new, learning, review, mastered
    difficulty[], // 1-5 levels  
    tags[], // filter by tags
    dateAdded, // date range
    partOfSpeech[], // noun, verb, etc
    source[], // session, manual, import
    needReview // boolean for due words
  }
- Output: { 
    items: [{ id, word, meanings[], status, mastery, lastReviewed }],
    totalCount, currentPage, filters 
  }
- Logic: Complex query với multiple joins, efficient pagination

GET /api/vocabulary/search
- Query params: { q, limit, includeDefinitions }  
- Output: [{ word, vietnameseMeaning, relevanceScore }]
- Logic: Fast autocomplete search, full-text index

GET /api/vocabulary/{id}/full
- Output: {
    word, pronunciationIPA, definitions[], 
    examples[], learningProgress, 
    usageInSessions[], statistics 
  }
- Logic: Complete word data với usage history
3. Bulk Operations APIs
text
POST /api/vocabulary/bulk-action
- Input: { 
    action: 'delete' | 'export' | 'change-status' | 'add-tags',
    vocabularyIds[], 
    actionData: {} 
  }
- Output: { processed, failed[], results }
- Logic: Batch process multiple words efficiently

POST /api/vocabulary/import
- Input: File upload (CSV, JSON, Anki deck)
- Output: { imported, duplicates[], errors[] }
- Logic: Parse file, validate, import with duplicate handling

GET /api/vocabulary/export
- Query params: { format, filters, includeProgress }
- Output: File download
- Logic: Generate export file with selected vocabulary
4. Dictionary Integration APIs
text
GET /api/dictionary/lookup/{word}
- Output: { 
    word, pronunciations[], definitions[], 
    examples[], etymology, frequency,
    synonyms[], antonyms[] 
  }
- Logic: 
  * Check cache first
  * Call external API (Oxford, Free Dictionary, etc.)
  * Parse và standardize data
  * Cache results

POST /api/vocabulary/{id}/fetch-from-dictionary
- Logic: Update existing vocabulary với dictionary data
- Output: { updated, newDefinitions[], conflicts[] }

GET /api/dictionary/suggestions/{partial}
- Output: [{ word, frequency, difficulty }]
- Logic: Dictionary word suggestions for autocomplete
5. Learning Progress APIs
text
GET /api/vocabulary/{id}/progress
- Output: { 
    masteryLevel, confidenceScore, 
    reviewHistory[], nextReviewDate,
    difficultyTrend, retentionRate 
  }
- Logic: Get learning analytics cho specific word

PUT /api/vocabulary/{id}/difficulty
- Input: { personalDifficulty, note }
- Logic: User update personal difficulty rating

GET /api/vocabulary/due-for-review
- Output: [{ vocabularyId, word, dueDate, priority }]
- Logic: Words cần review theo spaced repetition
🗄️ Database Operations cho Epic 3
Khi thêm vocabulary manually (US9):
sql
-- Check word exists
SELECT id FROM vocabulary WHERE word_lowercase = LOWER(?)

-- Insert new vocabulary
INSERT INTO vocabulary (word, word_lowercase, word_type, pronunciation_ipa, 
                       difficulty_level, first_encountered_date)
VALUES (?, LOWER(?), ?, ?, ?, CURRENT_DATE)

-- Insert definitions (có thể nhiều nghĩa)
INSERT INTO word_definitions (vocabulary_id, definition_vietnamese, 
                            definition_english, example_sentence, 
                            example_translation, is_primary)
VALUES (?, ?, ?, ?, ?, ?)

-- Initialize learning progress
INSERT INTO learning_progress (user_id, vocabulary_id, first_learned_date, 
                              mastery_level, next_review_date)
VALUES (?, ?, CURRENT_DATE, 'new', CURRENT_DATE + INTERVAL 1 DAY)
Khi query vocabulary bank (US10):
sql
-- Complex query với multiple filters
SELECT v.id, v.word, v.pronunciation_ipa, v.difficulty_level,
       wd.definition_vietnamese, lp.mastery_level, lp.confidence_score,
       lp.last_reviewed_date, lp.next_review_date,
       COUNT(ta.id) as usage_count
FROM vocabulary v
LEFT JOIN word_definitions wd ON v.id = wd.vocabulary_id AND wd.is_primary = true
LEFT JOIN learning_progress lp ON v.id = lp.vocabulary_id AND lp.user_id = ?
LEFT JOIN text_annotations ta ON v.id = ta.vocabulary_id
WHERE 1=1
  AND (? IS NULL OR v.word LIKE CONCAT('%', ?, '%'))
  AND (? IS NULL OR lp.mastery_level IN (?))
  AND (? IS NULL OR v.difficulty_level BETWEEN ? AND ?)
  AND (? IS NULL OR DATE(v.created_at) BETWEEN ? AND ?)
GROUP BY v.id
ORDER BY ? ASC/DESC
LIMIT ? OFFSET ?
Khi fetch dictionary data (US11):
sql
-- Cache dictionary results
INSERT INTO dictionary_cache (word, api_provider, response_data, 
                             cached_at, expires_at)
VALUES (?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP + INTERVAL 7 DAY)
ON DUPLICATE KEY UPDATE 
  response_data = VALUES(response_data),
  cached_at = CURRENT_TIMESTAMP

-- Update vocabulary với dictionary data
UPDATE vocabulary 
SET pronunciation_ipa = ?, frequency_rank = ?, cefr_level = ?
WHERE id = ?

-- Add dictionary definitions
INSERT INTO word_definitions (vocabulary_id, definition_english, 
                            definition_type, part_of_speech)
SELECT ?, definition, 'dictionary_api', part_of_speech
FROM JSON_TABLE(?, '$[*]' COLUMNS (
  definition TEXT PATH '$.definition',
  part_of_speech VARCHAR(30) PATH '$.partOfSpeech'
))
⚡ Logic Flow cho Epic 3
US9 Flow: Manual Add Word
User click "Add Word Manually" → Navigate to vocabulary form

User nhập word → Auto-check duplicates → Show warning if exists

User click "Fetch from Dictionary" → Call dictionary API → Pre-fill fields

User complete form → Validate → Call POST /api/vocabulary

Backend create vocabulary + definitions → Initialize learning progress

Redirect to vocabulary bank hoặc add another word

US10 Flow: Vocabulary Bank Management
User access vocabulary bank → Load với default filters

User apply filters → Call GET /api/vocabulary với query params

User search → Real-time API calls với debouncing

User select multiple words → Enable bulk action bar

User export → Generate file với selected words and filters

User edit word → Modal popup → Update API → Refresh table

US11 Flow: Dictionary Integration
User type word trong form → Debounced call GET /api/dictionary/suggestions

User click "Fetch from Dictionary" → Call GET /api/dictionary/lookup

Backend check cache → If miss, call external API → Cache results

Frontend display dictionary data → User can accept/modify

Auto-fill form fields với dictionary data

User save → Merge user input với dictionary data

🎯 Advanced Features cho Epic 3
Smart Duplicate Detection
text
- Exact word match
- Plural/singular variations  
- Different forms (run/running/ran)
- Similar pronunciations
- Suggest merging definitions
Vocabulary Categories
text
- Auto-categorize by topic (Academic, Business, IELTS, etc.)
- User-defined custom categories
- Tag-based organization
- Difficulty-based grouping
Dictionary Data Enrichment
text
- Multiple dictionary sources (Oxford, Cambridge, Free Dictionary)
- Pronunciation from multiple accents (US, UK, AU)
- Etymology và word origin
- Usage frequency rankings
- Collocations và common phrases
Export Formats
text
- CSV (Excel import)
- JSON (backup/restore)
- Anki deck files
- PDF study sheets
- Quizlet compatible format
📊 Performance Considerations
Database Optimization:
Full-text indexes trên word, definitions

Composite indexes cho filtering

Pagination với cursor-based approach cho large datasets

Dictionary cache với TTL expiration

API Performance:
Vocabulary search < 100ms

Dictionary lookup < 500ms (with cache)

Bulk operations processed asynchronously

Export files generated in background

Frontend UX:
Real-time search với debouncing

Infinite scroll cho large vocabulary lists

Optimistic updates cho quick actions

Loading states cho slow operations