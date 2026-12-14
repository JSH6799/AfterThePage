package com.afterthepage.controller;

import com.afterthepage.dto.TagDTO;
import com.afterthepage.security.CustomUserDetails;
import com.afterthepage.service.AdminTagService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tag-proposals")
@RequiredArgsConstructor
public class TagProposalController {

    private final AdminTagService tagService;

    // 태그 제안 페이지
    @GetMapping
    public String proposalPage(@AuthenticationPrincipal CustomUserDetails loginUser, Model model) {

        Long memberId = loginUser.getMember().getMemberId();

        model.addAttribute("proposal", new TagDTO());
        model.addAttribute("proposals", tagService.findMyTagProposals(memberId));

        return "tag-proposals/my";
    }

    // 태그 제안 등록
    @PostMapping
    public String submitProposal(@ModelAttribute("proposal") TagDTO proposal,
                                 @AuthenticationPrincipal CustomUserDetails loginUser,
                                 RedirectAttributes redirectAttributes) {

        try {
            Long memberId = loginUser.getMember().getMemberId();
            tagService.insertTagProposal(proposal, memberId);
            redirectAttributes.addFlashAttribute("successMessage","tag.proposal.success");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/tag-proposals";
    }
}
