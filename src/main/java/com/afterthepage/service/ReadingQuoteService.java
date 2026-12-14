package com.afterthepage.service;

import com.afterthepage.dto.ReadingNoteDTO;
import com.afterthepage.dto.ReadingQuoteDTO;
import com.afterthepage.mapper.ReadingNoteMapper;
import com.afterthepage.mapper.ReadingQuoteMapper;
import com.afterthepage.mapper.ReadingSessionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReadingQuoteService {

    private final ReadingQuoteMapper readingQuoteMapper;
    private final ReadingNoteMapper readingNoteMapper;
    private final ReadingSessionMapper readingSessionMapper;

    // 인상 깊은 문장 목록 조회
    @Transactional(readOnly = true)
    public List<ReadingQuoteDTO> findByReadingId(Long readingId, Long memberId) {
        // 회원의 독서 세션인지 확인
        if (readingSessionMapper.findReadingSessionById(readingId, memberId) == null) {
            return List.of();
        }
        // 해당 세션의 최종 감상 조회
        ReadingNoteDTO note = readingNoteMapper.findByReadingId(readingId);
        if (note == null) {
            return List.of();
        }
        return readingQuoteMapper.findByNoteId(note.getNoteId());
    }

    // 인상 깊은 문장 등록
    @Transactional
    public int insertReadingQuote(ReadingQuoteDTO readingQuote, Long readingId, Long memberId) {
        // 회원의 독서 세션인지 확인
        if (readingSessionMapper.findReadingSessionById(readingId, memberId) == null) {
            return 0;
        }
        // 해당 세션의 최종 감상 조회
        ReadingNoteDTO note = readingNoteMapper.findByReadingId(readingId);
        if (note == null || !note.getNoteId().equals(readingQuote.getNoteId())) {
            return 0;
        }
        return readingQuoteMapper.insertReadingQuote(readingQuote);
    }

    // 인상 깊은 문장 수정
    @Transactional
    public int updateReadingQuote(ReadingQuoteDTO readingQuote, Long readingId, Long memberId) {
        // 회원의 독서 세션인지 확인
        if (readingSessionMapper.findReadingSessionById(readingId, memberId) == null) {
            return 0;
        }
        // 해당 세션의 최종 감상 조회
        ReadingNoteDTO note = readingNoteMapper.findByReadingId(readingId);
        if (note == null || !note.getNoteId().equals(readingQuote.getNoteId())) {
            return 0;
        }
        // 해당 문장이 실제 최종 감상에 속하는지 확인
        List<ReadingQuoteDTO> quotes = readingQuoteMapper.findByNoteId(note.getNoteId());
        boolean isMyQuote = quotes.stream().anyMatch(quote -> quote.getQuoteId().equals(readingQuote.getQuoteId()));
        if (!isMyQuote) {
            return 0;
        }
        return readingQuoteMapper.updateReadingQuote(readingQuote);
    }

    // 인상 깊은 문장 삭제
    @Transactional
    public int deleteReadingQuote(Long quoteId, Long readingId, Long memberId) {
        // 회원의 독서 세션인지 확인
        if (readingSessionMapper.findReadingSessionById(readingId, memberId) == null) {
            return 0;
        }
        // 해당 세션의 최종 감상 조회
        ReadingNoteDTO note = readingNoteMapper.findByReadingId(readingId);
        if (note == null) {
            return 0;
        }
        // 해당 문장이 실제 최종 감상에 속하는지 확인
        List<ReadingQuoteDTO> quotes = readingQuoteMapper.findByNoteId(note.getNoteId());
        boolean isMyQuote = quotes.stream().anyMatch(quote -> quote.getQuoteId().equals(quoteId));
        if (!isMyQuote) {
            return 0;
        }
        return readingQuoteMapper.deleteReadingQuote(quoteId);
    }

}
