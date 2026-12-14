package com.afterthepage.mapper;

import com.afterthepage.dto.AuthorDTO;
import com.afterthepage.dto.BookRequestDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AdminBookRequestMapper {

    // 도서 신청 등록
    int insertRequest(BookRequestDTO request);

    // 신청 목록 조회
    List<BookRequestDTO> findAllRequests();

    // 신청 상세 조회
    BookRequestDTO findRequestById(@Param("requestId") Long requestId);

    // 신청 저자 등록
    int insertRequestAuthor(@Param("requestId") Long requestId,
                            @Param("authorName") String authorName,
                            @Param("sortOrder") int sortOrder);

    // 기존 저자 ID로 저자명 조회
    String findAuthorNameById(@Param("authorId") Long authorId);

    // 신청 태그 등록
    int insertRequestTag(@Param("requestId") Long requestId,
                         @Param("tagId") Long tagId);

    // 신청 저자명 조회
    List<String> findRequestAuthorNames(@Param("requestId") Long requestId);

    // 신청 태그명 조회
    List<String> findRequestTagNames(@Param("requestId") Long requestId);

    // 신청 승인 및 반려 처리
    int updateRequestApproval(@Param("requestId") Long requestId,
                              @Param("reviewedBy") Long reviewedBy);

    int updateRequestRejection(@Param("requestId") Long requestId,
                               @Param("reviewedBy") Long reviewedBy,
                               @Param("rejectReason") String rejectReason);

    // 도서 등록
    int insertBook(BookRequestDTO request);

    Long findAuthorIdByName(@Param("authorName") String authorName);

    int insertAuthor(AuthorDTO author);

    int insertBookAuthor(@Param("bookId") Long bookId,
                         @Param("authorId") Long authorId,
                         @Param("sortOrder") int sortOrder);

    int insertBookTag(@Param("bookId") Long bookId,
                      @Param("tagId") Long tagId);

    int insertEdition(BookRequestDTO request);

    // 기존 구매 링크 등록 메서드 유지
    int insertPurchaseLink(BookRequestDTO request);

    List<Long> findRequestTagIds(@Param("requestId") Long requestId);

    // 회원별 도서 신청 내역 조회
    List<BookRequestDTO> findMyRequests(@Param("memberId") Long memberId);

}
