package com.afterthepage.service;

import com.afterthepage.dto.InquiryDTO;
import com.afterthepage.mapper.InquiryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InquiryService {

    private final InquiryMapper inquiryMapper;

    // 문의 등록
    @Transactional
    public void insertInquiry(Long memberId, String title, String content) {

        if (memberId == null) {
            throw new IllegalArgumentException("회원 정보가 올바르지 않습니다.");
        }

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("문의 제목을 입력해 주세요.");
        }

        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("문의 내용을 입력해 주세요.");
        }

        if (title.trim().length() > 255) {
            throw new IllegalArgumentException("문의 제목은 255자 이하로 입력해 주세요.");
        }

        InquiryDTO inquiry = new InquiryDTO();
        inquiry.setMemberId(memberId);
        inquiry.setTitle(title.trim());
        inquiry.setContent(content.trim());

        int result = inquiryMapper.insertInquiry(inquiry);

        if (result != 1) {
            throw new IllegalStateException("문의 등록에 실패했습니다.");
        }
    }

    // 내 문의 목록
    public List<InquiryDTO> findMyInquiries(Long memberId) {
        return inquiryMapper.findMyInquiries(memberId);
    }

    // 내 문의 상세
    public InquiryDTO findMyInquiryById(Long inquiryId, Long memberId) {

        if (inquiryId == null || memberId == null) {
            throw new IllegalArgumentException("문의 정보가 올바르지 않습니다.");
        }

        InquiryDTO inquiry = inquiryMapper.findMyInquiryById(inquiryId, memberId);

        if (inquiry == null) {
            throw new IllegalArgumentException("문의를 찾을 수 없습니다.");
        }

        return inquiry;
    }
}
