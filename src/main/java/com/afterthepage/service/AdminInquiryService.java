package com.afterthepage.service;

import com.afterthepage.dto.InquiryDTO;
import com.afterthepage.mapper.AdminInquiryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminInquiryService {

    private final AdminInquiryMapper inquiryMapper;

    // 전체 문의 목록
    public List<InquiryDTO> findAllInquiries() {
        return inquiryMapper.findAllInquiries();
    }

    // 상태별 문의 목록
    public List<InquiryDTO> findInquiriesByStatus(String status) {

        if (!"WAITING".equals(status) && !"ANSWERED".equals(status)) {
            throw new IllegalArgumentException("문의 상태가 올바르지 않습니다.");
        }

        return inquiryMapper.findInquiriesByStatus(status);
    }

    // 문의 상세 조회
    public InquiryDTO findInquiryById(Long inquiryId) {

        if (inquiryId == null) {
            throw new IllegalArgumentException("문의 정보가 올바르지 않습니다.");
        }

        InquiryDTO inquiry = inquiryMapper.findInquiryById(inquiryId);

        if (inquiry == null) {
            throw new IllegalArgumentException("문의를 찾을 수 없습니다.");
        }

        return inquiry;
    }

    // 관리자 답변 등록 및 수정
    @Transactional
    public void saveInquiryReply(Long inquiryId, Long adminId, String replyContent) {

        if (inquiryId == null || adminId == null) {
            throw new IllegalArgumentException("문의 정보가 올바르지 않습니다.");
        }

        if (replyContent == null || replyContent.isBlank()) {
            throw new IllegalArgumentException("답변 내용을 입력해 주세요.");
        }

        replyContent = replyContent.trim();

        InquiryDTO inquiry = findInquiryById(inquiryId);

        inquiry.setAdminId(adminId);
        inquiry.setReplyContent(replyContent);

        int result;

        if (inquiry.getReplyId() == null) {
            // 기존 답변이 없는 경우 등록
            result = inquiryMapper.insertInquiryReply(inquiry);
        } else {
            // 기존 답변이 있는 경우 수정 및 재활성화
            result = inquiryMapper.updateInquiryReply(inquiry);
        }

        if (result != 1) {
            throw new IllegalStateException("문의 답변 처리에 실패했습니다.");
        }

        // 답변 등록 후 문의 상태 변경
        int statusResult = inquiryMapper.updateInquiryStatus(inquiryId, "ANSWERED");

        if (statusResult != 1) {
            throw new IllegalStateException("문의 상태 변경에 실패했습니다.");
        }
    }

    // 문의 표시 여부 변경
    @Transactional
    public void updateInquiryEnabled(Long inquiryId, Boolean enabled) {

        if (inquiryId == null || enabled == null) {
            throw new IllegalArgumentException("문의 정보가 올바르지 않습니다.");
        }

        int result = inquiryMapper.updateInquiryEnabled(inquiryId, enabled);

        if (result != 1) {
            throw new IllegalStateException("문의 상태 변경에 실패했습니다.");
        }
    }
}
