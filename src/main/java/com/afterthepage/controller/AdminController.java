package com.afterthepage.controller;

import com.afterthepage.dto.AdminMemberSearchDTO;
import com.afterthepage.security.CustomUserDetails;
import com.afterthepage.service.AdminService;
import com.afterthepage.service.AdminTagService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    private final AdminTagService adminTagService;

    // 관리자 대시보드
    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("stats", adminService.getDashboardStats());
        model.addAttribute("currentMenu", "dashboard");

        return "admin/dashboard";
    }

    // 회원 관리 페이지
    @GetMapping("/members")
    public String members(@ModelAttribute AdminMemberSearchDTO searchDTO,
                          @AuthenticationPrincipal CustomUserDetails userDetails, Model model) {

        // 페이지 기본값 및 검색 조건 보정
        if (searchDTO.getPage() == null || searchDTO.getPage() < 1) {
            searchDTO.setPage(1);
        }
        searchDTO.setPageSize(10);

        if (!"nickname".equals(searchDTO.getSearchType()) && !"email".equals(searchDTO.getSearchType())) {
            searchDTO.setSearchType("userId");
        }

        if (!"ACTIVE".equals(searchDTO.getStatus()) && !"INACTIVE".equals(searchDTO.getStatus())) {
            searchDTO.setStatus("ALL");
        }

        if (searchDTO.getKeyword() != null) {
            searchDTO.setKeyword(searchDTO.getKeyword().trim());
        }

        // 전체 회원 수
        long totalCount = adminService.countAdminMembers(searchDTO);

        searchDTO.setTotalCount(totalCount);

        // 전체 페이지 수
        int totalPages = (int) Math.ceil((double) totalCount / searchDTO.getPageSize());
        searchDTO.setTotalPages(totalPages);

        // 마지막 페이지보다 큰 페이지 요청 방지
        if (totalPages > 0 && searchDTO.getPage() > totalPages) {
            searchDTO.setPage(totalPages);
        }

        // 회원 목록
        model.addAttribute("members", adminService.findAdminMembers(searchDTO));
        model.addAttribute("searchDTO", searchDTO);
        model.addAttribute("currentMenu", "members");
        model.addAttribute("currentMemberId", userDetails.getMember().getMemberId());

        return "admin/members";
    }

    // 관리자 회원 상세 페이지
    @GetMapping("/members/{memberId}")
    public String memberDetail(@PathVariable Long memberId, Model model) {

        // 회원 기본 정보
        var member = adminService.findAdminMemberById(memberId);

        if (member == null) {
            return "redirect:/admin/members";
        }

        model.addAttribute("member", member);
        // 최근 독서 내역
        model.addAttribute("readingSessions", adminService.findMemberReadingSessions(memberId));
        // 최근 도서 신청 내역
        model.addAttribute("bookRequests", adminService.findMemberBookRequests(memberId));
        // 최근 문의 내역
        model.addAttribute("inquiries", adminService.findMemberInquiries(memberId));
        model.addAttribute("currentMenu", "members");
        // 회원별 태그 제안 내역
        model.addAttribute("tagProposals", adminTagService.findMyTagProposals(memberId));

        return "admin/members/detail";
    }

    // 회원 활성화 상태 변경
    @PostMapping("/members/{memberId}/enabled")
    public String updateMemberEnabled(@PathVariable Long memberId,
                                      @RequestParam Boolean enabled,
                                      @AuthenticationPrincipal CustomUserDetails userDetails,
                                      RedirectAttributes redirectAttributes) {

        Long currentMemberId = userDetails.getMember().getMemberId();

        boolean updated = adminService.updateMemberEnabled(memberId, enabled, currentMemberId);

        if (!updated) {
            redirectAttributes.addFlashAttribute("errorMessage", "admin.member.error.update");
        } else {
            redirectAttributes.addFlashAttribute("successMessage", "admin.member.success.update");
        }

        return "redirect:/admin/members";
    }
}
