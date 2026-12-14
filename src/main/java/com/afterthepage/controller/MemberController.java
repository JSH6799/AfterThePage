package com.afterthepage.controller;

import com.afterthepage.dto.MemberDTO;
import com.afterthepage.dto.MyPageStatsDTO;
import com.afterthepage.dto.ReadingGoalDTO;
import com.afterthepage.dto.ReadingGoalStatsDTO;
import com.afterthepage.security.CustomUserDetails;
import com.afterthepage.service.MemberService;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/members")
public class MemberController {

    private final MemberService memberService;
    private final SecurityContextRepository securityContextRepository;

    // 회원 가입 화면
    @GetMapping("/signup")
    public String signupForm() {
        return "members/signup";
    }

    // 회원 가입 처리
    @PostMapping("/signup")
    public String signup(MemberDTO member, Model model, RedirectAttributes redirectAttributes) {

        // 필수 입력 검사
        if(member.getUserId() == null || member.getUserId().isBlank()) {
            model.addAttribute("error", "아이디를 입력해 주세요.");
            return "members/signup";
        }
        if(member.getPassword() == null || member.getPassword().isBlank()) {
            model.addAttribute("error", "비밀번호를 입력해 주세요.");
            return "members/signup";
        }
        if(member.getNickname() == null || member.getNickname().isBlank()) {
            model.addAttribute("error", "닉네임을 입력해 주세요.");
            return "members/signup";
        }
        if(member.getEmail() == null ||
                !member.getEmail().matches("^[a-zA-Z0-9+_.-]+@[A-Za-z0-9]+\\.[A-Za-z]{2,}$")) {

            model.addAttribute("error", "올바른 이메일을 입력해 주세요.");
            return "members/signup";
        }

        // 중복 확인
        if (memberService.existsByUserId(member.getUserId())) {
            model.addAttribute("error","이미 사용 중인 아이디입니다.");
            return "members/signup";
        }
        if (memberService.existsByNickname(member.getNickname())) {
            model.addAttribute("error", "이미 사용 중인 닉네임입니다.");
            return "members/signup";
        }
        if (memberService.existsByEmail(member.getEmail())) {
            model.addAttribute("error","이미 사용 중인 이메일입니다.");
            return "members/signup";
        }

        memberService.insertMember(member);
        redirectAttributes.addFlashAttribute("signupSuccess", true);
        return "redirect:/members/login";
    }

    // 중복 확인
    @GetMapping("/check-user-id")
    @ResponseBody
    public boolean checkUserId(@RequestParam("userId") String userId) {
        if(userId.isBlank()) {
            return false;
        }
        return !memberService.existsByUserId(userId);
    }
    @GetMapping("/check-nickname")
    @ResponseBody
    public boolean checkNickname(@RequestParam("nickname") String nickname) {
        if(nickname.isBlank()) {
            return false;
        }
        return !memberService.existsByNickname(nickname);
    }

    // 로그인 화면
    @GetMapping("/login")
    public String loginForm() {
        return "members/login";
    }

    // 마이페이지
    @GetMapping("/mypage")
    public String mypage(@AuthenticationPrincipal CustomUserDetails loginUser, Model model) {
        MemberDTO member = loginUser.getMember();
        model.addAttribute("member", member);

        //독서 활동 통계 조회
        MyPageStatsDTO stats = memberService.findMyPageStats(member.getMemberId());
        model.addAttribute("stats", stats);

        // 독서 목표 조회
        List<ReadingGoalDTO> goals = memberService.findCurrentGoals(member.getMemberId());
        model.addAttribute("goals", goals);

        // 연간 목표와 월간 목표 구분
        ReadingGoalDTO yearlyGoal = goals.stream()
                .filter(goal -> "YEARLY".equals(goal.getGoalType()))
                .findFirst().orElse(null);
        ReadingGoalDTO monthlyGoal = goals.stream()
                .filter(goal -> "MONTHLY".equals(goal.getGoalType()))
                .findFirst().orElse(null);
        model.addAttribute("yearlyGoal", yearlyGoal);
        model.addAttribute("monthlyGoal", monthlyGoal);

        // 연간 및 월간 완독 현황 조회
        ReadingGoalStatsDTO goalStats = memberService.findReadingGoalStats(member.getMemberId());
        model.addAttribute("goalStats", goalStats);

        return "members/mypage";
    }

    // 독서 목표 저장
    @PostMapping("/mypage/goals")
    public ResponseEntity<Map<String, Object>> saveReadingGoals(@AuthenticationPrincipal CustomUserDetails loginUser,
                                                                @RequestParam int yearlyTarget, @RequestParam int monthlyTarget) {
        // 목표 권수 유효성 검사
        if (yearlyTarget < 1 || yearlyTarget > 1000
            || monthlyTarget < 1 || monthlyTarget > 100) {
            return  ResponseEntity.badRequest().body(Map.of("success", false));
        }

        MemberDTO member = loginUser.getMember();

        memberService.saveReadingGoals(member.getMemberId(), yearlyTarget, monthlyTarget);
        ReadingGoalStatsDTO goalStats = memberService.findReadingGoalStats(member.getMemberId());

        Map<String, Object> result = Map.of("success", true, "yearlyTarget", yearlyTarget, "monthlyTarget", monthlyTarget,
                                            "yearlyCompletedCount", goalStats.getYearlyCompletedCount(),
                                            "monthlyCompletedCount", goalStats.getMonthlyCompletedCount());
        return ResponseEntity.ok(result);
    }

    // 현재 비밀번호 확인
    @PostMapping("/mypage/check-password")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> checkPassword(@AuthenticationPrincipal CustomUserDetails loginUser,
                                                             @RequestParam String currentPassword) {
        if (currentPassword == null || currentPassword.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("success", false));
        }

        MemberDTO member = loginUser.getMember();
        boolean passwordMatched = memberService.checkPassword(member.getMemberId(), currentPassword);

        return ResponseEntity.ok(Map.of("success", passwordMatched));
    }

    // 마이페이지 닉네임 중복 확인
    @GetMapping("/mypage/check-nickname")
    @ResponseBody
    public boolean checkMyNickname(@AuthenticationPrincipal CustomUserDetails loginUser,
                                   @RequestParam("nickname") String nickname) {
        if (nickname == null || nickname.isBlank()) {
            return false;
        }
        Long memberId = loginUser.getMember().getMemberId();
        return  !memberService.existsByNicknameExceptMember(nickname, memberId);
    }
    // 마이페이지 이메일 중복 확인
    @GetMapping("/mypage/check-email")
    @ResponseBody
    public boolean checkMyEmail(@AuthenticationPrincipal CustomUserDetails loginUser,
                                @RequestParam("email") String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        Long memberId = loginUser.getMember().getMemberId();
        return !memberService.existsByEmailExceptMember(email, memberId);
    }

    // 마이페이지 프로필 수정
    @PostMapping("/mypage/profile")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateProfile(@AuthenticationPrincipal CustomUserDetails loginUser,
                                                             @RequestParam(required = false) String nickname,
                                                             @RequestParam(required = false) String email,
                                                             @RequestParam(required = false) String profileImage,
                                                             @RequestParam(required = false) String newPassword,
                                                             @RequestParam(required = false) String passwordConfirm,
                                                             HttpServletRequest request, HttpServletResponse response) {
        MemberDTO loginMember = loginUser.getMember();
        // 비밀번호 확인
        if((newPassword != null && !newPassword.isBlank()) || (passwordConfirm != null && !passwordConfirm.isBlank())) {
            if (newPassword == null || newPassword.isBlank() || passwordConfirm == null || !newPassword.equals(passwordConfirm)) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "password"));
            }
        }

        // 닉네임 중복 확인
        if (nickname != null && !nickname.isBlank()
                && memberService.existsByNicknameExceptMember(nickname, loginMember.getMemberId())) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "nickname"));
        }
        // 이메일 중복 확인
        if (email != null && !email.isBlank() && memberService.existsByEmailExceptMember(email, loginMember.getMemberId())) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "email"));
        }

        // 수정할 회원 정보 구성
        MemberDTO member = new MemberDTO();
        member.setMemberId(loginMember.getMemberId());
        member.setNickname(nickname);
        member.setEmail(email);
        member.setProfileImage(profileImage);

        if (newPassword != null && !newPassword.isBlank()) {
            member.setPassword(newPassword);
        }
        // DB 회원 정보 수정
        memberService.updateProfile(member);
        // 최신 회원 정보 조회
        MemberDTO updatedMember = memberService.findByUserId(loginMember.getUserId());
        // 새로운 로그인 사용자 정보 생성
        CustomUserDetails updatedUserDetails = new CustomUserDetails(updatedMember);
        // 기존 인증 정보 유지하면서 사용자 정보 갱신
        UsernamePasswordAuthenticationToken newAuthentication = new UsernamePasswordAuthenticationToken(updatedUserDetails, null, updatedUserDetails.getAuthorities());
        // SecurityContext 인증 정보 갱신
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(newAuthentication);
        // 현재 요청의 SecurityContext 갱신
        SecurityContextHolder.setContext(context);
        // HTTP 세션에도 인증 정보 저장
        securityContextRepository.saveContext(context, request, response);

        return ResponseEntity.ok(Map.of("success", true));
    }

    // 회원 탈퇴
    @PostMapping("/mypage/withdraw")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> withdraw(@AuthenticationPrincipal CustomUserDetails loginUser,
                                                        @RequestParam String currentPassword,
                                                        HttpServletRequest request) {

        // 비밀번호 입력 여부 확인
        if (currentPassword == null || currentPassword.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "password"));
        }

        MemberDTO member = loginUser.getMember();
        // 현재 비밀번호 확인
        if (!memberService.checkPassword(member.getMemberId(), currentPassword)) {
            return ResponseEntity.ok(Map.of("success", false, "message", "password"));
        }
        // 회원 비활성화
        memberService.withdrawMember(member.getMemberId());
        // 로그인 세션 종료
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.ok(Map.of("success", true));
    }

}