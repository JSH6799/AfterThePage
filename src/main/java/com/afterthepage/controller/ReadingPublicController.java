package com.afterthepage.controller;

import com.afterthepage.dto.PublicReadingDTO;
import com.afterthepage.dto.ReadingQuoteDTO;
import com.afterthepage.dto.ReadingRecordDTO;
import com.afterthepage.dto.ReactionDTO;
import com.afterthepage.security.CustomUserDetails;
import com.afterthepage.service.ReadingPublicService;
import com.afterthepage.service.ReactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Controller
@RequiredArgsConstructor
@RequestMapping("/records")
public class ReadingPublicController {

    private final ReadingPublicService readingPublicService;
    private final ReactionService reactionService;

    // 공개 독서 기록 목록
    @GetMapping
    public String publicReadingList(@RequestParam(required = false) String keyword,
                                    @RequestParam(defaultValue = "1") int page,
                                    Model model) {
        // 페이지 당 게시글 수
        int pageSize = 12;
        // 전체 게시글 수
        int totalCount = readingPublicService.countPublicReadings(keyword);
        // 전체 페이지 수
        int totalPages = (int) Math.ceil((double) totalCount / pageSize);
        // 페이지 범위 확인
        if (totalPages > 0 && page > totalPages) {
            page = totalPages;
        }

        if (page < 1) {
            page = 1;
        }

        // 조회 시작 위치
        int offset = (page - 1) * pageSize;
        // 공개 기록 조회
        List<PublicReadingDTO> publicReadings = readingPublicService.findPublicReadings(keyword, offset, pageSize);

        model.addAttribute("publicReadings", publicReadings);
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);

        return "records/list";
    }

    // 공개 독서 기록 상세
    @GetMapping("/{readingId}")
    public String publicReadingDetail(@PathVariable Long readingId, Model model,
                                      @AuthenticationPrincipal CustomUserDetails loginUser) {

        PublicReadingDTO reading = readingPublicService.findPublicReadingDetail(readingId);

        // 공개 기록이 없거나 비공개인 경우
        if (reading == null) {
            return "redirect:/records";
        }

        // 인상 깊은 문장 조회
        List<ReadingQuoteDTO> readingQuotes = readingPublicService.findPublicQuotes(reading.getNoteId());
        // 공개된 독서 장면 및 사진 조회
        List<ReadingRecordDTO> readingRecords = readingPublicService.findPublicRecords(readingId);
        // 독서 감상의 공감 목록 조회
        List<ReactionDTO> noteReactions = readingPublicService.findNoteReactions(reading.getNoteId());
        // 로그인 회원 ID
        Long loginMemberId = null;

        if (loginUser != null) {
            loginMemberId = loginUser.getMember().getMemberId();
        }

        // 독서 감상의 이모지별 공감 개수
        Map<String, Integer> noteReactionCounts = countReactions(noteReactions);
        // 현재 로그인 회원이 선택한 감상 공감 이모지
        String myNoteEmoji = findMyEmoji(noteReactions, loginMemberId);
        // 장면별 공감 개수와 회원이 선택한 이모지
        Map<Long, Map<String, Integer>> recordReactionCounts = new HashMap<>();
        Map<Long, String> myRecordEmojis = new HashMap<>();

        for (ReadingRecordDTO record : readingRecords) {
            // 해당 장면의 공감 목록 조회
            List<ReactionDTO> reactions = readingPublicService.findRecordReactions(record.getRecordId());
            // 장면별 이모지 공감 개수
            recordReactionCounts.put(record.getRecordId(),countReactions(reactions));
            // 현재 로그인 회원이 선택한 이모지
            myRecordEmojis.put(record.getRecordId(),findMyEmoji(reactions, loginMemberId));
        }

        // 화면에 데이터 전달
        model.addAttribute("reading", reading);
        model.addAttribute("readingQuotes", readingQuotes);
        model.addAttribute("readingRecords", readingRecords);

        model.addAttribute("noteReactions", noteReactions);
        model.addAttribute("loginMemberId", loginMemberId);

        model.addAttribute("noteReactionCounts", noteReactionCounts);
        model.addAttribute("myNoteEmoji", myNoteEmoji);
        model.addAttribute("recordReactionCounts", recordReactionCounts);
        model.addAttribute("myRecordEmojis", myRecordEmojis);

        return "records/detail";
    }

    // 독서 감상 공감 등록 / 변경 / 취소
    @PostMapping("/reactions/note")
    public String toggleNoteReaction(@RequestParam Long noteId, @RequestParam String emojiCode, @RequestParam Long readingId,
                                     @AuthenticationPrincipal CustomUserDetails loginUser) {

        Long memberId = loginUser.getMember().getMemberId();

        // 공개 기록 조회
        PublicReadingDTO reading = readingPublicService.findPublicReadingDetail(readingId);

        // 기록이 없거나 작성자 본인인 경우 차단
        if (reading == null || memberId.equals(reading.getMemberId())) {
            return "redirect:/records/" + readingId;
        }

        reactionService.toggleNoteReaction(noteId, memberId, emojiCode, readingId);

        return "redirect:/records/" + readingId;
    }

    // 개별 장면 공감 등록 / 변경 / 취소
    @PostMapping("/reactions/record")
    public String toggleRecordReaction(@RequestParam Long recordId, @RequestParam Long readingId, @RequestParam String emojiCode,
                                       @AuthenticationPrincipal CustomUserDetails loginUser) {

        Long memberId = loginUser.getMember().getMemberId();

        // 공개 기록 조회
        PublicReadingDTO reading = readingPublicService.findPublicReadingDetail(readingId);

        // 기록이 없거나 작성자 본인인 경우 차단
        if (reading == null || memberId.equals(reading.getMemberId())) {
            return "redirect:/records/" + readingId;
        }

        reactionService.toggleRecordReaction(recordId, memberId, emojiCode, readingId);

        return "redirect:/records/" + readingId;
    }

    // 이모지별 공감 개수 계산
    private Map<String, Integer> countReactions(List<ReactionDTO> reactions) {

        Map<String, Integer> counts = new HashMap<>();

        counts.put("❤️", 0);
        counts.put("👍", 0);
        counts.put("😊", 0);
        counts.put("👏", 0);

        for (ReactionDTO reaction : reactions) {
            String emojiCode = reaction.getEmojiCode();
            if (counts.containsKey(emojiCode)) {
                counts.put(emojiCode, counts.get(emojiCode) + 1);
            }
        }

        return counts;
    }

    // 현재 로그인 회원이 선택한 이모지 조회
    private String findMyEmoji(List<ReactionDTO> reactions, Long memberId) {
        if (memberId == null) {
            return null;
        }

        for (ReactionDTO reaction : reactions) {
            if (memberId.equals(reaction.getMemberId())) {
                return reaction.getEmojiCode();
            }
        }

        return null;
    }
}
