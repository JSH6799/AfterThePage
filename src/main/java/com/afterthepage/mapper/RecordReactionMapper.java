package com.afterthepage.mapper;

import com.afterthepage.dto.ReactionDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RecordReactionMapper {

    // 특정 장면의 공감 목록 조회
    List<ReactionDTO> findByRecordId(@Param("recordId") Long recordId);

    // 회원의 공감 여부 조회
    ReactionDTO findByMember(@Param("recordId") Long recordId,@Param("memberId") Long memberId);

    // 공감 등록
    int insertReaction(ReactionDTO reaction);

    // 공감 이모지 변경
    int updateReaction(ReactionDTO reaction);

    // 공감 취소
    int deleteReaction(@Param("recordId") Long recordId,@Param("memberId") Long memberId);
}
