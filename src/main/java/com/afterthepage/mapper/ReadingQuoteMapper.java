package com.afterthepage.mapper;

import com.afterthepage.dto.ReadingQuoteDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ReadingQuoteMapper {

    // 최종 감상에 등록된 인상 깊은 문장 목록 조회
    List<ReadingQuoteDTO> findByNoteId(@Param("noteId") Long noteId);

    // 인상 깊은 문장 등록
    int insertReadingQuote(ReadingQuoteDTO readingQuote);

    // 인상 깊은 문장 수정
    int updateReadingQuote(ReadingQuoteDTO readingQuote);

    // 인상 깊은 문장 삭제
    int deleteReadingQuote(@Param("quoteId") Long quoteId);

    // 최종 감상에 등록된 문장 전체 삭제
    int deleteByNoteId(@Param("noteId") Long noteId);

}
