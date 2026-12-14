package com.afterthepage.controller;

import com.afterthepage.dto.TagDTO;
import com.afterthepage.service.AdminTagService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/tags")
@RequiredArgsConstructor
public class AdminTagController {

    private final AdminTagService tagService;

    // 태그 관리 페이지
    @GetMapping
    public String tagList(Model model) {

        model.addAttribute("tags", tagService.findAllTags());
        model.addAttribute("pendingTagProposals", tagService.findPendingTagProposals());
        model.addAttribute("currentMenu", "tags");

        return "admin/tags/list";
    }

    // 태그 제안 승인 및 반려
    @PostMapping("/{tagId}/proposal-review")
    public String reviewProposal(@PathVariable Long tagId,
                                 @RequestParam String status,
                                 @RequestParam(required = false) String rejectReason,
                                 RedirectAttributes redirectAttributes) {

        try {
            tagService.reviewTagProposal(tagId, status, rejectReason);
            redirectAttributes.addFlashAttribute("successMessage","admin.tag.proposal.success");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/tags";
    }

    // 태그 등록
    @PostMapping("/add")
    public String addTag(@ModelAttribute TagDTO tag, RedirectAttributes redirectAttributes) {

        try {
            tagService.insertTag(tag);
            redirectAttributes.addFlashAttribute("successMessage","admin.tag.success.add");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/tags";
    }

    // 태그 수정
    @PostMapping("/{tagId}/update")
    public String updateTag(@PathVariable Long tagId,
                            @ModelAttribute TagDTO tag,
                            RedirectAttributes redirectAttributes) {

        try {
            tag.setTagId(tagId);
            tagService.updateTag(tag);

            redirectAttributes.addFlashAttribute("successMessage","admin.tag.success.update");

        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/tags";
    }

    // 태그 활성화 및 비활성화
    @PostMapping("/{tagId}/enabled")
    public String updateTagEnabled(@PathVariable Long tagId,
                                   @RequestParam Boolean enabled,
                                   RedirectAttributes redirectAttributes) {

        try {
            tagService.updateTagEnabled(tagId, enabled);
            redirectAttributes.addFlashAttribute("successMessage","admin.tag.success.enabled");

        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/tags";
    }
}
