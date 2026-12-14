package com.afterthepage.controller;

import com.afterthepage.dto.BookRequestDTO;
import com.afterthepage.mapper.BookMapper;
import com.afterthepage.security.CustomUserDetails;
import com.afterthepage.service.BookRequestService;
import com.afterthepage.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/book-requests")
@RequiredArgsConstructor
public class BookRequestController {

    private final BookRequestService bookRequestService;
    private final BookMapper bookMapper;
    private final BookService bookService;

    @GetMapping("/new")
    public String requestForm(Model model) {

        model.addAttribute("request", new BookRequestDTO());
        model.addAttribute("authors", bookMapper.findAllAuthors());
        model.addAttribute("tags", bookService.findEnabledTage());

        return "book-requests/form";
    }

    @PostMapping
    public String submitRequest(@ModelAttribute("request") BookRequestDTO request,
                                @AuthenticationPrincipal CustomUserDetails userDetails, Model model) {

        if (userDetails == null) {
            return "redirect:/members/login";
        }

        if (request.getTitle() == null || request.getTitle().isBlank()
                || request.getPublisher() == null || request.getPublisher().isBlank()
                || request.getFormat() == null || request.getFormat().isBlank()) {

            model.addAttribute("errorMessage", "도서 제목, 출판사, 도서 형식은 필수입니다.");
            model.addAttribute("authors", bookMapper.findAllAuthors());
            model.addAttribute("tags", bookService.findEnabledTage());

            return "book-requests/form";
        }

        request.setMemberId(userDetails.getMember().getMemberId());
        bookRequestService.submitRequest(request);

        return "redirect:/book-requests/complete";
    }

    @GetMapping("/complete")
    public String complete() {
        return "book-requests/complete";
    }

    // 내 도서 신청 내역
    @GetMapping("/my")
    public String myRequests(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {

        if (userDetails == null) {
            return "redirect:/members/login";
        }
        Long memberId = userDetails.getMember().getMemberId();
        model.addAttribute("requests", bookRequestService.findMyRequests(memberId));
        return "book-requests/my";
    }

}
