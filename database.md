-- auto-generated definition
create table reading_sessions
(
id                       bigint auto_increment
primary key,
user_id                  bigint                                not null comment 'ID người dùng sở hữu session',
title                    varchar(200)                          not null comment 'Tiêu đề session do user đặt (VD: "IELTS Reading Passage 1")',
original_text            longtext                              not null comment 'Đoạn văn gốc được paste vào (có thể rất dài)',
text_source              varchar(100)                          null comment 'Nguồn văn bản: manual, pdf, web, book, etc.',
text_language            varchar(10) default 'en'              null comment 'Ngôn ngữ của văn bản (en, vi, etc.)',
total_word_count         int         default 0                 null comment 'Tổng số từ trong đoạn văn',
new_words_count          int         default 0                 null comment 'Số từ mới đã note trong session này',
estimated_difficulty     int         default 1                 null comment 'Độ khó ước tính 1-5 (manual hoặc auto)',
reading_duration_minutes int                                   null comment 'Thời gian đọc (phút) - tracking optional',
session_date             date                                  null comment 'Ngày đọc session này',
created_at               timestamp   default CURRENT_TIMESTAMP null comment 'Thời gian tạo session',
updated_at               timestamp   default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment 'Lần sửa cuối',
notes                    text                                  null comment 'Ghi chú tổng quan về session (chủ đề, cảm nhận, etc.)',
tags                     varchar(500)                          null comment 'Tags phân loại: ielts,toeic,business,academic (comma separated)',
constraint fk_reading_sessions_user
foreign key (user_id) references users (id)
on delete cascade
)
comment 'Mỗi session = 1 lần đọc tài liệu và note từ mới';

create fulltext index idx_reading_sessions_content
on reading_sessions (original_text, notes);

create index idx_reading_sessions_title
on reading_sessions (title);

create index idx_reading_sessions_user_date
on reading_sessions (user_id asc, session_date desc);
-- auto-generated definition
create table text_annotations
(
id                   bigint auto_increment
primary key,
reading_session_id   bigint                                not null comment 'ID session đọc',
vocabulary_id        bigint                                not null comment 'ID từ vựng được note',
word_definition_id   bigint                                null comment 'Nghĩa cụ thể được chọn',
start_position       int                                   not null comment 'Vị trí ký tự bắt đầu trong original_text (0-based)',
end_position         int                                   not null comment 'Vị trí ký tự kết thúc',
selected_text        varchar(200)                          not null comment 'Text thực tế user đã select (có thể khác word gốc)',
context_before       varchar(150)                          null comment '~75 ký tự trước từ được chọn',
context_after        varchar(150)                          null comment '~75 ký tự sau từ được chọn',
sentence_context     text                                  null comment 'Toàn bộ câu chứa từ này',
paragraph_number     int                                   null comment 'Thuộc đoạn văn thứ mấy (1-based)',
annotation_note      text                                  null comment 'Ghi chú cá nhân của user cho từ này trong context này',
personal_difficulty  int                                   null comment 'Độ khó cá nhân user đánh giá (1-5)',
highlight_color      varchar(20) default 'yellow'          null comment 'Màu highlight: yellow, green, red, blue',
first_encounter      tinyint(1)  default 1                 null comment 'Có phải lần đầu gặp từ này không',
confidence_level     int                                   null comment 'Mức độ tự tin hiểu từ lúc note (1-5)',
annotation_timestamp timestamp   default CURRENT_TIMESTAMP null comment 'Thời gian note từ này',
constraint unique_session_word_position
unique (reading_session_id, vocabulary_id, start_position),
constraint fk_annotation_definition
foreign key (word_definition_id) references word_definitions (id),
constraint fk_annotation_session
foreign key (reading_session_id) references reading_sessions (id)
on delete cascade,
constraint fk_annotation_vocab
foreign key (vocabulary_id) references vocabulary (id)
on delete cascade
)
comment 'Lưu vị trí highlight và context của từ mới trong từng session';

create index idx_annotations_color
on text_annotations (highlight_color);

create index idx_annotations_position
on text_annotations (start_position, end_position);

create index idx_annotations_session
on text_annotations (reading_session_id);

create index idx_annotations_vocabulary
on text_annotations (vocabulary_id);

-- auto-generated definition
create table vocabulary
(
id                     bigint auto_increment
primary key,
word                   varchar(100)                        not null comment 'Từ gốc (case-sensitive để giữ nguyên format)',
word_lowercase         varchar(100)                        not null comment 'Từ viết thường để search không phân biệt hoa thường',
word_type              varchar(30)                         null comment 'Loại từ: noun, verb, adjective, adverb, phrasal_verb, idiom',
word_family            varchar(100)                        null comment 'Họ từ: run -> runs, running, ran (optional)',
pronunciation_ipa      varchar(200)                        null comment 'Phiên âm IPA: /rʌn/',
pronunciation_simple   varchar(200)                        null comment 'Phiên âm đơn giản: "ruhn"',
audio_url              varchar(500)                        null comment 'Link file âm thanh (nếu có upload)',
difficulty_level       int       default 1                 null comment 'Độ khó 1-5: 1=basic, 5=advanced',
frequency_rank         int                                 null comment 'Thứ tự tần suất xuất hiện trong tiếng Anh (1=phổ biến nhất)',
cefr_level             varchar(5)                          null comment 'Trình độ CEFR: A1, A2, B1, B2, C1, C2',
total_occurrences      int       default 0                 null comment 'Số lần từ này xuất hiện trong tất cả sessions',
first_encountered_date date                                null comment 'Lần đầu gặp từ này',
last_seen_date         date                                null comment 'Lần cuối gặp từ này',
created_at             timestamp default CURRENT_TIMESTAMP null comment 'Thời gian thêm từ vào vocabulary bank',
updated_at             timestamp default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP,
constraint unique_word_lowercase
unique (word_lowercase)
)
comment 'Kho từ vựng master - mỗi từ chỉ lưu 1 lần, có thể có nhiều nghĩa';

create index idx_vocabulary_cefr
on vocabulary (cefr_level);

create index idx_vocabulary_difficulty
on vocabulary (difficulty_level);

create index idx_vocabulary_frequency
on vocabulary (frequency_rank);

create fulltext index idx_vocabulary_search
on vocabulary (word, word_type);

create index idx_vocabulary_word_lower
on vocabulary (word_lowercase);

-- auto-generated definition
create table word_definitions
(
id                    bigint auto_increment
primary key,
vocabulary_id         bigint                                not null comment 'ID từ vựng được liên kết',
definition_vietnamese text                                  not null comment 'Nghĩa tiếng Việt (chính)',
definition_english    text                                  null comment 'Nghĩa tiếng Anh (optional, để hiểu sâu hơn)',
definition_type       varchar(20) default 'user'            null comment 'Nguồn: user, dictionary_api, manual_lookup',
part_of_speech        varchar(30)                           null comment 'Từ loại cụ thể: countable_noun, transitive_verb, etc.',
example_sentence      text                                  null comment 'Câu ví dụ tiếng Anh',
example_translation   text                                  null comment 'Dịch câu ví dụ sang tiếng Việt',
example_source        varchar(100)                          null comment 'Nguồn câu ví dụ: session_id, dictionary, user_created',
usage_note            text                                  null comment 'Ghi chú cách dùng: formal/informal, American/British, etc.',
synonyms              varchar(300)                          null comment 'Từ đồng nghĩa (comma separated)',
antonyms              varchar(300)                          null comment 'Từ trái nghĩa (comma separated)',
is_primary            tinyint(1)  default 0                 null comment 'Có phải nghĩa chính/phổ biến nhất không',
usage_frequency       int         default 1                 null comment 'Tần suất nghĩa này được dùng (1-5)',
created_at            timestamp   default CURRENT_TIMESTAMP null,
updated_at            timestamp   default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP,
created_by_user_id    bigint                                null comment 'User nào tạo definition này',
constraint fk_word_definitions_creator
foreign key (created_by_user_id) references users (id),
constraint fk_word_definitions_vocab
foreign key (vocabulary_id) references vocabulary (id)
on delete cascade
)
comment 'Các nghĩa khác nhau của một từ - một từ có nhiều nghĩa';

create index idx_word_definitions_primary
on word_definitions (is_primary);

create fulltext index idx_word_definitions_search
on word_definitions (definition_vietnamese, definition_english);

create index idx_word_definitions_vocab
on word_definitions (vocabulary_id);


