1. UI/UX Customization (US19)
Backend cần: API lưu/load user preferences, theme settings, display options

Frontend cần: Settings panels, color pickers, preview functionality, real-time updates

Database: Update user_preferences table với UI customizations

2. Audio & Learning Preferences (US20)
Backend cần: API manage TTS settings, reminder scheduling, learning preferences

Frontend cần: Voice selection, speed controls, notification settings, test functionality

Database: Audio preferences, notification schedules trong user_preferences

3. Data Management (US21)
Backend cần: API export/import data, backup generation, data validation

Frontend cần: File upload/download, progress indicators, data validation UI

Database: Data export queries, import validation, backup procedures

🔌 APIs Cần Viết cho Epic 6
1. User Preferences APIs
text
GET /api/preferences
- Output: {
    theme: 'light' | 'dark' | 'auto',
    highlights: { new: '#FFEB3B', difficult: '#F44336', mastered: '#4CAF50' },
    fontSize: 16, fontFamily: 'Inter',
    dailyGoal: 10, weeklyGoal: 5,
    compactMode: false, animationsEnabled: true
  }
- Logic: Load all user preferences từ database

PUT /api/preferences
- Input: { category: 'ui' | 'learning' | 'audio', settings: {} }
- Output: { updated: true, applied: {} }
- Logic: Update specific preference category

POST /api/preferences/reset
- Input: { categories: [] } // Which categories to reset
- Output: { resetToDefaults: {} }
- Logic: Reset preferences về defaults
2. Theme & Display APIs
text
PUT /api/preferences/theme
- Input: { 
    theme, primaryColor, highlightColors: {},
    fontSize, fontFamily, compactMode 
  }
- Logic: Update UI theme settings với validation

GET /api/preferences/theme/presets
- Output: [{ 
    name, previewImage, colors: {},
    description, popularity 
  }]
- Logic: Predefined theme presets cho users

POST /api/preferences/theme/custom
- Input: { name, colors: {}, settings: {} }
- Output: { saved: true, presetId }
- Logic: Save custom theme preset
3. Audio & TTS APIs
text
GET /api/audio/voices
- Output: [{
    voiceId, name, language, accent, 
    gender, quality, isDefault
  }]
- Logic: Available TTS voices từ service providers

PUT /api/preferences/audio
- Input: {
    ttsVoice, speed, pitch, volume,
    autoPlay, pronunciationGuide
  }
- Logic: Update audio preferences

POST /api/audio/test
- Input: { text, voiceSettings: {} }
- Output: { audioUrl, duration }
- Logic: Generate test audio với current settings
4. Notification & Reminder APIs
text
PUT /api/preferences/notifications
- Input: {
    dailyReminder: { enabled, time },
    reviewReminders: { enabled, frequency },
    achievements: { enabled, types: [] },
    email: { enabled, frequency }
  }
- Logic: Update notification preferences

POST /api/notifications/test
- Input: { type, settings }
- Output: { sent: true, deliveredAt }
- Logic: Send test notification

GET /api/notifications/schedule
- Output: {
    upcoming: [{ type, scheduledFor, content }],
    history: [{ type, sentAt, opened }]
  }
- Logic: User's notification schedule & history
5. Data Export/Import APIs
text
POST /api/data/export
- Input: {
    format: 'json' | 'csv' | 'pdf',
    include: ['vocabulary', 'sessions', 'progress'],
    dateRange: { from, to },
    filters: {}
  }
- Output: { exportId, estimatedSize, processingTime }
- Logic: Queue export job, return job ID

GET /api/data/export/{exportId}/status
- Output: { 
    status: 'processing' | 'completed' | 'failed',
    progress: 0.75, downloadUrl, expiresAt 
  }
- Logic: Check export job status

GET /api/data/export/{exportId}/download
- Output: File download
- Logic: Download completed export file

POST /api/data/import
- Input: Multipart file upload + { format, options }
- Output: { 
    importId, fileSize, estimatedRecords,
    validationResults: { errors: [], warnings: [] }
  }
- Logic: Validate và queue import job

POST /api/data/import/{importId}/confirm
- Input: { overwriteExisting, skipDuplicates }
- Output: { 
    imported: { vocabulary: 150, sessions: 20 },
    skipped: 5, errors: []
  }
- Logic: Execute confirmed import
6. Account Management APIs
text
PUT /api/account/profile
- Input: { 
    fullName, email, timezone, 
    learningLanguages: [], nativeLanguage 
  }
- Logic: Update basic profile information

POST /api/account/change-password
- Input: { currentPassword, newPassword }
- Output: { changed: true, requiresReauth: false }
- Logic: Secure password change

POST /api/account/delete
- Input: { confirmation, reason }
- Output: { scheduled: true, deletionDate }
- Logic: Schedule account deletion (30-day grace period)

GET /api/account/data-summary
- Output: {
    joinDate, totalSessions, totalWords,
    dataSize, lastBackup, accountStatus
  }
- Logic: Account data overview
🗄️ Database Operations cho Epic 6
Khi update preferences (US19, US20):
sql
-- Update hoặc insert user preferences
INSERT INTO user_preferences (
    user_id, daily_word_goal, theme, highlight_color_new,
    highlight_color_difficult, highlight_color_mastered,
    font_size, tts_voice, tts_speed
) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
ON DUPLICATE KEY UPDATE
    daily_word_goal = VALUES(daily_word_goal),
    theme = VALUES(theme),
    highlight_color_new = VALUES(highlight_color_new),
    highlight_color_difficult = VALUES(highlight_color_difficult),
    highlight_color_mastered = VALUES(highlight_color_mastered),
    font_size = VALUES(font_size),
    tts_voice = VALUES(tts_voice),
    tts_speed = VALUES(tts_speed),
    updated_at = CURRENT_TIMESTAMP
Khi export data (US21):
sql
-- Export vocabulary data
SELECT v.word, v.word_type, v.pronunciation_ipa, v.difficulty_level,
       wd.definition_vietnamese, wd.definition_english, wd.example_sentence,
       lp.mastery_level, lp.confidence_score, lp.first_learned_date,
       lp.last_reviewed_date, lp.total_reviews, lp.correct_answers
FROM vocabulary v
LEFT JOIN word_definitions wd ON v.id = wd.vocabulary_id AND wd.is_primary = true
LEFT JOIN learning_progress lp ON v.id = lp.vocabulary_id AND lp.user_id = ?
WHERE EXISTS (
    SELECT 1 FROM text_annotations ta 
    JOIN reading_sessions rs ON ta.reading_session_id = rs.id
    WHERE ta.vocabulary_id = v.id AND rs.user_id = ?
)
ORDER BY lp.first_learned_date DESC

-- Export reading sessions
SELECT rs.title, rs.original_text, rs.session_date, rs.word_count,
       rs.new_words_count, rs.tags, rs.notes, rs.estimated_difficulty,
       GROUP_CONCAT(CONCAT(ta.selected_text, ':', wd.definition_vietnamese) 
                   SEPARATOR '|') as annotations
FROM reading_sessions rs
LEFT JOIN text_annotations ta ON rs.id = ta.reading_session_id
LEFT JOIN vocabulary v ON ta.vocabulary_id = v.id
LEFT JOIN word_definitions wd ON v.id = wd.vocabulary_id AND wd.is_primary = true
WHERE rs.user_id = ?
GROUP BY rs.id
ORDER BY rs.session_date DESC
Khi import data validation:
sql
-- Check for duplicate vocabulary
SELECT word_lowercase, COUNT(*) as duplicate_count
FROM (
    SELECT LOWER(word) as word_lowercase FROM imported_vocabulary_temp
    UNION ALL  
    SELECT word_lowercase FROM vocabulary v
    WHERE EXISTS (
        SELECT 1 FROM text_annotations ta
        JOIN reading_sessions rs ON ta.reading_session_id = rs.id
        WHERE ta.vocabulary_id = v.id AND rs.user_id = ?
    )
) combined
GROUP BY word_lowercase
HAVING duplicate_count > 1

-- Validate data integrity
SELECT 
    COUNT(CASE WHEN word IS NULL OR word = '' THEN 1 END) as missing_words,
    COUNT(CASE WHEN vietnamese_meaning IS NULL OR vietnamese_meaning = '' THEN 1 END) as missing_meanings,
    COUNT(CASE WHEN difficulty_level NOT BETWEEN 1 AND 5 THEN 1 END) as invalid_difficulty
FROM imported_vocabulary_temp
⚡ Logic Flow cho Epic 6
US19 Flow: UI Customization
User access Settings → Load current preferences từ database

User change theme → Real-time preview trong settings panel

User adjust colors → Live update highlighting trong background

User save changes → Call PUT /api/preferences với new settings

Backend validate và save → Return success confirmation

Frontend apply changes globally across app

US20 Flow: Audio Settings
User access Audio tab → Load available voices và current settings

User select new voice → Call POST /api/audio/test với sample text

User adjust speed/pitch → Real-time audio preview

User save → Update preferences → Apply to all pronunciation features

Set up daily reminders → Schedule notifications

Test notification system → Verify delivery

US21 Flow: Data Export/Import
Export: User select data types + date range → Call POST /api/data/export

Backend queue job → Return job ID → Frontend poll status

Job complete → Download link available → User download file

Import: User upload file → Call POST /api/data/import

Backend validate file → Show preview + conflicts

User confirm import → Execute import → Show results summary

🎯 Advanced Settings Features
Theme System
text
- Light/Dark/Auto modes
- Custom color schemes
- High contrast accessibility
- Color blind friendly palettes
- Font size scaling (accessibility)
- Animation disable option
Learning Customization
text
- Daily word goals với adaptive adjustment
- Difficulty progression preferences
- Review frequency customization
- Question type preferences (MCQ vs fill-blank)
- Context learning vs isolated word focus
Audio Enhancement
text
- Multiple TTS provider support (Google, Amazon, etc.)
- Voice cloning cho consistent pronunciation
- Speed training progression
- Audio quality preferences
- Offline audio caching
Data Privacy & Security
text
- Granular data export controls
- Encrypted backup generation
- GDPR compliance tools
- Data retention settings
- Account deletion with data scrubbing
📊 Settings Categories Structure
Profile Tab:
Basic info, timezone, learning languages

Account security, password change

Data usage statistics

Learning Tab:
Daily goals, difficulty preferences

Review algorithm tuning

Progress tracking options

Appearance Tab:
Theme selection, color customization

Font preferences, layout density

Accessibility options

Audio Tab:
TTS voice selection, speech settings

Audio quality, caching options

Pronunciation guide preferences

Notifications Tab:
Daily reminders, review alerts

Achievement notifications

Email digest settings

Data Tab:
Export/import functionality

Backup scheduling

Storage management, cleanup tools

Privacy Tab:
Data sharing preferences

Analytics opt-out options

Account deletion

🔒 Security & Validation
Input Validation:
text
- Color values: Valid hex codes
- Audio settings: Supported ranges
- File uploads: Type, size, content validation
- Import data: Schema validation, sanitization
Data Protection:
text
- Sensitive settings encrypted at rest
- Audio preferences não contain PII
- Export files secured với access tokens
- Import validation prevents injection attacks
Access Control:
text
- Settings changes require authentication
- Sensitive operations (delete, export) need confirmation
- Rate limiting cho API calls
- Audit logging cho security events