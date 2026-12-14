package com.afterthepage.controller;

import com.afterthepage.dto.BookSearchDTO;
import com.afterthepage.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/books")
public class AdminBookController {

    private final BookService bookService;

    // 관리자 도서 목록
    @GetMapping
    public String bookList(@ModelAttribute BookSearchDTO search, Model model) {

        // 기본 검색 조건
        if (search.getSearchType() == null || search.getSearchType().isBlank()) {
            search.setSearchType("TITLE");
        }

        if (search.getSortType() == null || search.getSortType().isBlank()) {
            search.setSortType("NEWEST");
        }

        if (search.getPage() < 1) {
            search.setPage(1);
        }

        if (search.getPageSize() < 1) {
            search.setPageSize(15);
        }

        // 검색 결과 개수
        int totalCount = bookService.countBooks(search);

        // 전체 페이지 수
        int totalPages = bookService.calculateTotalPages(totalCount, search.getPageSize());

        // 마지막 페이지보다 큰 페이지 요청 방지
        if (totalPages > 0 && search.getPage() > totalPages) {
            search.setPage(totalPages);
        } else if (totalPages == 0) {
            search.setPage(1);
        }

        // 도서 목록 조회
        model.addAttribute("bookList", bookService.findBookList(search));
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("tagList", bookService.findEnabledTage());
        model.addAttribute("search", search);

        model.addAttribute("currentMenu", "books");

        return "admin/books/list";
    }
}
