package com.afterthepage.service;

import com.afterthepage.dto.*;
import com.afterthepage.mapper.BookMapper;
import lombok.RequiredArgsConstructor;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookMapper bookMapper;
    private final FileStorageService fileStorageService;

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

    // 관리자 도서 상세 정보 저장
    @Transactional
    public void updateBookDetail(AdminBookEditDTO form, List<MultipartFile> coverFiles) {
        Long bookId = form.getBookId();
        if (bookId == null || bookMapper.findBookDetailById(bookId) == null) {
            throw new IllegalArgumentException("존재하지 않는 도서입니다.");
        }
        if (form.getTitle() == null || form.getTitle().isBlank()) {
            throw new IllegalArgumentException("도서명을 입력해주세요.");
        }
        if (form.getTitle().length() > 255) {
            throw new IllegalArgumentException("도서명은 255자 이내로 입력해주세요.");
        }

        // 삭제 전 기존 판본 정보 확보
        List<BookEditionDTO> oldEditions = bookMapper.findEditionsByBookId(bookId);
        List<String> newImagePaths = new ArrayList<>();
        List<String> oldImagePaths = new ArrayList<>();

        // 트랜잭션 롤백 시 새로 저장한 파일 정리
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (status != STATUS_COMMITTED) {
                            fileStorageService.deleteFiles(newImagePaths);
                        }
                    }
                }
        );

        // 도서 기본 정보 수정
        bookMapper.updateBookInfo(bookId, form.getTitle().trim(),
                form.getOriginalTitle() == null || form.getOriginalTitle().isBlank() ? null : form.getOriginalTitle().trim());

        // 저자 연결 변경
        bookMapper.deleteBookAuthors(bookId);

        if (form.getAuthorNames() != null) {
            Set<String> authorSet = new HashSet<>();
            int sortOrder = 1;

            for (String name : form.getAuthorNames()) {
                if (name == null || name.isBlank()) {
                    continue;
                }

                String authorName = name.trim();
                if (!authorSet.add(authorName)) {
                    continue;
                }

                Long authorId = bookMapper.findAuthorIdByName(authorName);
                if (authorId == null) {
                    bookMapper.insertAuthor(authorName);
                    authorId = bookMapper.findAuthorIdByName(authorName);
                }
                if (authorId == null) {
                    throw new RuntimeException("저자 저장에 실패했습니다.");
                }
                bookMapper.insertBookAuthor(bookId, authorId, sortOrder++);
            }
        }

        // 태그 연결 변경
        bookMapper.deleteBookTags(bookId);

        if (form.getTagIds() != null) {
            Set<Long> tagSet = new HashSet<>();
            for (Long tagId : form.getTagIds()) {
                if (tagId == null || !tagSet.add(tagId)) {
                    continue;
                }
                if (bookMapper.countEnabledTag(tagId) == 0) {
                    throw new IllegalArgumentException("사용할 수 없는 태그가 포함되어 있습니다.");
                }
                bookMapper.insertBookTag(bookId, tagId);
            }
        }

        // 삭제할 판본 처리
        if (form.getDeletedEditionIds() != null) {
            for (Long editionId : form.getDeletedEditionIds()) {
                if (editionId == null) {
                    continue;
                }
                if (bookMapper.countBookEdition(bookId, editionId) == 0) {
                    throw new IllegalArgumentException("잘못된 판본 정보입니다.");
                }
                // 서재에서 사용하는 판본은 삭제 불가
                if (bookMapper.countEditionInLibrary(editionId) > 0) {
                    throw new IllegalArgumentException(
                            "회원의 서재에서 사용 중인 판본은 삭제할 수 없습니다."
                    );
                }
                BookEditionDTO oldEdition = oldEditions.stream()
                        .filter(e -> editionId.equals(e.getEditionId()))
                        .findFirst()
                        .orElse(null);

                bookMapper.deletePurchaseLinksByEditionId(editionId);
                bookMapper.deleteBookEdition(bookId, editionId);

                if (oldEdition != null && oldEdition.getCoverImage() != null && !oldEdition.getCoverImage().isBlank()) {
                    String oldCover = oldEdition.getCoverImage();

                    if (oldCover.startsWith("/uploads/books/covers/")) {
                        oldImagePaths.add(oldCover.substring("/uploads/".length()));
                    }
                }
            }
        }

        // 판본 저장
        List<AdminBookEditionEditDTO> editions = form.getEditions();

        if (editions != null) {
            for (int i = 0; i < editions.size(); i++) {
                AdminBookEditionEditDTO item = editions.get(i);

                if (item == null) {
                    continue;
                }

                // 삭제 대상으로 지정한 판본은 건너뜀
                if (item.getEditionId() != null && form.getDeletedEditionIds() != null
                         && form.getDeletedEditionIds().contains(item.getEditionId())) {
                    continue;
                }

                if (item.getPublisher() == null || item.getPublisher().isBlank()) {
                    throw new IllegalArgumentException("판본의 출판사를 입력해주세요.");
                }

                if (!"PAPER".equals(item.getFormat()) && !"EBOOK".equals(item.getFormat())) {
                    throw new IllegalArgumentException("올바른 판본 형식이 아닙니다.");
                }

                BookEditionDTO edition = new BookEditionDTO();
                edition.setBookId(bookId);
                edition.setEditionId(item.getEditionId());
                edition.setIsbn(blankToNull(item.getIsbn()));
                edition.setPublisher(item.getPublisher().trim());
                edition.setTranslator(blankToNull(item.getTranslator()));
                edition.setPublishedAt(item.getPublishedAt());
                edition.setFormat(item.getFormat());
                edition.setDescription(blankToNull(item.getDescription()));

                String oldCover = null;

                if (item.getEditionId() != null) {
                    if (bookMapper.countBookEdition(bookId, item.getEditionId()) == 0) {
                        throw new IllegalArgumentException("잘못된 판본 정보입니다.");
                    }

                    oldCover = oldEditions.stream()
                            .filter(e -> item.getEditionId().equals(e.getEditionId()))
                            .map(BookEditionDTO::getCoverImage)
                            .filter(cover -> cover != null)
                            .findFirst()
                            .orElse(null);
                }

                // 기존 표지 유지
                edition.setCoverImage(oldCover);

                // 새 표지 이미지가 있으면 교체
                MultipartFile coverFile = coverFiles != null && coverFiles.size() > i ? coverFiles.get(i) : null;

                if (coverFile != null && !coverFile.isEmpty()) {
                    String newPath = fileStorageService.saveImage(coverFile, "books/covers");

                    newImagePaths.add(newPath);
                    edition.setCoverImage("/uploads/" + newPath);

                    if (oldCover != null && oldCover.startsWith("/uploads/books/covers/")) {
                        oldImagePaths.add(oldCover.substring("/uploads/".length()));
                    }
                }

                // 신규 판본
                if (item.getEditionId() == null) {
                    bookMapper.insertBookEdition(edition);
                } else {
                    bookMapper.updateBookEdition(bookId, edition);
                }

                Long editionId = edition.getEditionId();

                if (editionId == null) {
                    throw new RuntimeException("판본 저장에 실패했습니다.");
                }

                // 구매 링크 교체
                bookMapper.deletePurchaseLinksByEditionId(editionId);

                if (item.getPurchaseLinks() != null) {
                    for (AdminBookPurchaseLinkEditDTO linkItem : item.getPurchaseLinks()) {
                        if (linkItem == null
                                || linkItem.getStoreName() == null
                                || linkItem.getStoreName().isBlank()
                                || linkItem.getPurchaseUrl() == null
                                || linkItem.getPurchaseUrl().isBlank()) {
                            continue;
                        }

                        if (!"PAPER".equals(linkItem.getBookType()) && !"EBOOK".equals(linkItem.getBookType())) {
                            throw new IllegalArgumentException("올바르지 않은 구매 링크 형식입니다.");
                        }

                        BookPurchaseLinkDTO link = new BookPurchaseLinkDTO();
                        link.setEditionId(editionId);
                        link.setStoreName(linkItem.getStoreName().trim());
                        link.setBookType(linkItem.getBookType());
                        link.setPurchaseUrl(linkItem.getPurchaseUrl().trim());

                        bookMapper.insertPurchaseLink(link);
                    }
                }
            }
        }

        // DB 커밋 후 기존 표지 파일 삭제
        if (!oldImagePaths.isEmpty()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            fileStorageService.deleteFiles(oldImagePaths);
                        }
                    }
            );
        }
    }

    // 공백 문자열을 null로 변환
    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

}
