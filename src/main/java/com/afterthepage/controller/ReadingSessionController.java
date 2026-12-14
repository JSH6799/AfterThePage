package com.afterthepage.controller;

import com.afterthepage.dto.*;
import com.afterthepage.security.CustomUserDetails;
import com.afterthepage.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.time.YearMonth;
import java.time.DayOfWeek;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.time.temporal.TemporalAdjusters;

@Controller
@RequiredArgsConstructor
@RequestMapping("/reading")
public class ReadingSessionController {

    private final ReadingSessionService readingSessionService;
    private final ReadingNoteService readingNoteService;
    private final ReadingQuoteService readingQuoteService;
    private final ReadingRecordService readingRecordService;
    private final ReadingCalendarService readingCalendarService;

    // 독서 세션 목록 조회
    @GetMapping
    public String readingList(@AuthenticationPrincipal CustomUserDetails loginUser, Model model) {
        MemberDTO member = loginUser.getMember();
        // 도서별 독서 기록 목록 조회
        List<ReadingBookGroupDTO> readingBooks = readingSessionService.findReadingBookGroupsByMemberId(member.getMemberId());
        // 전체 독서 기록 수 계산
        int totalReadingCount = readingBooks.stream().mapToInt(book -> book.getSessions().size()).sum();

        model.addAttribute("readingBooks", readingBooks);
        model.addAttribute("totalReadingCount", totalReadingCount);

        return "reading/list";
    }

    // 독서 세션 상세 조회
    @GetMapping("/{readingId}")
    public String readingDetail(@PathVariable Long readingId, @AuthenticationPrincipal CustomUserDetails loginUser, Model model) {
        MemberDTO member = loginUser.getMember();
        ReadingSessionDTO readingSession = readingSessionService.findReadingSessionById(readingId, member.getMemberId());
        if (readingSession == null) {
            return "redirect:/reading";
        }
        // 최종 감상 조회
        ReadingNoteDTO readingNote = readingNoteService.findByReadingId(readingId, member.getMemberId());
        // 인상 깊은 문장 조회
        List<ReadingQuoteDTO> readingQuotes = readingQuoteService.findByReadingId(readingId, member.getMemberId());
        // 인상 깊은 장면 및 사진 조회
        List<ReadingRecordDTO> readingRecords = readingRecordService.findByReadingId(readingId, member.getMemberId());

        model.addAttribute("readingSession", readingSession);
        model.addAttribute("readingNote", readingNote);
        model.addAttribute("readingQuotes", readingQuotes);
        model.addAttribute("readingRecords", readingRecords);
        return "reading/detail";
    }

    // 독서 시작
    @PostMapping("/start")
    public String startReading(@RequestParam Long editionId, @AuthenticationPrincipal CustomUserDetails loginUser) {
        MemberDTO member = loginUser.getMember();

        ReadingSessionDTO readingSession = new ReadingSessionDTO();
        readingSession.setMemberId(member.getMemberId());
        readingSession.setEditionId(editionId);
        readingSession.setStatus("READING");
        readingSession.setStartedAt(LocalDate.now());
        readingSessionService.createReadingSession(readingSession);

        return "redirect:/reading";
    }

    // 독서 완료
    @PostMapping("/{readingId}/complete")
    public String completeReading(@PathVariable Long readingId, @AuthenticationPrincipal CustomUserDetails loginUser) {
        MemberDTO member = loginUser.getMember();
        readingSessionService.completeReadingSession(readingId, member.getMemberId());
        return "redirect:/reading";
    }

    // 독서 중단
    @PostMapping("/{readingId}/stop")
    public String stopReading(@PathVariable Long readingId, @AuthenticationPrincipal CustomUserDetails loginUser) {
        MemberDTO member = loginUser.getMember();
        readingSessionService.stopReadingSession(readingId, member.getMemberId());
        return "redirect:/reading";
    }

    // 최종 감상 작성 및 수정 화면
    @GetMapping("/{readingId}/note/form")
    public String noteForm(@PathVariable Long readingId, @AuthenticationPrincipal CustomUserDetails loginUser, Model model) {
        MemberDTO member = loginUser.getMember();
        // 회원이 독서 세션인지 확인
        ReadingSessionDTO readingSession = readingSessionService.findReadingSessionById(readingId, member.getMemberId());
        if (readingSession == null) {
            return "redirect:/reading";
        }
        // 기존 최종 감상 조회
        ReadingNoteDTO readingNote = readingNoteService.findByReadingId(readingId, member.getMemberId());
        model.addAttribute("readingSession", readingSession);
        model.addAttribute("readingNote", readingNote);
        return "reading/note-form";
    }


    // 최종 감상 등록 및 수정
    @PostMapping("/{readingId}/note")
    public String saveNote(@PathVariable Long readingId, @RequestParam(required = false) String content,
                           @RequestParam(defaultValue = "PRIVATE") String visibility,
                           @AuthenticationPrincipal CustomUserDetails loginUser) {
        MemberDTO member = loginUser.getMember();
        // 회원의 독서 세션인지 확인
        ReadingSessionDTO readingSession = readingSessionService.findReadingSessionById(readingId, member.getMemberId());
        if (readingSession == null) {
            return "redirect:/reading";
        }
        // 필수값 확인
        if (content == null || content.isBlank()) {
            return "redirect:/reading/" + readingId + "/note/form?error=empty";
        }
        // 공개 범위 확인
        if (!"PUBLIC".equals(visibility) && !"PRIVATE".equals(visibility)) {
            return "redirect:/reading/" + readingId + "/note/form?error=visibility";
        }
        // 최종 감상 DTO 생성
        ReadingNoteDTO readingNote = new ReadingNoteDTO();
        readingNote.setReadingId(readingId);
        readingNote.setContent(content);
        readingNote.setVisibility(visibility);

        // 기존 감상이 있으면 수정, 없으면 등록
        ReadingNoteDTO savedNote = readingNoteService.findByReadingId(readingId, member.getMemberId());
        int result;
        if (savedNote == null) {
            result = readingNoteService.insertReadingNote(readingNote, member.getMemberId());
        } else {
            readingNote.setNoteId(savedNote.getNoteId());
            result = readingNoteService.updateReadingNote(readingNote, member.getMemberId());
        }
        // 저장 실패 확인
        if (result == 0) {
            return "redirect:/reading/" + readingId + "/note/form?error=save";
        }
        return "redirect:/reading/" + readingId;
    }


    // 독서 캘린더 조회
    @GetMapping("/calendar")
    public String readingCalendar(@RequestParam(required = false) Integer year,
                                  @RequestParam(required = false) Integer month,
                                  @AuthenticationPrincipal CustomUserDetails loginUser,
                                  Model model) {
        MemberDTO member = loginUser.getMember();
        // 조회할 월 설정
        YearMonth currentMonth;

        try {
            if (year != null && month != null) {
                currentMonth = YearMonth.of(year, month);
            } else {
                currentMonth = YearMonth.now();
            }
        } catch (DateTimeException e) {
            currentMonth = YearMonth.now();
        }

        // 해당 월의 시작일과 마지막 날
        LocalDate startDate = currentMonth.atDay(1);
        LocalDate endDate = currentMonth.atEndOfMonth();
        // 해당 월의 독서 세션 조회
        List<ReadingSessionDTO> calendarSessions = readingCalendarService.findCalendarSessions(member.getMemberId(), startDate, endDate);

        // 해당 월의 중간 독서 기록 조회
        LocalDate recordStartDate = startDate;
        LocalDate recordEndDate = currentMonth.plusMonths(1).atDay(1);

        List<ReadingRecordDTO> calendarRecords = readingCalendarService.findCalendarRecords(
                        member.getMemberId(), recordStartDate, recordEndDate);

        // 해당 월 1일 이전 또는 당일의 가장 가까운 일요일
        LocalDate firstCalendarDate = startDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        List<LocalDate> calendarDates = new ArrayList<>();

        for (int i = 0; i < 42; i++) {
            calendarDates.add(firstCalendarDate.plusDays(i));
        }

        // 화면에 전달
        model.addAttribute("currentMonth", currentMonth);
        model.addAttribute("previousMonth", currentMonth.minusMonths(1));
        model.addAttribute("nextMonth", currentMonth.plusMonths(1));
        model.addAttribute("calendarDates", calendarDates);
        model.addAttribute("calendarSessions", calendarSessions);
        model.addAttribute("calendarRecords", calendarRecords);
        model.addAttribute("today", LocalDate.now());

        return "reading/calendar";
    }


}
