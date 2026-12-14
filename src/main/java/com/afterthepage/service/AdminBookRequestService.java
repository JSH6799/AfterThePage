package com.afterthepage.service;

import com.afterthepage.dto.AuthorDTO;
import com.afterthepage.dto.BookRequestDTO;
import com.afterthepage.mapper.AdminBookRequestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AdminBookRequestService {

    private final AdminBookRequestMapper requestMapper;

    // 전체 신청 목록 조회
    public List<BookRequestDTO> findAllRequests() {
        return requestMapper.findAllRequests();
    }

    // 신청 상세 조회
    public BookRequestDTO findRequest(Long requestId) {

        if (requestId == null) {
            return null;
        }

        BookRequestDTO request = requestMapper.findRequestById(requestId);

        if (request == null) {
            return null;
        }

        // 신청 저자명 조회
        request.setAuthorNames(requestMapper.findRequestAuthorNames(requestId));
        // 신청 태그명 조회
        request.setTagNames(requestMapper.findRequestTagNames(requestId));
        // 도서 등록에 사용할 태그 ID 조회
        request.setTagIds(requestMapper.findRequestTagIds(requestId));

        return request;
    }

    // 도서 신청 승인
    @Transactional
    public void approveRequest(Long requestId, Long adminId) {

        BookRequestDTO request = findRequest(requestId);

        if (request == null || !"PENDING".equals(request.getStatus())) {
            throw new IllegalStateException("처리할 수 없는 신청입니다.");
        }

        if (adminId == null) {
            throw new IllegalStateException("관리자 정보를 확인할 수 없습니다.");
        }

        // 1. 도서 기본 정보 등록
        int bookResult = requestMapper.insertBook(request);

        if (bookResult != 1 || request.getBookId() == null) {
            throw new IllegalStateException("도서 등록에 실패했습니다.");
        }

        // 2. 신청 저자명을 실제 저자 정보와 연결
        Set<Long> authorIds = new LinkedHashSet<>();

        if (request.getAuthorNames() != null) {

            for (String name : request.getAuthorNames()) {

                if (name == null || name.isBlank()) {
                    continue;
                }

                String authorName = name.trim();

                // 기존 저자 검색
                Long authorId = requestMapper.findAuthorIdByName(authorName);

                // 기존 저자가 없으면 신규 등록
                if (authorId == null) {

                    AuthorDTO author = new AuthorDTO();
                    author.setAuthorName(authorName);

                    int authorResult = requestMapper.insertAuthor(author);

                    if (authorResult != 1 || author.getAuthorId() == null) {
                        throw new IllegalStateException("저자 등록에 실패했습니다: " + authorName);
                    }
                    authorId = author.getAuthorId();
                }

                authorIds.add(authorId);
            }
        }

        // 도서와 저자 연결
        int sortOrder = 1;

        for (Long authorId : authorIds) {

            int result = requestMapper.insertBookAuthor(request.getBookId(), authorId, sortOrder++);

            if (result != 1) {
                throw new IllegalStateException("도서 저자 연결에 실패했습니다.");
            }
        }

        // 3. 도서와 태그 연결
        if (request.getTagIds() != null) {

            Set<Long> tagIds = new LinkedHashSet<>(request.getTagIds());

            for (Long tagId : tagIds) {

                if (tagId == null) {
                    continue;
                }

                int result = requestMapper.insertBookTag(request.getBookId(), tagId);

                if (result != 1) {
                    throw new IllegalStateException("태그 연결에 실패했습니다. 태그 ID: " + tagId);
                }
            }
        }

        // 4. 도서 판본 등록
        int editionResult = requestMapper.insertEdition(request);

        if (editionResult != 1 || request.getEditionId() == null) {
            throw new IllegalStateException("도서 판본 등록에 실패했습니다.");
        }

        // 5. 신청 승인 처리
        int approvalResult = requestMapper.updateRequestApproval(requestId, adminId);

        if (approvalResult != 1) {
            throw new IllegalStateException("이미 처리되었거나 승인할 수 없는 신청입니다.");
        }
    }

    // 도서 신청 반려
    @Transactional
    public void rejectRequest(Long requestId, String rejectReason, Long adminId) {

        if (rejectReason == null || rejectReason.isBlank()) {
            throw new IllegalArgumentException("반려 사유를 입력해 주세요.");
        }

        if (adminId == null) {
            throw new IllegalStateException("관리자 정보를 확인할 수 없습니다.");
        }

        BookRequestDTO request = findRequest(requestId);

        if (request == null || !"PENDING".equals(request.getStatus())) {
            throw new IllegalStateException("처리할 수 없는 신청입니다.");
        }

        int result = requestMapper.updateRequestRejection(requestId, adminId, rejectReason.trim());

        if (result != 1) {
            throw new IllegalStateException("이미 처리되었거나 반려할 수 없는 신청입니다.");
        }
    }
}
