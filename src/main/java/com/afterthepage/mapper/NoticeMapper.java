package com.afterthepage.mapper;

import com.afterthepage.dto.NoticeDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NoticeMapper {

    // 관리자 공지사항 전체 조회
    List<NoticeDTO> findAllNotices();

    // 관리자 공지사항 상세 조회
    NoticeDTO findNoticeById(@Param("noticeId") Long noticeId);

    // 공지사항 등록
    int insertNotice(NoticeDTO notice);

    // 공지사항 수정
    int updateNotice(NoticeDTO notice);

    // 공지사항 공개 여부 변경
    int updateNoticeEnabled(@Param("noticeId") Long noticeId, @Param("enabled") boolean enabled);

    // 회원용 공개 공지사항 목록 조회
    List<NoticeDTO> findPublicNotices();

    // 회원용 공개 공지사항 상세 조회
    NoticeDTO findPublicNoticeById(@Param("noticeId") Long noticeId);
}
