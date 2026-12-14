package com.afterthepage.security;

import com.afterthepage.dto.MemberDTO;
import com.afterthepage.mapper.MemberMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final MemberMapper memberMapper;
    private final MessageSource messageSource;

    @Override
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
        MemberDTO member = memberMapper.findByUserId(userId);
        if (member == null) {
            throw new UsernameNotFoundException(
                    messageSource.getMessage("auth.user.notFound",null, LocaleContextHolder.getLocale())
            );
        }

        return new CustomUserDetails(member);
    }

}
