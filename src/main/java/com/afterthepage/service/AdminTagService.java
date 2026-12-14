package com.afterthepage.service;

import com.afterthepage.dto.TagDTO;
import com.afterthepage.mapper.AdminTagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminTagService {

    private final AdminTagMapper tagMapper;

    // 전체 태그 목록 조회
    public List<TagDTO> findAllTags() {
        return tagMapper.findAllTags();
    }

    // 대기 중인 태그 제안 조회
    public List<TagDTO> findPendingTagProposals() {
        return tagMapper.findPendingTagProposals();
    }

    // 회원별 태그 제안 내역 조회
    public List<TagDTO> findMyTagProposals(Long memberId) {
        return tagMapper.findMyTagProposals(memberId);
    }

    // 회원 태그 제안 등록
    @Transactional
    public void insertTagProposal(TagDTO tag, Long memberId) {

        // 태그 기본 정보 검사
        validateTagFields(tag);
        if (memberId == null) {
            throw new IllegalArgumentException("로그인 정보가 올바르지 않습니다.");
        }
        tag.setProposedBy(memberId);

        // 기존 반려 태그가 있는지 확인하고 재사용
        int result = tagMapper.updateRejectedTagProposal(tag);

        // 재사용할 반려 태그가 없다면 신규 등록
        if (result == 0) {
            // 승인 또는 대기 중인 태그와 중복 확인
            int count = tagMapper.countTagName(tag.getTagName(), null);
            if (count > 0) {
                throw new IllegalArgumentException("이미 등록된 태그명입니다.");
            }
            result = tagMapper.insertTagProposal(tag);
        }
        if (result != 1) {
            throw new IllegalStateException("태그 제안 등록에 실패했습니다.");
        }
    }

    // 관리자 승인 및 반려
    @Transactional
    public void reviewTagProposal(Long tagId, String status, String rejectReason) {

        if (tagId == null || !("APPROVED".equals(status) || "REJECTED".equals(status))) {
            throw new IllegalArgumentException("태그 제안 처리 정보가 올바르지 않습니다.");
        }

        if ("REJECTED".equals(status) && (rejectReason == null || rejectReason.isBlank())) {
            throw new IllegalArgumentException("반려 사유를 입력해 주세요.");
        }

        if (rejectReason != null && rejectReason.length() > 500) {
            throw new IllegalArgumentException("반려 사유는 500자 이내로 입력해 주세요.");
        }

        int result = tagMapper.updateTagProposalStatus(tagId, status, "REJECTED".equals(status) ? rejectReason.trim() : null);

        if (result != 1) {
            throw new IllegalStateException("이미 처리되었거나 존재하지 않는 제안입니다.");
        }
    }

    // 일반 태그 등록
    @Transactional
    public void insertTag(TagDTO tag) {

        validateTag(tag, null);
        tag.setEnabled(true);

        int result = tagMapper.insertTag(tag);

        if (result != 1) {
            throw new IllegalStateException("태그 등록에 실패했습니다.");
        }
    }

    // 태그 수정
    @Transactional
    public void updateTag(TagDTO tag) {

        if (tag.getTagId() == null) {
            throw new IllegalArgumentException("태그 정보가 올바르지 않습니다.");
        }

        validateTag(tag, tag.getTagId());

        int result = tagMapper.updateTag(tag);

        if (result != 1) {
            throw new IllegalStateException("태그 수정에 실패했습니다.");
        }
    }

    // 태그 활성화 및 비활성화
    @Transactional
    public void updateTagEnabled(Long tagId, Boolean enabled) {

        if (tagId == null || enabled == null) {
            throw new IllegalArgumentException("태그 정보가 올바르지 않습니다.");
        }

        int result = tagMapper.updateTagEnabled(tagId, enabled);

        if (result != 1) {
            throw new IllegalStateException("태그 상태 변경에 실패했습니다.");
        }
    }

    // 태그 유효성 검사
    private void validateTag(TagDTO tag, Long excludeTagId) {

        if (tag == null) {
            throw new IllegalArgumentException("태그 정보를 입력해 주세요.");
        }

        if (tag.getTagName() == null || tag.getTagName().isBlank()) {
            throw new IllegalArgumentException("태그명을 입력해 주세요.");
        }

        tag.setTagName(tag.getTagName().trim());

        if (tag.getTagName().length() > 50) {
            throw new IllegalArgumentException("태그명은 50자 이내로 입력해 주세요.");
        }

        if (tag.getCategory() == null || tag.getCategory().isBlank()) {
            throw new IllegalArgumentException("카테고리를 입력해 주세요.");
        }

        tag.setCategory(tag.getCategory().trim());

        if (tag.getCategory().length() > 30) {
            throw new IllegalArgumentException("카테고리는 30자 이내로 입력해 주세요.");
        }

        int count = tagMapper.countTagName(tag.getTagName(), excludeTagId);

        if (count > 0) {
            throw new IllegalArgumentException("이미 등록된 태그명입니다.");
        }
    }

    // 태그 기본 정보 유효성 검사
    private void validateTagFields(TagDTO tag) {

        if (tag == null) {
            throw new IllegalArgumentException("태그 정보를 입력해 주세요.");
        }

        if (tag.getTagName() == null || tag.getTagName().isBlank()) {
            throw new IllegalArgumentException("태그명을 입력해 주세요.");
        }

        tag.setTagName(tag.getTagName().trim());

        if (tag.getTagName().length() > 50) {
            throw new IllegalArgumentException("태그명은 50자 이내로 입력해 주세요.");
        }

        if (tag.getCategory() == null || tag.getCategory().isBlank()) {
            throw new IllegalArgumentException("카테고리를 입력해 주세요.");
        }

        tag.setCategory(tag.getCategory().trim());

        if (tag.getCategory().length() > 30) {
            throw new IllegalArgumentException("카테고리는 30자 이내로 입력해 주세요.");
        }
    }
}
