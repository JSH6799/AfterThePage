package com.afterthepage.controller;

import com.afterthepage.dto.InquiryDTO;
import com.afterthepage.security.CustomUserDetails;
import com.afterthepage.service.InquiryService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/inquiries")
@RequiredArgsConstructor
public class InquiryController {

    private final InquiryService inquiryService;

    // 문의 작성 페이지
    @GetMapping("/new")
    public String inquiryForm() {
        return "inquiries/new";
    }

    // 문의 등록
    @PostMapping("/new")
    public String insertInquiry(@RequestParam String title, @RequestParam String content,
                                @AuthenticationPrincipal CustomUserDetails userDetails,
                                RedirectAttributes redirectAttributes) {

        try {
            Long memberId = userDetails.getMember().getMemberId();
            inquiryService.insertInquiry(memberId, title, content);
            redirectAttributes.addFlashAttribute("successMessage", "inquiry.success.register");

            return "redirect:/inquiries/my";

        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/inquiries/new";
        }
    }

    // 내 문의 목록
    @GetMapping("/my")
    public String myInquiries(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Long memberId = userDetails.getMember().getMemberId();
        model.addAttribute("inquiries", inquiryService.findMyInquiries(memberId));
        return "inquiries/my";
    }

    // 문의 상세
    @GetMapping("/{inquiryId}")
    public String inquiryDetail(@PathVariable Long inquiryId,
                                @AuthenticationPrincipal CustomUserDetails userDetails,
                                Model model) {

        Long memberId = userDetails.getMember().getMemberId();
        InquiryDTO inquiry = inquiryService.findMyInquiryById(inquiryId, memberId);
        model.addAttribute("inquiry", inquiry);
        return "inquiries/detail";
    }
}
