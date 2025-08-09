package com.longtn.vocab.common;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class PagingResult {
    private List<?> items = new ArrayList();
    private long rowCount = 0;
    private int numberPerPage = 25;
    private int pageNumber = 1;
    private byte checkLast = 0; // 1: trang cuối - 0: ko phải trang cuối

    public PagingResult() {
    }

    public List<Integer> getPageList() {
        List<Integer> pages = new ArrayList();
        int from = this.pageNumber - 4;
        int to = this.pageNumber + 7;

        if (from < 0) {
            to -= from;
            from = 1;
        }

        if (from < 1) {
            from = 1;
        }

        if (to > this.getPageCount()) {
            to = this.getPageCount();
        }

        for (int i = from; i <= to; ++i) {
            pages.add(i);
        }

        return pages;
    }

    public int getPageCount() {
        return (int) (Math.ceil((double) this.rowCount / (double) this.numberPerPage));
    }
}
