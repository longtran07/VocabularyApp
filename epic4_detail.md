1. Review Mode Selection (US12)
Backend cần: API lấy available words cho từng review mode + statistics

Frontend cần: Review hub với mode cards, progress indicators

Database: Query words due for review theo algorithm + user preferences

2. Quiz/Review Player (US13)
Backend cần: API generate questions, track answers, calculate scores

Frontend cần: Question display, answer input, progress tracking, result feedback

Database: Insert vào review_sessions + review_items, update learning progress

3. Learning Progress Tracking (US14)
Backend cần: API update mastery levels, confidence scores, performance analytics

Frontend cần: Progress visualization, mastery indicators, statistics display

Database: Update learning_progress với detailed metrics

4. Spaced Repetition Algorithm (US15)
Backend cần: API calculate next review dates, difficulty adjustments

Frontend cần: Smart notification, review scheduling display

Database: Algorithm parameters trong learning_progress, review history analysis

🔌 APIs Cần Viết cho Epic 4
1. Review Mode APIs
text
GET /api/review/modes
- Output: {
    spacedRepetition: { wordsCount: 8, avgDifficulty: 3.2 },
    quickReview: { wordsCount: 24, recentWords: true },
    vocabularyQuiz: { totalWords: 100, difficultyMix: true },
    pronunciation: { wordsCount: 12, needsPractice: true },
    difficultWords: { wordsCount: 6, highFailureRate: true }
  }
- Logic: Calculate available words cho mỗi review mode

GET /api/review/due-today
- Output: [{ vocabularyId, word, dueDate, priority, lastScore }]
- Logic: Words due for spaced repetition hôm nay

GET /api/review/recent-words
- Query params: { days, limit }
- Output: [{ vocabularyId, word, addedDate, reviewCount }]
- Logic: Recently learned words cho quick review
2. Review Session Management APIs
text
POST /api/review/sessions/start
- Input: { 
    mode: 'spaced' | 'quick' | 'quiz' | 'pronunciation',
    wordCount, difficultyRange, categories[], 
    questionTypes[]
  }
- Output: { sessionId, totalQuestions, estimatedTime }
- Logic: Create review session, select words, generate question queue

GET /api/review/sessions/{id}/next-question
- Output: {
    questionId, questionType, word, 
    question, options[], context,
    progress: { current, total }
  }
- Logic: Serve next question từ queue, track progress

POST /api/review/sessions/{id}/answer
- Input: { 
    questionId, userAnswer, responseTime,
    confidence, difficulty 
  }
- Output: { 
    correct, correctAnswer, explanation,
    nextQuestionAvailable, sessionComplete 
  }
- Logic: 
  * Validate answer
  * Update review_items table
  * Calculate new learning metrics
  * Determine next question
3. Learning Progress APIs
text
PUT /api/learning/progress/{vocabularyId}
- Input: { 
    masteryLevel, confidenceScore,
    performanceData, userFeedback 
  }
- Logic: Update learning progress based on review performance

GET /api/learning/analytics/{vocabularyId}
- Output: {
    masteryTrend[], reviewHistory[], 
    difficultyProgression, retentionRate,
    nextReviewDate, recommendedActions[]
  }
- Logic: Detailed analytics cho specific word

GET /api/learning/dashboard
- Output: {
    overallProgress, weeklyStats, achievements[],
    strugglingWords[], masteredWords[],
    streakCount, dailyGoalProgress
  }
- Logic: Learning dashboard data
4. Spaced Repetition APIs
text
POST /api/spaced-repetition/calculate
- Input: { 
    vocabularyId, lastReviewDate, 
    performance, currentInterval,
    easinessFactor, repetitionNumber 
  }
- Output: { 
    nextReviewDate, newInterval,
    updatedEasinessFactor, newRepetitionNumber 
  }
- Logic: SM-2 algorithm implementation

GET /api/spaced-repetition/schedule
- Query params: { days, userId }
- Output: {
    today: [{ vocabularyId, priority }],
    upcoming: { date: [vocabularyId] },
    overdue: [{ vocabularyId, daysPastDue }]
  }
- Logic: Review schedule cho user

PUT /api/spaced-repetition/bulk-update
- Input: [{ vocabularyId, performance, responseTime }]
- Logic: Bulk update learning progress after review session
5. Question Generation APIs
text
GET /api/questions/generate/{vocabularyId}
- Query params: { types[], difficulty, includeContext }
- Output: [{
    type: 'word_to_meaning' | 'meaning_to_word' | 'fill_blank' | 'pronunciation',
    question, correctAnswer, options[], explanation
  }]
- Logic: Generate different question types cho word

GET /api/questions/adaptive/{sessionId}
- Output: { questionType, difficulty, word, adaptiveReason }
- Logic: Adaptive question selection based on user performance
🗄️ Database Operations cho Epic 4
Khi start review session (US12):
sql
-- Create review session
INSERT INTO review_sessions (user_id, session_type, total_words, started_at)
VALUES (?, ?, ?, CURRENT_TIMESTAMP)

-- Select words for spaced repetition
SELECT v.id, v.word, lp.next_review_date, lp.easiness_factor,
       lp.interval_days, lp.confidence_score
FROM vocabulary v
JOIN learning_progress lp ON v.id = lp.vocabulary_id
WHERE lp.user_id = ? 
  AND lp.next_review_date <= CURRENT_DATE
  AND lp.mastery_level != 'mastered'
ORDER BY lp.next_review_date ASC, lp.confidence_score ASC
LIMIT ?

-- Select words for quick review (recent words)
SELECT v.id, v.word, lp.first_learned_date
FROM vocabulary v
JOIN learning_progress lp ON v.id = lp.vocabulary_id  
WHERE lp.user_id = ?
  AND lp.first_learned_date >= DATE_SUB(CURRENT_DATE, INTERVAL 7 DAY)
ORDER BY lp.first_learned_date DESC
LIMIT ?
Khi answer question (US13):
sql
-- Record review item
INSERT INTO review_items (review_session_id, vocabulary_id, question_type,
                         question_text, user_answer, correct_answer, 
                         is_correct, response_time_seconds)
VALUES (?, ?, ?, ?, ?, ?, ?, ?)

-- Update learning progress
UPDATE learning_progress 
SET total_reviews = total_reviews + 1,
    correct_answers = correct_answers + ?,
    incorrect_answers = incorrect_answers + ?,
    consecutive_correct = CASE WHEN ? = 1 THEN consecutive_correct + 1 ELSE 0 END,
    last_reviewed_date = CURRENT_DATE,
    confidence_score = ?,
    updated_at = CURRENT_TIMESTAMP
WHERE user_id = ? AND vocabulary_id = ?
Khi calculate spaced repetition (US15):
sql
-- SM-2 Algorithm implementation
UPDATE learning_progress 
SET next_review_date = DATE_ADD(CURRENT_DATE, INTERVAL ? DAY),
    interval_days = ?,
    easiness_factor = ?,
    repetition_number = repetition_number + 1,
    mastery_level = CASE 
        WHEN consecutive_correct >= 5 AND confidence_score >= 0.8 THEN 'mastered'
        WHEN consecutive_correct >= 3 THEN 'reviewing'  
        WHEN total_reviews >= 3 THEN 'learning'
        ELSE 'new'
    END
WHERE user_id = ? AND vocabulary_id = ?
Khi get review analytics (US14):
sql
-- Learning progress analytics
SELECT 
    COUNT(*) as total_words,
    SUM(CASE WHEN mastery_level = 'mastered' THEN 1 ELSE 0 END) as mastered,
    SUM(CASE WHEN mastery_level = 'learning' THEN 1 ELSE 0 END) as learning,
    SUM(CASE WHEN next_review_date <= CURRENT_DATE THEN 1 ELSE 0 END) as due_today,
    AVG(confidence_score) as avg_confidence,
    AVG(correct_answers / NULLIF(total_reviews, 0)) as avg_accuracy
FROM learning_progress 
WHERE user_id = ?

-- Review performance trend (last 30 days)
SELECT DATE(answered_at) as review_date,
       COUNT(*) as questions_answered,
       AVG(CASE WHEN is_correct THEN 1.0 ELSE 0.0 END) as accuracy,
       AVG(response_time_seconds) as avg_response_time
FROM review_items ri
JOIN review_sessions rs ON ri.review_session_id = rs.id
WHERE rs.user_id = ? 
  AND answered_at >= DATE_SUB(CURRENT_DATE, INTERVAL 30 DAY)
GROUP BY DATE(answered_at)
ORDER BY review_date
⚡ Logic Flow cho Epic 4
US12 Flow: Review Mode Selection
User access Review Hub → Call GET /api/review/modes

Backend calculate available words cho each mode

Frontend display mode cards với statistics

User select mode → Call POST /api/review/sessions/start

Backend create session và select appropriate words

Navigate to Review Player với sessionId

US13 Flow: Quiz/Review Player
Load session → Call GET /api/review/sessions/{id}/next-question

Display question với appropriate UI (MCQ, fill-blank, audio)

User answers → Call POST /api/review/sessions/{id}/answer

Backend validate, update progress, determine next question

Show immediate feedback (correct/incorrect với explanation)

Repeat until session complete → Show results summary

US14 Flow: Progress Tracking
After each answer → Update learning_progress table

Calculate new confidence score, mastery level

Real-time progress indicators trong quiz player

Session complete → Update review_sessions table

Trigger achievement checks

Update dashboard statistics

US15 Flow: Spaced Repetition
After review session → Call POST /api/spaced-repetition/bulk-update

Backend apply SM-2 algorithm cho each word

Calculate next review dates based on performance

Update learning_progress với new intervals

Schedule notifications cho upcoming reviews

Dashboard show due words count

🎯 Advanced Features cho Epic 4
Adaptive Learning Algorithm
text
- Question difficulty adjusts based on user performance
- Weak words get more practice time
- Strong words have longer intervals
- Learning style adaptation (visual, audio, text)
Question Types
text
1. Word → Meaning (MCQ)
2. Meaning → Word (MCQ)  
3. Fill in the blank (context sentence)
4. Pronunciation (audio question)
5. Synonym/Antonym matching
6. Usage in context (grammar)
Performance Analytics
text
- Accuracy trends over time
- Response time improvements  
- Difficulty progression
- Retention rate calculations
- Learning velocity metrics
- Comparative analysis với other users
Smart Review Scheduling
text
- Peak learning time detection
- Workload balancing (không quá nhiều words/day)
- Priority-based scheduling (important words first)
- Context-based grouping (related words together)
📊 Success Metrics cho Epic 4
Learning Effectiveness:
Retention rate > 80% after 30 days

Average time to mastery < 14 days

User engagement (daily review completion rate)

System Performance:
Question generation < 200ms

Answer processing < 100ms

Session completion rate > 90%

Algorithm accuracy trong predicting review needs

User Experience:
Review session completion rate

Time spent per question trending down

User satisfaction với difficulty progression