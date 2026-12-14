package com.afterthepage.controller;

import com.afterthepage.service.MainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class MainController {

    private final MainService mainService;

    @GetMapping("/")
    public String main(Model model) {

        model.addAttribute("recommendedBooks", mainService.findRecommendedBooks());
        model.addAttribute("popularBooks", mainService.findPopularBooks());
        model.addAttribute("recentPublicRecords", mainService.findRecentPublicRecords());
        model.addAttribute("popularTags", mainService.findPopularTags());

        return "main";
    }
}
