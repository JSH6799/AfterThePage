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

    // 도서 기본 정보 수정
    int updateBookInfo(@Param("bookId") Long bookId,
                       @Param("title") String title,
                       @Param("originalTitle") String originalTitle);

    // 저자 ID 조회
    Long findAuthorIdByName(@Param("authorName") String authorName);

    // 저자 추가
    int insertAuthor(@Param("authorName") String authorName);

    // 도서 저자 연결 전체 삭제
    int deleteBookAuthors(@Param("bookId") Long bookId);

    // 도서 저자 연결 추가
    int insertBookAuthor(@Param("bookId") Long bookId,
                         @Param("authorId") Long authorId,
                         @Param("sortOrder") int sortOrder);

    // 도서 태그 연결 전체 삭제
    int deleteBookTags(@Param("bookId") Long bookId);

    // 활성화된 태그인지 확인
    int countEnabledTag(@Param("tagId") Long tagId);

    // 도서 태그 연결 추가
    int insertBookTag(@Param("bookId") Long bookId,
                      @Param("tagId") Long tagId);

    // 판본 추가
    int insertBookEdition(BookEditionDTO edition);

    // 판본 수정
    int updateBookEdition(@Param("bookId") Long bookId,
                          @Param("edition") BookEditionDTO edition);

    // 판본이 해당 도서에 속하는지 확인
    int countBookEdition(@Param("bookId") Long bookId,
                         @Param("editionId") Long editionId);

    // 판본이 서재에서 사용 중인지 확인
    int countEditionInLibrary(@Param("editionId") Long editionId);

    // 판본 구매 링크 전체 삭제
    int deletePurchaseLinksByEditionId(@Param("editionId") Long editionId);

    // 구매 링크 추가
    int insertPurchaseLink(BookPurchaseLinkDTO link);

    // 판본 삭제
    int deleteBookEdition(@Param("bookId") Long bookId,
                          @Param("editionId") Long editionId);

}
