package com.afterthepage.service;

import com.afterthepage.dto.ReadingNoteDTO;
import com.afterthepage.mapper.ReadingNoteMapper;
import com.afterthepage.mapper.ReadingSessionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReadingNoteService {

    private final ReadingNoteMapper readingNoteMapper;
    private final ReadingSessionMapper readingSessionMapper;

    // 최종 감상 조회
    @Transactional(readOnly = true)
    public ReadingNoteDTO findByReadingId(Long readingId, Long memberId) {
        // 회원의 독서 세션인지 확인
        if (readingSessionMapper.findReadingSessionById(readingId, memberId) == null) {
            return null;
        }
        return readingNoteMapper.findByReadingId(readingId);
    }

    // 최종 감상 등록
    @Transactional
    public int insertReadingNote(ReadingNoteDTO readingNote, Long memberId) {
        Long readingId = readingNote.getReadingId();

        // 회원의 독자 세션인지 확인
        if (readingSessionMapper.findReadingSessionById(readingId, memberId) == null) {
            return 0;
        }
        // 이미 최종 감상이 등록되어 있는지 확인
        if (readingNoteMapper.findByReadingId(readingId) != null) {
            return 0;
        }
        return readingNoteMapper.insertReadingNote(readingNote);
    }

    // 최종 감상 수정
    @Transactional
    public int updateReadingNote(ReadingNoteDTO readingNote, Long memberId) {
        Long readingId = readingNote.getReadingId();

        // 회원의 독서 세션인지 확인
        if (readingSessionMapper.findReadingSessionById(readingId, memberId) == null) {
            return 0;
        }
        // 해당 세션의 최종 감상인지 확인
        ReadingNoteDTO savedNote = readingNoteMapper.findByReadingId(readingId);
        if (savedNote == null || !savedNote.getNoteId().equals(readingNote.getNoteId())) {
            return 0;
        }
        return readingNoteMapper.updateReadingNote(readingNote);
    }

    // 최종 감상 삭제
    @Transactional
    public int deleteReadingNote(Long readingId, Long noteId, Long memberId) {
        // 회원의 독서 세션인지 확인
        if (readingSessionMapper.findReadingSessionById(readingId, memberId) == null) {
            return 0;
        }
        // 해당 세션의 최종 감상인지 확인
        ReadingNoteDTO savedNote = readingNoteMapper.findByReadingId(readingId);
        if (savedNote == null || !savedNote.getNoteId().equals(noteId)) {
            return 0;
        }
        return readingNoteMapper.deleteReadingNote(noteId);
    }

}
