package com.afterthepage.service;

import com.afterthepage.dto.*;
import com.afterthepage.mapper.BookMapper;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookMapper bookMapper;

    // 도서 목록 조회
    public List<BookListDTO> findBookList(BookSearchDTO search) {
        // 페이지 기본값 설정
        if (search.getPage() < 1) {
            search.setPage(1);
        }
        // 페이지 당 도서 수 기본값 설정
        if (search.getPageSize() < 1) {
            search.setPageSize(15);
        }
        // 조회 시작 시 위치 계산
        int offset = (search.getPage() - 1) * search.getPageSize();
        return bookMapper.findBookList(search, offset);
    }

    // 검색 결과 전체 개수 조회
    public int countBooks(BookSearchDTO search) {
        return bookMapper.countBooks(search);
    }

    // 전체 페이지 수 계산
    public int calculateTotalPages(int totalCount, int pageSize) {
        if (pageSize < 1) {
            return 0;
        }
        return  (int) Math.ceil((double) totalCount / pageSize);
    }

    // 활성화 된 전체 태그 조회
    public List<TagDTO> findEnabledTage() {
        return bookMapper.findEnabledTags();
    }

    // 도서 상세 정보 조회
    public BookDetailDTO findBookDetail(Long bookId) {
        BookDetailDTO book = bookMapper.findBookDetailById(bookId);
        if (book == null) {
            return null;
        }

        // 판본별 구매 링크 구분
        List<BookPurchaseLinkDTO> purchaseLinks = book.getPurchaseLinks();
        for (BookEditionDTO edition : book.getEditions()) {
            List<BookPurchaseLinkDTO> editionLinks = purchaseLinks.stream()
                    .filter(link -> link.getEditionId().equals(edition.getEditionId())).toList();
            edition.setPurchaseLinks(editionLinks);
        }

        return book;
    }

    // 내 서재 목록 조회
    public List<LibraryBookDTO> findLibraryBooksByMemberId(@Param("memberId") Long memberId, @Param("search") LibrarySearchDTO search) {
        return bookMapper.findLibraryBooksByMemberId(memberId, search);
    }

    // 검색 조건 없이 내 서재 목록 조회
    public List<LibraryBookDTO> findLibraryBooksByMemberId(Long memberId) {
        return bookMapper.findLibraryBooksByMemberId(memberId, new LibrarySearchDTO());
    }

    // 내 서재에 도서 추가
    public boolean addBookToLibrary(Long memberId, Long bookId, Long editionId) {
        return bookMapper.insertLibraryBook(memberId, bookId, editionId) > 0;
    }

    // 내 서재에서 도서 삭제
    public void deleteLibraryBook(Long memberId, Long libraryId) {
        bookMapper.deleteLibraryBook(memberId, libraryId);
    }

}
