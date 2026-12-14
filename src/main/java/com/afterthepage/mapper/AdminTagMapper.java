package com.afterthepage.mapper;

import com.afterthepage.dto.TagDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AdminTagMapper {

    // 전체 승인 태그 조회
    List<TagDTO> findAllTags();

    // 태그 제안 조회
    List<TagDTO> findPendingTagProposals();

    // 회원별 제안 내역 조회
    List<TagDTO> findMyTagProposals(@Param("memberId") Long memberId);

    // 회원 태그 제안 등록
    int insertTagProposal(TagDTO tag);

    // 반려된 태그 재신청
    int updateRejectedTagProposal(TagDTO tag);

    // 제안 승인 및 반려
    int updateTagProposalStatus(@Param("tagId") Long tagId,
                                @Param("status") String status,
                                @Param("rejectReason") String rejectReason);

    // 태그명 중복 확인
    int countTagName(@Param("tagName") String tagName,
                     @Param("excludeTagId") Long excludeTagId);

    // 태그 등록
    int insertTag(TagDTO tag);

    // 태그 수정
    int updateTag(TagDTO tag);

    // 태그 활성화 및 비활성화
    int updateTagEnabled(@Param("tagId") Long tagId,
                         @Param("enabled") Boolean enabled);
}
