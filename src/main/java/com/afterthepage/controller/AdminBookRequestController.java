package com.afterthepage.controller;

import com.afterthepage.security.CustomUserDetails;
import com.afterthepage.service.AdminBookRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/book-requests")
@RequiredArgsConstructor
public class AdminBookRequestController {

    private final AdminBookRequestService requestService;

    @GetMapping
    public String requestList(Model model) {

        model.addAttribute("currentMenu", "bookRequests");
        model.addAttribute("requests", requestService.findAllRequests());

        return "admin/book-requests/list";
    }

    @GetMapping("/{requestId}")
    public String requestDetail(@PathVariable Long requestId, Model model) {

        var request = requestService.findRequest(requestId);

        if (request == null) {
            return "redirect:/admin/book-requests";
        }

        model.addAttribute("currentMenu", "bookRequests");
        model.addAttribute("request", request);

        return "admin/book-requests/detail";
    }

    @PostMapping("/{requestId}/approve")
    public String approve(@PathVariable Long requestId, @AuthenticationPrincipal CustomUserDetails userDetails) {

        if (userDetails == null) {
            return "redirect:/members/login";
        }

        Long adminId = userDetails.getMember().getMemberId();

        requestService.approveRequest(requestId, adminId);

        return "redirect:/admin/book-requests";
    }

    @PostMapping("/{requestId}/reject")
    public String reject(@PathVariable Long requestId, @RequestParam String rejectReason,
                         @AuthenticationPrincipal CustomUserDetails userDetails) {

        if (userDetails == null) {
            return "redirect:/members/login";
        }

        Long adminId = userDetails.getMember().getMemberId();
        requestService.rejectRequest(requestId, rejectReason, adminId);

        return "redirect:/admin/book-requests";
    }
}
