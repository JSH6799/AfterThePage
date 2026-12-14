
package com.afterthepage.config;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import java.util.Locale;

@Configuration
public class LocaleConfig implements WebMvcConfigurer {

    // 언어 설정을 쿠키에 저장
    @Bean
    public LocaleResolver localeResolver() {

        CookieLocaleResolver resolver = new CookieLocaleResolver("ATP_LANG");
        resolver.setCookieMaxAge(Duration.ofDays(365));

        resolver.setDefaultLocaleFunction(request -> {
            Locale browserLocale = request.getLocale();

            if ("ja".equals(browserLocale.getLanguage())) {
                return Locale.JAPANESE;
            }
            return Locale.KOREAN;
        });

        return resolver;
    }

    // URL을 통한 언어 변경 감지
    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {

        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");

        return interceptor;
    }

    // 언어 변경 감지 기능 등록
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor());
    }
}
