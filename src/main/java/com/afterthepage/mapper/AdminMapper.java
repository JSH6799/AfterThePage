package com.afterthepage.mapper;

import com.afterthepage.dto.AdminDashboardDTO;
import com.afterthepage.dto.AdminMemberDTO;
import com.afterthepage.dto.AdminMemberSearchDTO;
import com.afterthepage.dto.ReadingSessionDTO;
import com.afterthepage.dto.BookRequestDTO;
import com.afterthepage.dto.InquiryDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AdminMapper {

    // 관리자 대시보드 통계
    AdminDashboardDTO findDashboardStats();

    // 회원 목록 조회
    List<AdminMemberDTO> findAdminMembers(AdminMemberSearchDTO searchDTO);

    // 회원 수 조회
    long countAdminMembers(AdminMemberSearchDTO searchDTO);

    // 회원 활성화 상태 변경
    int updateMemberEnabled(@Param("memberId") Long memberId,
                            @Param("enabled") Boolean enabled);

    // 관리자 회원 상세 조회
    AdminMemberDTO findAdminMemberById(@Param("memberId") Long memberId);

    // 회원별 최근 독서 내역
    List<ReadingSessionDTO> findMemberReadingSessions(@Param("memberId") Long memberId);

    // 회원별 최근 도서 신청 내역
    List<BookRequestDTO> findMemberBookRequests(@Param("memberId") Long memberId);

    // 회원별 최근 문의 내역
    List<InquiryDTO> findMemberInquiries(@Param("memberId") Long memberId);

}
