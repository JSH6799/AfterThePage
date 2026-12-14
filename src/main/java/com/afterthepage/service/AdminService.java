package com.afterthepage.service;

import com.afterthepage.dto.AdminDashboardDTO;
import com.afterthepage.dto.AdminMemberDTO;
import com.afterthepage.dto.AdminMemberSearchDTO;
import com.afterthepage.dto.ReadingSessionDTO;
import com.afterthepage.dto.BookRequestDTO;
import com.afterthepage.dto.InquiryDTO;
import com.afterthepage.mapper.AdminMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminMapper adminMapper;

    // 관리자 대시보드 통계 조회
    public AdminDashboardDTO getDashboardStats() {
        return adminMapper.findDashboardStats();
    }

    // 회원 목록 조회
    public List<AdminMemberDTO> findAdminMembers(AdminMemberSearchDTO searchDTO) {
        return adminMapper.findAdminMembers(searchDTO);
    }

    // 회원 수 조회
    public long countAdminMembers(AdminMemberSearchDTO searchDTO) {
        return adminMapper.countAdminMembers(searchDTO);
    }

    // 회원 활성화 상태 변경
    public boolean updateMemberEnabled(Long targetMemberId, Boolean enabled, Long currentMemberId) {
        // 관리자 본인의 계정은 변경할 수 없음
        if (targetMemberId.equals(currentMemberId)) {
            return false;
        }

        return adminMapper.updateMemberEnabled(targetMemberId, enabled) > 0;
    }

    // 관리자 회원 상세 조회
    public AdminMemberDTO findAdminMemberById(Long memberId) {
        return adminMapper.findAdminMemberById(memberId);
    }

    // 회원별 최근 독서 내역
    public List<ReadingSessionDTO> findMemberReadingSessions(Long memberId) {
        return adminMapper.findMemberReadingSessions(memberId);
    }

    // 회원별 최근 도서 신청 내역
    public List<BookRequestDTO> findMemberBookRequests(Long memberId) {
        return adminMapper.findMemberBookRequests(memberId);
    }

    // 회원별 최근 문의 내역
    public List<InquiryDTO> findMemberInquiries(Long memberId) {
        return adminMapper.findMemberInquiries(memberId);
    }

}
