package com.afterthepage.controller;

import com.afterthepage.dto.*;
import com.afterthepage.security.CustomUserDetails;
import com.afterthepage.service.ReadingRecordService;
import com.afterthepage.service.ReadingSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/reading")
public class ReadingRecordController {

    private final ReadingRecordService readingRecordService;
    private final ReadingSessionService readingSessionService;

    // 중간 독서 기록 작성 화면
    @GetMapping("/{readingId}/records/new")
    public String recordForm(@PathVariable Long readingId,
                             @RequestParam(required = false)
                             @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate recordDate,
                             @AuthenticationPrincipal CustomUserDetails loginUser,
                             Model model) {

        Long memberId = loginUser.getMember().getMemberId();

        ReadingSessionDTO readingSession = readingSessionService.findReadingSessionById(readingId, memberId);

        if (readingSession == null) {
            return "redirect:/reading";
        }

        if (recordDate == null) {
            recordDate = LocalDate.now();
        }

        model.addAttribute("readingSession", readingSession);
        model.addAttribute("readingRecord", null);
        model.addAttribute("recordDate", recordDate);

        return "reading/record-form";
    }

    // 중간 독서 기록 수정 화면
    @GetMapping("/records/{recordId}/edit")
    public String recordEditForm(@PathVariable Long recordId,
                                 @AuthenticationPrincipal CustomUserDetails loginUser,
                                 Model model) {

        Long memberId = loginUser.getMember().getMemberId();

        ReadingRecordDTO readingRecord = readingRecordService.findByRecordId(recordId, memberId);

        if (readingRecord == null) {
            return "redirect:/reading";
        }

        ReadingSessionDTO readingSession = readingSessionService.findReadingSessionById(readingRecord.getReadingId(), memberId);

        if (readingSession == null) {
            return "redirect:/reading";
        }

        model.addAttribute("readingSession", readingSession);
        model.addAttribute("readingRecord", readingRecord);
        model.addAttribute("recordDate", readingRecord.getRecordDate());

        return "reading/record-form";
    }

    // 중간 독서 기록 등록 및 수정
    @PostMapping("/records/save")
    public String saveRecord(@RequestParam Long readingId,
                             @RequestParam(required = false) Long recordId,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate recordDate,
                             @RequestParam(required = false) String content,
                             @RequestParam(required = false) Integer pageNumber,
                             @RequestParam(defaultValue = "PRIVATE") String visibility,
                             @RequestParam(required = false) List<Long> deleteImageIds,
                             @RequestParam(required = false) List<MultipartFile> files,
                             @AuthenticationPrincipal CustomUserDetails loginUser) {

        Long memberId = loginUser.getMember().getMemberId();

        String redirectUrl = recordId == null
                ? "redirect:/reading/" + readingId + "/records/new?recordDate=" + recordDate
                : "redirect:/reading/records/" + recordId + "/edit";

        ReadingSessionDTO readingSession = readingSessionService.findReadingSessionById(readingId, memberId);

        if (readingSession == null) {
            return "redirect:/reading";
        }

        if (recordDate == null) {
            return redirectUrl + "&error=date";
        }

        if (pageNumber != null && pageNumber < 1) {
            return redirectUrl + "&error=page";
        }

        if (!"PUBLIC".equals(visibility) && !"PRIVATE".equals(visibility)) {
            return redirectUrl + "&error=visibility";
        }

        // 실제 선택된 이미지 파일만 필터링
        List<MultipartFile> validFiles = files == null ? List.of() : files.stream()
                .filter(file -> file != null && !file.isEmpty())
                .toList();

        ReadingRecordDTO record = new ReadingRecordDTO();
        record.setReadingId(readingId);
        record.setRecordDate(recordDate);
        record.setContent(content);
        record.setPageNumber(pageNumber);
        record.setVisibility(visibility);

        try {
            int result;
            if (recordId == null) {
                // 신규 등록은 내용 또는 사진 중 하나 이상 필요
                if ((content == null || content.isBlank()) && validFiles.isEmpty()) {
                    return redirectUrl + "&error=empty";
                }
                result = readingRecordService.insertReadingRecord(record, memberId, validFiles);
            } else {
                ReadingRecordDTO savedRecord = readingRecordService.findByRecordId(recordId, memberId);
                if (savedRecord == null || !savedRecord.getReadingId().equals(readingId)) {
                    return "redirect:/reading";
                }

                record.setRecordId(recordId);
                // 삭제 예정 사진을 제외한 기존 사진 수 계산
                int remainingImages = savedRecord.getImages().size();
                if (deleteImageIds != null) {
                    remainingImages -= (int) savedRecord.getImages().stream()
                            .filter(image -> deleteImageIds.contains(image.getRecordImageId()))
                            .count();
                }

                remainingImages += validFiles.size();

                // 수정 후에도 내용 또는 사진이 하나 이상 필요
                if ((content == null || content.isBlank()) && remainingImages <= 0) {
                    return redirectUrl + "?error=empty";
                }

                result = readingRecordService.updateReadingRecord(record, memberId, deleteImageIds, validFiles);
            }

            if (result == 0) {
                return redirectUrl + "?error=save";
            }
        } catch (IllegalArgumentException e) {
            return redirectUrl + "?error=file";
        }

        return redirectToCalendar(recordDate);
    }

    // 중간 독서 기록 삭제
    @PostMapping("/records/{recordId}/delete")
    public String deleteRecord(@PathVariable Long recordId,
                               @AuthenticationPrincipal CustomUserDetails loginUser) {

        Long memberId = loginUser.getMember().getMemberId();
        ReadingRecordDTO record = readingRecordService.findByRecordId(recordId, memberId);

        if (record == null) {
            return "redirect:/reading";
        }

        LocalDate recordDate = record.getRecordDate();

        if (recordDate == null) {
            recordDate = LocalDate.now();
        }

        readingRecordService.deleteReadingRecord(recordId, memberId);

        return redirectToCalendar(recordDate);
    }

    // 기록 날짜가 포함된 월의 캘린더로 이동
    private String redirectToCalendar(LocalDate recordDate) {

        YearMonth yearMonth = YearMonth.from(recordDate);

        return "redirect:/reading/calendar?year=" + yearMonth.getYear() + "&month=" + yearMonth.getMonthValue();
    }
}
