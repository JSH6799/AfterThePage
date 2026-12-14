package com.afterthepage.controller;

import com.afterthepage.dto.BookDetailDTO;
import com.afterthepage.dto.BookSearchDTO;
import com.afterthepage.dto.LibraryBookDTO;
import com.afterthepage.dto.MemberDTO;
import com.afterthepage.security.CustomUserDetails;
import com.afterthepage.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    // 도서 목록 및 검색
    @GetMapping
    public String bookList(@ModelAttribute BookSearchDTO search, Model model) {
        // 도서 목록 조회
        model.addAttribute("bookList", bookService.findBookList(search));
        // 검색 결과 전체 개수
        int totalCount = bookService.countBooks(search);
        model.addAttribute("totalCount", totalCount);
        // 전체 페이지 수
        int totalPages = bookService.calculateTotalPages(totalCount, search.getPageSize());
        model.addAttribute("totalPages", totalPages);
        // 활성화 된 태그 목록
        model.addAttribute("tagList", bookService.findEnabledTage());
        // 검색 조건 전달
        model.addAttribute("search", search);

        return "book/list";
    }

    // 도서 상세 정보 조회
    @GetMapping("/{bookId}")
    public String bookDetail(@PathVariable Long bookId, @AuthenticationPrincipal CustomUserDetails loginUser, Model model) {
        // 도서 상세 정보 조회
        BookDetailDTO book = bookService.findBookDetail(bookId);
        // 존재하지 않는 도서인 경우 404 처리
        if (book == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("book", book);
        model.addAttribute("isLoggedIn", loginUser != null);
        // 내 서재에 등록된 판본 목록
        if (loginUser != null) {
            MemberDTO member = loginUser.getMember();
            List<Long> libraryEditionIds = bookService.findLibraryBooksByMemberId(member.getMemberId()).stream()
                    .map(LibraryBookDTO::getEditionId).toList();
            model.addAttribute("libraryEditionIds", libraryEditionIds);
        } else {
            model.addAttribute("libraryEditionIds", List.of());
        }
        return "book/detail";
    }

}
