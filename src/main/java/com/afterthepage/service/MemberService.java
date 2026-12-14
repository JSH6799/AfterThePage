package com.afterthepage.service;

import com.afterthepage.dto.MemberDTO;
import com.afterthepage.dto.MyPageStatsDTO;
import com.afterthepage.dto.ReadingGoalDTO;
import com.afterthepage.dto.ReadingGoalStatsDTO;
import com.afterthepage.mapper.MemberMapper;
import com.afterthepage.mapper.ReadingGoalMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberMapper memberMapper;
    private final PasswordEncoder passwordEncoder;
    private final ReadingGoalMapper readingGoalMapper;

    public MemberDTO findByUserId(String userId) {
        return memberMapper.findByUserId(userId);
    }

    // 회원가입
    public void insertMember(MemberDTO member) {
        // 비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(member.getPassword());
        member.setPassword(encodedPassword);

        // 기본 프로필 이미지
        if (member.getProfileImage() == null || member.getProfileImage().isBlank()) {
            member.setProfileImage("default_profile.png");
        }

        // 기본 권한
        member.setRole("USER");

        memberMapper.insertMember(member);
    }

    // 중복 확인
    public boolean existsByUserId(String userId) {
        return memberMapper.countByUserId(userId) > 0;
    }
    public boolean existsByNickname(String nickname) {
        return memberMapper.countByNickname(nickname) > 0;
    }
    public boolean existsByEmail(String email) {
        return memberMapper.countByEmail(email) > 0;
    }

    // 마이페이지 독서 활동 통계 조회
    public MyPageStatsDTO findMyPageStats(Long memberId) {
        return memberMapper.findMyPageStats(memberId);
    }

    // 현재 연도 및 월의 독서 목표 조회
    public List<ReadingGoalDTO> findCurrentGoals(Long memberId) {
        LocalDate today = LocalDate.now();

        // 현재 연도의 시작일 (1월 1일)
        LocalDate yearStart = today.withDayOfYear(1);
        // 현재 월의 시작일 (매월 1일)
        LocalDate monthStart = today.withDayOfMonth(1);

        return readingGoalMapper.findCurrentGoals(memberId, yearStart, monthStart);
    }

    // 연간 및 월간 완독 도서 수 조회
    public int countCompletedBooks(Long memberId, LocalDate startDate, LocalDate endDate) {
        return readingGoalMapper.countCompletedBooks(memberId, startDate, endDate);
    }
    public ReadingGoalStatsDTO findReadingGoalStats(Long memberId) {
        LocalDate today = LocalDate.now();

        // 올해 시작일과 종료일
        LocalDate yearStart = today.withDayOfYear(1);
        LocalDate yearEnd = today.withDayOfYear(today.lengthOfYear());

        // 이번 달 시작일과 종료일
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate monthEnd = today.withDayOfMonth(today.lengthOfMonth());

        ReadingGoalStatsDTO stats = new ReadingGoalStatsDTO();

        // 완독 도서 수
        stats.setYearlyCompletedCount(countCompletedBooks(memberId, yearStart, yearEnd));
        stats.setMonthlyCompletedCount(countCompletedBooks(memberId, monthStart, monthEnd));

        return stats;
    }

    // 연간 및 월간 독서 목표 저장
    @Transactional
    public void saveReadingGoals(Long memberId, int yearlyTarget, int monthlyTarget) {
        LocalDate today = LocalDate.now();
        LocalDate yearStart = today.withDayOfYear(1);
        LocalDate monthStart = today.withDayOfMonth(1);
        readingGoalMapper.upsertGoal(memberId, "YEARLY", yearStart, yearlyTarget);
        readingGoalMapper.upsertGoal(memberId, "MONTHLY", monthStart, monthlyTarget);
    }

    // 현재 비밀번호 확인
    public boolean checkPassword(Long memberId, String currentPassword) {
        MemberDTO member = memberMapper.findByMemberId(memberId);
        return passwordEncoder.matches(currentPassword, member.getPassword());
    }

    // 회원 탈퇴
    @Transactional
    public void withdrawMember(Long memberId) {
        memberMapper.withdrawMember(memberId);
    }

    // 마이페이지 프로필 수정
    @Transactional
    public void updateProfile(MemberDTO member) {
        // 비밀번호를 입력한 경우에만 암호화
        if (member.getPassword() != null && !member.getPassword().isBlank()) {
            member.setPassword(passwordEncoder.encode(member.getPassword()));
        } else {
            // 비밀번호를 변경하지 않는 경우 기존 비밀번호 유지
            member.setPassword(null);
        }
        memberMapper.updateProfile(member);
    }

    // 현재 회원을 제외한 닉네임 중복 확인
    public boolean existsByNicknameExceptMember(String nickname, Long memberId) {
        return memberMapper.countByNicknameExceptMember(nickname, memberId) > 0;
    }
    // 현재 회원을 제외한 이메일 중복 확인
    public boolean existsByEmailExceptMember(String email, Long memberId) {
        return memberMapper.countByEmailExceptMember(email, memberId) > 0;
    }

}
