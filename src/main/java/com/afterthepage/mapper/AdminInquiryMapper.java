package com.afterthepage.mapper;

import com.afterthepage.dto.InquiryDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AdminInquiryMapper {

    // 전체 문의 목록 조회
    List<InquiryDTO> findAllInquiries();

    // 문의 상태별 목록 조회
    List<InquiryDTO> findInquiriesByStatus(
            @Param("status") String status
    );

    // 문의 상세 조회
    InquiryDTO findInquiryById(
            @Param("inquiryId") Long inquiryId
    );

    // 관리자 답변 등록
    int insertInquiryReply(InquiryDTO inquiry);

    // 관리자 답변 수정
    int updateInquiryReply(InquiryDTO inquiry);

    // 문의 상태 변경
    int updateInquiryStatus(
            @Param("inquiryId") Long inquiryId,
            @Param("status") String status
    );

    // 문의 표시 여부 변경
    int updateInquiryEnabled(
            @Param("inquiryId") Long inquiryId,
            @Param("enabled") Boolean enabled
    );
}
