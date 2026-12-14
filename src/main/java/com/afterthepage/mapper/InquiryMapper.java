package com.afterthepage.mapper;

import com.afterthepage.dto.InquiryDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface InquiryMapper {

    // 회원 문의 등록
    int insertInquiry(InquiryDTO inquiry);

    // 회원 본인의 문의 목록 조회
    List<InquiryDTO> findMyInquiries(@Param("memberId") Long memberId);

    // 회원 본인의 문의 상세 조회
    InquiryDTO findMyInquiryById(@Param("inquiryId") Long inquiryId,
                                 @Param("memberId") Long memberId);
}
