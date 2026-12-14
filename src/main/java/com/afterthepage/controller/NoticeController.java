package com.afterthepage.controller;

import com.afterthepage.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/notices")
public class NoticeController {

    private final NoticeService noticeService;

    // 공지사항 목록
    @GetMapping
    public String noticeList(Model model) {

        model.addAttribute("notices", noticeService.findPublicNotices());
        return "notices/list";
    }

    // 공지사항 상세
    @GetMapping("/{noticeId}")
    public String noticeDetail(@PathVariable Long noticeId,
                               Model model) {

        try {
            model.addAttribute("notice", noticeService.findPublicNoticeById(noticeId));
            return "notices/detail";
        } catch (IllegalArgumentException e) {
            return "redirect:/notices";
        }
    }
}
