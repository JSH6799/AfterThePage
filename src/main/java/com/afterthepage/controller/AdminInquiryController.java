package com.afterthepage.controller;

import com.afterthepage.dto.InquiryDTO;
import com.afterthepage.security.CustomUserDetails;
import com.afterthepage.service.AdminInquiryService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/inquiries")
@RequiredArgsConstructor
public class AdminInquiryController {

    private final AdminInquiryService inquiryService;

    // 문의 목록
    @GetMapping
    public String inquiryList(@RequestParam(required = false) String status, Model model) {

        if (status == null || status.isBlank()) {
            model.addAttribute("inquiries", inquiryService.findAllInquiries());
        } else {
            model.addAttribute("inquiries", inquiryService.findInquiriesByStatus(status));
        }

        model.addAttribute("selectedStatus", status);
        model.addAttribute("currentMenu", "inquiries");

        return "admin/inquiries/list";
    }

    // 문의 상세
    @GetMapping("/{inquiryId}")
    public String inquiryDetail(
            @PathVariable Long inquiryId,
            Model model) {

        model.addAttribute("inquiry", inquiryService.findInquiryById(inquiryId));
        model.addAttribute("currentMenu", "inquiries");

        return "admin/inquiries/detail";
    }

    // 관리자 답변 등록 및 수정
    @PostMapping("/{inquiryId}/reply")
    public String saveReply(@PathVariable Long inquiryId,
                            @RequestParam String replyContent,
                            @AuthenticationPrincipal CustomUserDetails userDetails,
                            RedirectAttributes redirectAttributes) {

        try {
            Long adminId = userDetails.getMember().getMemberId();
            inquiryService.saveInquiryReply(inquiryId, adminId, replyContent);
            redirectAttributes.addFlashAttribute("successMessage","admin.inquiry.success.reply");

        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/inquiries/" + inquiryId;
    }

    // 문의 숨김 및 복구
    @PostMapping("/{inquiryId}/enabled")
    public String updateInquiryEnabled(@PathVariable Long inquiryId,
                                       @RequestParam Boolean enabled,
                                       RedirectAttributes redirectAttributes) {

        try {
            inquiryService.updateInquiryEnabled(inquiryId, enabled);
            redirectAttributes.addFlashAttribute("successMessage","admin.inquiry.success.enabled");

        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/inquiries";
    }
}
