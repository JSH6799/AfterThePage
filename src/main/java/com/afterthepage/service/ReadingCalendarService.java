package com.afterthepage.service;

import com.afterthepage.dto.ReadingRecordDTO;
import com.afterthepage.dto.ReadingSessionDTO;
import com.afterthepage.mapper.ReadingRecordMapper;
import com.afterthepage.mapper.ReadingSessionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReadingCalendarService {

    private final ReadingSessionMapper readingSessionMapper;
    private final ReadingRecordMapper readingRecordMapper;

    // 해당 월에 진행된 독서 세션 조회
    public List<ReadingSessionDTO> findCalendarSessions(Long memberId, LocalDate startDate, LocalDate endDate) {
        return readingSessionMapper.findCalendarSessionsByMemberId(
                memberId, startDate, endDate
        );
    }

    // 해당 월에 작성한 중간 독서 기록 조회
    public List<ReadingRecordDTO> findCalendarRecords(Long memberId, LocalDate startDate, LocalDate endDate) {
        return readingRecordMapper.findCalendarRecordsByMemberId(memberId, startDate, endDate);
    }
}
