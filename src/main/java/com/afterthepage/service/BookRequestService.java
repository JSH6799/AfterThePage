package com.afterthepage.service;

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
public class BookRequestService {

    private final AdminBookRequestMapper requestMapper;

    // 도서 신청 등록
    @Transactional
    public void submitRequest(BookRequestDTO request) {

        // 신청 상태 초기화
        request.setStatus("PENDING");

        // 1. 기본 신청 정보 저장
        int result = requestMapper.insertRequest(request);

        if (result != 1 || request.getRequestId() == null) {
            throw new IllegalStateException("도서 신청 저장에 실패했습니다.");
        }

        // 2. 기존 저자와 신규 저자 이름 통합
        Set<String> authorNames = new LinkedHashSet<>();

        // 기존 저자 ID로 저자명 조회
        if (request.getAuthorIds() != null) {
            for (Long authorId : request.getAuthorIds()) {

                if (authorId == null) {
                    continue;
                }

                String authorName = requestMapper.findAuthorNameById(authorId);

                if (authorName == null || authorName.isBlank()) {
                    throw new IllegalStateException("선택한 저자 정보를 찾을 수 없습니다.");
                }

                authorNames.add(authorName.trim());
            }
        }

        // 신규 저자명 추가
        if (request.getNewAuthorNames() != null) {
            for (String authorName : request.getNewAuthorNames()) {
                if (authorName != null && !authorName.isBlank()) {
                    authorNames.add(authorName.trim());
                }
            }
        }

        // 3. 신청 저자 저장
        int sortOrder = 1;

        for (String authorName : authorNames) {
            int authorResult = requestMapper.insertRequestAuthor(request.getRequestId(), authorName, sortOrder);

            if (authorResult != 1) {
                throw new IllegalStateException("신청 저자 저장에 실패했습니다.");
            }
            sortOrder++;
        }

        // 4. 신청 태그 저장
        if (request.getTagIds() != null) {
            Set<Long> tagIds = new LinkedHashSet<>(request.getTagIds());

            for (Long tagId : tagIds) {

                if (tagId == null) {
                    continue;
                }

                int tagResult = requestMapper.insertRequestTag(
                        request.getRequestId(),
                        tagId
                );

                if (tagResult != 1) {
                    throw new IllegalStateException("선택한 태그를 저장할 수 없습니다.");
                }
            }
        }
    }

    // 회원별 도서 신청 내역 조회
    public List<BookRequestDTO> findMyRequests(Long memberId) {
        if (memberId == null) {
            throw new IllegalArgumentException("회원 정보를 확인할 수 없습니다.");
        }
        return requestMapper.findMyRequests(memberId);
    }

}
