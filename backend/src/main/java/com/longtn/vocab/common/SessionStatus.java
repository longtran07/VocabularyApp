package com.longtn.vocab.common;

public enum SessionStatus {
    DRAFT,      // Text có thể edit, chưa có annotations
    ACTIVE,     // Đang annotate, text đã lock
    COMPLETED   // Đã hoàn thành đọc
}
