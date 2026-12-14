package com.afterthepage.mapper;

import com.afterthepage.dto.MemberDTO;
import com.afterthepage.dto.MyPageStatsDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MemberMapper {

    // 로그인용 : 회원 아이디로 회원 조회
    MemberDTO findByUserId(@Param("userId") String userId);
    MemberDTO findByMemberId(@Param("memberId") Long memberId);

    // 회원가입
    int insertMember(MemberDTO member);
    // 중복 확인
    int countByUserId(@Param("userId") String userId);
    int countByNickname(@Param("nickname") String nickname);
    int countByEmail(@Param("email") String email);

    // 마이페이지 프로필 수정용 닉네임 중복 확인
    int countByNicknameExceptMember(@Param("nickname") String nickname,
                                    @Param("memberId") Long memberId);
    // 마이페이지 프로필 수정
    int updateProfile(MemberDTO member);

    // 마이페이지 독서 활동 통계 조회
    MyPageStatsDTO findMyPageStats(@Param("memberId") Long memberId);

    // 마이페이지 프로필 수정용 이메일 중복 확인
    int countByEmailExceptMember(@Param("email") String email,
                                 @Param("memberId") Long memberId);

    // 회원 탈퇴
    int withdrawMember(@Param("memberId") Long memberId);

}
