package com.afterthepage.mapper;

import com.afterthepage.dto.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BookMapper {

    // 도서 목록 조회
    List<BookListDTO> findBookList(@Param("search")BookSearchDTO search, @Param("offset") int offset);

    // 도서 검색 결과 개수 조회
    int countBooks(@Param("search") BookSearchDTO search);

    // 도서별 저자 목록 조회
    List<AuthorDTO> findAuthorsByBookId(@Param("bookId") Long bookId);

    // 도서별 태그 목록 조회
    List<TagDTO> findTagsByBookId(@Param("bookId") Long bookId);

    // 활성화 된 전체 태그 조회
    List<TagDTO> findEnabledTags();

    // 도서 상세 정보 조회
    BookDetailDTO findBookDetailById(@Param("bookId") Long bookId);

    // 도서별 판본 목록 조회
    List<BookEditionDTO> findEditionsByBookId(@Param("bookId") Long bookId);

    // 도서별 구매 링크 목록 조회
    List<BookPurchaseLinkDTO> findPurchaseLinksByBookId(@Param("bookId") Long bookId);

    // 회원별 내 서재 도서 목록 조회
    List<LibraryBookDTO> findLibraryBooksByMemberId(@Param("memberId") Long memberId,
                                                    @Param("search") LibrarySearchDTO search);

    // 내 서재에 도서 추가
    int insertLibraryBook(@Param("memberId") Long memberId, @Param("bookId") Long bookId, @Param("editionId") Long editionId);

    // 내 서재에서 도서 삭제
    int deleteLibraryBook(@Param("memberId") Long memberId, @Param("libraryId") Long libraryId);

    // 저자 목록 조회
    List<AuthorDTO> findAllAuthors();

    // 메인 추천 도서 조회
    List<BookListDTO> findRecommendedBooks();

    // 메인 인기 도서 조회
    List<BookListDTO> findPopularBooks();

    // 메인 인기 태그 조회
    List<TagDTO> findPopularTags();

}
