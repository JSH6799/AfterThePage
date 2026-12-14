package com.afterthepage.service;

import com.afterthepage.dto.NoticeDTO;
import com.afterthepage.mapper.NoticeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NoticeService {

    private final NoticeMapper noticeMapper;

    // 관리자 전체 목록
    public List<NoticeDTO> findAllNotices() {
        return noticeMapper.findAllNotices();
    }

    // 관리자 상세 조회
    public NoticeDTO findNoticeById(Long noticeId) {
        NoticeDTO notice = noticeMapper.findNoticeById(noticeId);

        if (notice == null) {
            throw new IllegalArgumentException("존재하지 않는 공지사항입니다.");
        }

        return notice;
    }

    // 공지사항 등록
    @Transactional
    public void createNotice(NoticeDTO notice) {

        validateNotice(notice);

        if (notice.getIsPinned() == null) {
            notice.setIsPinned(false);
        }

        noticeMapper.insertNotice(notice);
    }

    // 공지사항 수정
    @Transactional
    public void updateNotice(NoticeDTO notice) {

        validateNotice(notice);
        NoticeDTO existing = findNoticeById(notice.getNoticeId());

        if (notice.getIsPinned() == null) {
            notice.setIsPinned(false);
        }

        noticeMapper.updateNotice(notice);
    }

    // 공개 여부 변경
    @Transactional
    public void updateNoticeEnabled(Long noticeId, boolean enabled) {

        findNoticeById(noticeId);
        noticeMapper.updateNoticeEnabled(noticeId, enabled);
    }

    // 회원용 공개 목록
    public List<NoticeDTO> findPublicNotices() {
        return noticeMapper.findPublicNotices();
    }

    // 회원용 공개 상세
    public NoticeDTO findPublicNoticeById(Long noticeId) {

        NoticeDTO notice = noticeMapper.findPublicNoticeById(noticeId);
        if (notice == null) {
            throw new IllegalArgumentException("존재하지 않거나 공개되지 않은 공지사항입니다.");
        }

        return notice;
    }

    // 입력값 검사
    private void validateNotice(NoticeDTO notice) {

        if (notice.getTitle() == null || notice.getTitle().isBlank()) {
            throw new IllegalArgumentException("공지사항 제목을 입력해 주세요.");
        }
        if (notice.getTitle().length() > 255) {
            throw new IllegalArgumentException("제목은 255자 이내로 입력해 주세요.");
        }
        if (notice.getContent() == null || notice.getContent().isBlank()) {
            throw new IllegalArgumentException("공지사항 내용을 입력해 주세요.");
        }
    }
}
