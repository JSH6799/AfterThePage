package com.afterthepage.controller;

import com.afterthepage.dto.NoticeDTO;
import com.afterthepage.security.CustomUserDetails;
import com.afterthepage.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/notices")
public class AdminNoticeController {

    private final NoticeService noticeService;

    // 관리자 공지사항 목록
    @GetMapping
    public String noticeList(Model model) {

        model.addAttribute("notices", noticeService.findAllNotices());
        model.addAttribute("currentMenu", "notices");

        return "admin/notices/list";
    }

    // 공지사항 등록 화면
    @GetMapping("/new")
    public String noticeForm(Model model) {

        NoticeDTO notice = new NoticeDTO();
        notice.setIsPinned(false);

        model.addAttribute("notice", notice);
        model.addAttribute("currentMenu", "notices");

        return "admin/notices/form";
    }

    // 공지사항 등록 처리
    @PostMapping
    public String createNotice(@ModelAttribute NoticeDTO notice,
                               @AuthenticationPrincipal CustomUserDetails userDetails,
                               RedirectAttributes redirectAttributes) {

        try {
            notice.setAdminId(userDetails.getMember().getMemberId());
            noticeService.createNotice(notice);
            redirectAttributes.addFlashAttribute("successMessage", "공지사항이 등록되었습니다.");

            return "redirect:/admin/notices";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/notices/new";
        }
    }

    // 공지사항 수정 화면
    @GetMapping("/{noticeId}/edit")
    public String editForm(@PathVariable Long noticeId,
                           Model model,
                           RedirectAttributes redirectAttributes) {

        try {
            model.addAttribute("notice", noticeService.findNoticeById(noticeId));
            model.addAttribute("currentMenu", "notices");
            return "admin/notices/form";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/notices";
        }
    }

    // 공지사항 수정 처리
    @PostMapping("/{noticeId}/edit")
    public String updateNotice(@PathVariable Long noticeId,
                               @ModelAttribute NoticeDTO notice,
                               RedirectAttributes redirectAttributes) {

        try {
            notice.setNoticeId(noticeId);
            noticeService.updateNotice(notice);
            redirectAttributes.addFlashAttribute("successMessage", "공지사항이 수정되었습니다.");

            return "redirect:/admin/notices";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/notices/" + noticeId + "/edit";
        }
    }

    // 공지사항 공개 / 숨김 처리
    @PostMapping("/{noticeId}/enabled")
    public String updateEnabled(@PathVariable Long noticeId,
                                @RequestParam boolean enabled,
                                RedirectAttributes redirectAttributes) {

        try {
            noticeService.updateNoticeEnabled(noticeId, enabled);
            redirectAttributes.addFlashAttribute("successMessage",
                    enabled ? "공지사항이 공개되었습니다." : "공지사항이 숨김 처리되었습니다.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/notices";
    }
}
