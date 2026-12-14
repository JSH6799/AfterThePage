package com.afterthepage.controller;

import com.afterthepage.dto.LibrarySearchDTO;
import com.afterthepage.dto.MemberDTO;
import com.afterthepage.security.CustomUserDetails;
import com.afterthepage.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/library")
public class LibraryController {

    private final BookService bookService;

    // 내 서재
    @GetMapping
    public String library(@AuthenticationPrincipal CustomUserDetails loginUser,
                          @ModelAttribute LibrarySearchDTO search, Model model) {
        // 로그인 회원 정보
        MemberDTO member = loginUser.getMember();
        // 내 서재 목록 조회
        model.addAttribute("libraryBooks", bookService.findLibraryBooksByMemberId(member.getMemberId(), search));
        model.addAttribute("search", search);
        return "library/list";
    }

    // 내 서재에 도서 추가
    @PostMapping("/add")
    public String addBookToLibrary(@AuthenticationPrincipal CustomUserDetails loginUser,
                                   @RequestParam Long bookId, @RequestParam Long editionId,
                                   RedirectAttributes redirectAttributes) {
        MemberDTO member = loginUser.getMember();

        boolean added = bookService.addBookToLibrary(member.getMemberId(), bookId, editionId);

        if(added) {
            redirectAttributes.addFlashAttribute("libraryResult", "added");
        } else {
            redirectAttributes.addFlashAttribute("libraryResult", "duplicate");
        }
        return "redirect:/books/" + bookId;
    }

    // 내 서재에서 도서 삭제
    @PostMapping("/delete")
    public String deleteBookFromLibrary(@AuthenticationPrincipal CustomUserDetails loginUser,  @RequestParam Long libraryId) {

        MemberDTO member = loginUser.getMember();
        bookService.deleteLibraryBook(member.getMemberId(), libraryId);

        return "redirect:/library";
    }

}
