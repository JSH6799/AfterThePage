package com.afterthepage.mapper;

import com.afterthepage.dto.ReadingNoteDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ReadingNoteMapper {

    // 독서 세션 최종 감상 조회
    ReadingNoteDTO findByReadingId(@Param("readingId") Long readingId);

    // 최종 감상 등록
    int insertReadingNote(ReadingNoteDTO readingNote);

    // 최종 감상 수정
    int updateReadingNote(ReadingNoteDTO readingNote);

    // 최종 감상 삭제
    int deleteReadingNote(@Param("noteId") Long noteId);

}
