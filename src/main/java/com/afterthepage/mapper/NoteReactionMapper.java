package com.afterthepage.mapper;

import com.afterthepage.dto.ReactionDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NoteReactionMapper {

    // 특정 감상의 공감 목록 조회
    List<ReactionDTO> findByNoteId(@Param("noteId") Long noteId);

    // 회원의 공감 여부 조회
    ReactionDTO findByMember(@Param("noteId") Long noteId, @Param("memberId") Long memberId);

    // 공감 등록
    int insertReaction(ReactionDTO reaction);

    // 공감 이모지 변경
    int updateReaction(ReactionDTO reaction);

    // 공감 취소
    int deleteReaction(@Param("noteId") Long noteId,@Param("memberId") Long memberId);
}
