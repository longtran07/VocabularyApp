1. Reading History Search (US16)
Backend cần: API search sessions với full-text search, advanced filtering

Frontend cần: Search bar, filter sidebar, results table với highlighting

Database: Full-text indexes, complex queries với multiple joins

2. Dashboard Statistics (US17)
Backend cần: API aggregate data từ multiple tables, real-time calculations

Frontend cần: Stats cards, charts, progress indicators, trend visualization

Database: Aggregation queries với date grouping, performance optimization

3. Progress Analytics (US18)
Backend cần: API learning analytics, streak calculations, achievement system

Frontend cần: Progress charts, achievement notifications, milestone tracking

Database: Time-series data analysis, achievement triggers, trend calculations

🔌 APIs Cần Viết cho Epic 5
1. Reading History Search APIs
text
GET /api/history/sessions
- Query params: {
    search, // Full-text search trong title + content
    dateFrom, dateTo, // Date range filter
    tags[], // Session tags filter
    difficulty[], // 1-5 difficulty levels
    wordCountMin, wordCountMax, // Word count range
    source[], // manual, pdf, web
    sortBy, sortOrder, // title, date, wordCount, difficulty
    page, pageSize
  }
- Output: {
    sessions: [{ id, title, date, wordCount, newWords, difficulty, tags, preview }],
    totalCount, facets: { tags: [], sources: [], difficulties: [] }
  }
- Logic: Complex search với full-text + filters + faceted search

GET /api/history/search-suggestions
- Query params: { q, type } // type: title, content, vocabulary
- Output: [{ text, type, sessionId, relevance }]
- Logic: Auto-complete suggestions cho search

GET /api/history/sessions/{id}/context
- Query params: { vocabularyId }
- Output: { 
    sessionInfo, highlightedText, 
    wordOccurrences[], relatedWords[] 
  }
- Logic: Show word trong context của specific session
2. Dashboard Statistics APIs
text
GET /api/dashboard/stats
- Output: {
    today: { wordsLearned, sessionsCompleted, timeSpent },
    thisWeek: { sessions, words, avgDifficulty, streak },
    thisMonth: { totalWords, sessionCount, improvement },
    allTime: { vocabulary, sessions, achievements, joinDate }
  }
- Logic: Aggregate current user statistics

GET /api/dashboard/trends
- Query params: { period, metric } // period: 7d, 30d, 90d
- Output: {
    dataPoints: [{ date, value }],
    trend: 'increasing' | 'stable' | 'decreasing',
    percentageChange, comparison
  }
- Logic: Time-series data cho charts

GET /api/dashboard/learning-velocity
- Output: {
    wordsPerDay: [], sessionsPerWeek: [],
    difficultyProgression: [], retentionRate: [],
    peakLearningTimes: [], recommendations: []
  }
- Logic: Learning behavior analysis
3. Progress Analytics APIs
text
GET /api/analytics/vocabulary-progress
- Output: {
    masteryDistribution: { new: 10, learning: 45, reviewing: 30, mastered: 15 },
    difficultyBreakdown: { beginner: 20, intermediate: 60, advanced: 20 },
    categoryProgress: [{ category, wordsCount, masteryRate }],
    recentProgress: [{ date, newWords, masteredWords }]
  }
- Logic: Vocabulary learning progress analysis

GET /api/analytics/session-patterns
- Output: {
    sessionFrequency: [], sessionLengths: [],
    preferredTimes: [], difficultyPreferences: [],
    topCategories: [], productivityTrends: []
  }
- Logic: User learning behavior patterns

GET /api/analytics/retention-analysis
- Output: {
    overallRetention: 0.85,
    retentionByDifficulty: [],
    retentionByCateory: [],
    forgettingCurve: [{ daysAfter, retentionRate }],
    wordsAtRisk: [{ vocabularyId, riskScore, lastSeen }]
  }
- Logic: Memory retention analysis và prediction
4. Achievement System APIs
text
GET /api/achievements/available
- Output: [{
    id, name, description, criteria,
    progress: { current, target },
    unlocked, unlockedDate, rarity
  }]
- Logic: All achievements với current progress

POST /api/achievements/check-triggers
- Input: { action, data } // action: session_complete, word_mastered, etc.
- Output: { newAchievements: [], updatedProgress: [] }
- Logic: Check achievement triggers sau user actions

GET /api/achievements/leaderboard
- Query params: { timeframe, category }
- Output: [{
    rank, username, score, achievements,
    streak, wordsLearned, change
  }]
- Logic: Comparative progress với other users (anonymous)
5. Export & Reporting APIs
text
GET /api/reports/learning-summary
- Query params: { startDate, endDate, format }
- Output: File download hoặc JSON report
- Logic: Comprehensive learning report

GET /api/reports/vocabulary-list
- Query params: { filters, format, includeProgress }
- Output: Formatted vocabulary export
- Logic: Customizable vocabulary export

POST /api/reports/custom
- Input: { 
    metrics[], dateRange, groupBy,
    filters, visualizations[]
  }
- Output: { reportData, charts, insights }
- Logic: Custom analytics report generation
🗄️ Database Operations cho Epic 5
Khi search reading history (US16):
sql
-- Full-text search với advanced filtering
SELECT rs.id, rs.title, rs.session_date, rs.word_count, 
       rs.new_words_count, rs.estimated_difficulty, rs.tags,
       SUBSTRING(rs.original_text, 1, 200) as preview,
       MATCH(rs.title, rs.original_text, rs.notes) AGAINST (? IN NATURAL LANGUAGE MODE) as relevance
FROM reading_sessions rs
WHERE rs.user_id = ?
  AND (? IS NULL OR MATCH(rs.title, rs.original_text, rs.notes) AGAINST (? IN NATURAL LANGUAGE MODE))
  AND (? IS NULL OR rs.session_date BETWEEN ? AND ?)
  AND (? IS NULL OR rs.estimated_difficulty IN (?))
  AND (? IS NULL OR rs.new_words_count BETWEEN ? AND ?)
  AND (? IS NULL OR FIND_IN_SET(?, rs.tags))
ORDER BY 
  CASE WHEN ? = 'relevance' THEN relevance END DESC,
  CASE WHEN ? = 'date' THEN rs.session_date END DESC,
  CASE WHEN ? = 'difficulty' THEN rs.estimated_difficulty END ASC
LIMIT ? OFFSET ?
Khi get dashboard stats (US17):
sql
-- Today's statistics
SELECT 
  COUNT(DISTINCT rs.id) as sessions_today,
  COALESCE(SUM(rs.new_words_count), 0) as words_today,
  COALESCE(SUM(rs.reading_duration_minutes), 0) as minutes_today
FROM reading_sessions rs
WHERE rs.user_id = ? AND DATE(rs.session_date) = CURRENT_DATE

-- Weekly trend data
SELECT 
  DATE(rs.session_date) as date,
  COUNT(*) as sessions,
  SUM(rs.new_words_count) as words,
  AVG(rs.estimated_difficulty) as avg_difficulty
FROM reading_sessions rs
WHERE rs.user_id = ? 
  AND rs.session_date >= DATE_SUB(CURRENT_DATE, INTERVAL 7 DAY)
GROUP BY DATE(rs.session_date)
ORDER BY date

-- Learning streak calculation
SELECT COUNT(*) as current_streak
FROM (
  SELECT session_date
  FROM reading_sessions 
  WHERE user_id = ? AND session_date <= CURRENT_DATE
  GROUP BY session_date
  ORDER BY session_date DESC
) dates
WHERE session_date >= DATE_SUB(CURRENT_DATE, 
  INTERVAL ROW_NUMBER() OVER (ORDER BY session_date DESC) - 1 DAY)
Khi get vocabulary progress (US18):
sql
-- Mastery distribution
SELECT 
  mastery_level,
  COUNT(*) as count,
  COUNT(*) * 100.0 / SUM(COUNT(*)) OVER() as percentage
FROM learning_progress 
WHERE user_id = ?
GROUP BY mastery_level

-- Learning velocity over time
SELECT 
  DATE(lp.first_learned_date) as date,
  COUNT(*) as new_words,
  COUNT(CASE WHEN lp.mastery_level = 'mastered' THEN 1 END) as mastered_words
FROM learning_progress lp
WHERE lp.user_id = ?
  AND lp.first_learned_date >= DATE_SUB(CURRENT_DATE, INTERVAL 30 DAY)
GROUP BY DATE(lp.first_learned_date)
ORDER BY date

-- Retention analysis
SELECT 
  DATEDIFF(CURRENT_DATE, lp.first_learned_date) as days_since_learned,
  AVG(lp.confidence_score) as avg_retention,
  COUNT(*) as word_count
FROM learning_progress lp
WHERE lp.user_id = ?
  AND lp.first_learned_date IS NOT NULL
GROUP BY DATEDIFF(CURRENT_DATE, lp.first_learned_date)
HAVING days_since_learned <= 90
ORDER BY days_since_learned
⚡ Logic Flow cho Epic 5
US16 Flow: Reading History Search
User access Reading History → Load default view với recent sessions

User type search query → Debounced call GET /api/history/sessions

User apply filters → Update query params → API call với new filters

Backend perform full-text search + filtering → Return results với highlights

User click session → Navigate to Session Detail với search context preserved

Search suggestions available while typing

US17 Flow: Dashboard Statistics
User access Dashboard → Parallel calls cho stats + trends

Load basic stats (today, week, month) → Display immediately

Load trend data → Render charts với animation

Real-time updates khi user complete actions

Drill-down capability từ stats → detail views

Responsive design cho mobile dashboard

US18 Flow: Progress Analytics
Dashboard load → Background call GET /api/analytics/vocabulary-progress

Display progress charts với smooth animations

Achievement check after every user action

Show achievement notifications với slide-in animations

Update streak counters real-time

Weekly/monthly progress reports automated

🎯 Advanced Analytics Features
Smart Insights
text
- "You learn best in the evening" (time analysis)
- "Intermediate words are your strength" (difficulty analysis)  
- "7-day review cycle works well for you" (retention analysis)
- "Try more business vocabulary" (category recommendations)
Predictive Analytics
text
- Predict which words user will forget
- Optimal review timing predictions
- Learning velocity forecasting
- Difficulty progression recommendations
Comparative Analytics
text
- Anonymous comparison với other users
- Percentile rankings trong learning metrics
- Best practices insights từ top learners
- Community learning trends
Visual Analytics
text
- Heatmap calendar cho learning activity
- Word cloud cho frequently learned categories
- Progress spiral charts
- Learning journey timeline
📊 Performance Optimizations
Database Optimizations:
sql
-- Composite indexes cho common queries
CREATE INDEX idx_sessions_user_date ON reading_sessions(user_id, session_date DESC);
CREATE INDEX idx_sessions_search ON reading_sessions(user_id, estimated_difficulty, new_words_count);

-- Full-text search indexes
CREATE FULLTEXT INDEX idx_sessions_content ON reading_sessions(title, original_text, notes);

-- Analytics materialized views
CREATE VIEW user_daily_stats AS
SELECT user_id, DATE(session_date) as date,
       COUNT(*) as sessions, SUM(new_words_count) as words
FROM reading_sessions 
GROUP BY user_id, DATE(session_date);
Caching Strategy:
text
- Dashboard stats cached 5 minutes
- Trend data cached 1 hour  
- Achievement progress cached until update
- Search facets cached 30 minutes
API Performance:
text
- Pagination cho large result sets
- Background processing cho heavy analytics
- CDN caching cho static chart data
- Database query optimization với proper indexing