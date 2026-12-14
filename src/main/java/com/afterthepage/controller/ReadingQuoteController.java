package com.afterthepage.controller;

import com.afterthepage.dto.*;
import com.afterthepage.security.CustomUserDetails;
import com.afterthepage.service.ReadingNoteService;
import com.afterthepage.service.ReadingQuoteService;
import com.afterthepage.service.ReadingSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/reading")
public class ReadingQuoteController {

    private final ReadingQuoteService readingQuoteService;
    private final ReadingNoteService readingNoteService;
    private final ReadingSessionService readingSessionService;

    // 문장 작성 화면
    @GetMapping("/{readingId}/quotes/new")
    public String quoteForm(@PathVariable Long readingId, @AuthenticationPrincipal CustomUserDetails loginUser, Model model) {
        Long memberId = loginUser.getMember().getMemberId();
        ReadingSessionDTO readingSession = readingSessionService.findReadingSessionById(readingId, memberId);
        ReadingNoteDTO note = readingNoteService.findByReadingId(readingId, memberId);
        if (readingSession == null || note == null) {
            return "redirect:/reading/" + readingId;
        }
        model.addAttribute("readingSession", readingSession);
        model.addAttribute("readingQuote", null);
        return "reading/quote-form";
    }

    // 문장 수정 화면
    @GetMapping("/{readingId}/quotes/{quoteId}/edit")
    public String quoteEditForm(@PathVariable Long readingId, @PathVariable Long quoteId, @AuthenticationPrincipal CustomUserDetails loginUser, Model model) {
        Long memberId = loginUser.getMember().getMemberId();
        ReadingSessionDTO readingSession = readingSessionService.findReadingSessionById(readingId, memberId);
        if (readingSession == null) {
            return "redirect:/reading";
        }
        List<ReadingQuoteDTO> quotes = readingQuoteService.findByReadingId(readingId, memberId);
        ReadingQuoteDTO readingQuote = quotes.stream()
                .filter(quote -> quote.getQuoteId().equals(quoteId))
                .findFirst()
                .orElse(null);
        if (readingQuote == null) {
            return "redirect:/reading/" + readingId;
        }
        model.addAttribute("readingSession", readingSession);
        model.addAttribute("readingQuote", readingQuote);
        return "reading/quote-form";
    }

    // 문장 등록 및 수정
    @PostMapping("/quotes/save")
    public String saveQuote(@RequestParam Long readingId, @RequestParam(required = false) Long quoteId, @RequestParam(required = false) String quoteContent,
                            @RequestParam(required = false) String reflection, @RequestParam(required = false) Integer pageNumber,
                            @AuthenticationPrincipal CustomUserDetails loginUser) {
        Long memberId = loginUser.getMember().getMemberId();
        ReadingNoteDTO note = readingNoteService.findByReadingId(readingId, memberId);
        if (note == null) {
            return "redirect:/reading/" + readingId;
        }
        if (quoteContent == null || quoteContent.isBlank()) {
            return "redirect:/reading/" + readingId + "/quotes/" + (quoteId == null ? "new" : quoteId + "/edit") + "?error=empty";
        }
        if (pageNumber != null && pageNumber < 1) {
            return "redirect:/reading/" + readingId + "/quotes/" + (quoteId == null ? "new" : quoteId + "/edit") + "?error=page";
        }
        ReadingQuoteDTO quote = new ReadingQuoteDTO();
        quote.setNoteId(note.getNoteId());
        quote.setQuoteContent(quoteContent.trim());
        quote.setReflection(reflection);
        quote.setPageNumber(pageNumber);

        int result;
        if (quoteId == null) {
            List<ReadingQuoteDTO> quotes = readingQuoteService.findByReadingId(readingId, memberId);
            int nextSortOrder = quotes.stream()
                    .mapToInt(ReadingQuoteDTO::getSortOrder)
                    .max()
                    .orElse(0) + 1;
            quote.setSortOrder(nextSortOrder);
            result = readingQuoteService.insertReadingQuote(quote, readingId, memberId);
        } else {
            quote.setQuoteId(quoteId);
            List<ReadingQuoteDTO> quotes = readingQuoteService.findByReadingId(readingId, memberId);
            ReadingQuoteDTO savedQuote = quotes.stream()
                    .filter(item -> item.getQuoteId().equals(quoteId))
                    .findFirst()
                    .orElse(null);

            if (savedQuote == null) {
                return "redirect:/reading/" + readingId;
            }
            quote.setSortOrder(savedQuote.getSortOrder());
            result = readingQuoteService.updateReadingQuote(quote, readingId, memberId);
        }
        if (result == 0) {
            return "redirect:/reading/" + readingId + "/quotes/" + (quoteId == null ? "new" : quoteId + "/edit") + "?error=save";
        }
        return "redirect:/reading/" + readingId;
    }

    // 문장 삭제
    @PostMapping("/{readingId}/quotes/{quoteId}/delete")
    public String deleteQuote(@PathVariable Long readingId, @PathVariable Long quoteId, @AuthenticationPrincipal CustomUserDetails loginUser) {
        Long memberId = loginUser.getMember().getMemberId();
        readingQuoteService.deleteReadingQuote(quoteId, readingId, memberId);
        return "redirect:/reading/" + readingId;
    }
}
