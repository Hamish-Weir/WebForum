package forum.config;

import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
// import org.springframework.security.authentication.password.CompromisedPasswordChecker;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
// import org.springframework.security.web.access.CustomAccessDeniedHandler;
// import org.springframework.security.web.authentication.CustomAuthenticationFailureHandler;
// import org.springframework.security.web.authentication.CustomAuthenticationSuccessHandler;
// import org.springframework.security.web.authentication.www.CustomBasicAuthenticationEntryPoint;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.header.writers.XXssProtectionHeaderWriter;

import lombok.RequiredArgsConstructor;

import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
// import org.springframework.security.web.authentication.password.HaveIBeenPwnedRestApiPasswordChecker;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor 
public class Security {

    // private final CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler;
    // private final CustomAuthenticationFailureHandler customAuthenticationFailureHandler;
    // private final CustomBasicAuthenticationEntryPoint customBasicEntryPoint;
    // private final CustomAccessDeniedHandler customAccessDeniedHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        
        http
            // CSRF Protection
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/**") // Ignore for REST APIs if needed
                .ignoringRequestMatchers("/h2-console") // Ignore H2 console in dev
            )
            
            // HTTPS Redirection (Only in Prod?)
            // .redirectToHttps(Customizer.withDefaults())
            
            // Session Management
            .sessionManagement(session -> session
                .maximumSessions(1) // 1 session per user
                .maxSessionsPreventsLogin(true) // Prevent new logins if limit reached
            )
            
            // Authorization Rules
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/error", "/register").permitAll()
                .requestMatchers("/css/**","/images/**", "/uploads/**").permitAll()
                .requestMatchers(HttpMethod.GET,"/forums/**").permitAll()

                .requestMatchers(HttpMethod.POST,"/forums/**").hasRole("USER") // Only Users may make Threads, Comments, Likes
                
                .requestMatchers(HttpMethod.POST,"/forums").hasRole("ADMIN") // Only Admins may make Forums
                .requestMatchers(HttpMethod.DELETE,"/forums/**").hasRole("ADMIN")
                
                // Any other requests require authentication
                .anyRequest().authenticated()
            )
            
            // 5. Login
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .defaultSuccessUrl("/forums", true)
                .failureUrl("/login?error=true")
                // .successHandler(customAuthenticationSuccessHandler)
                // .failureHandler(customAuthenticationFailureHandler)
                // Allow form login for all HTTP methods (POST for login)
                .permitAll()
            )
            
            // Logout
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
            )
            
            // // HTTP Basic Auth 
            // .httpBasic(basic -> basic
            //     .authenticationEntryPoint(customBasicEntryPoint)
            // )
            
            // // Exception Handling
            // .exceptionHandling(exceptions -> exceptions
            //     .accessDeniedHandler(customAccessDeniedHandler)
            // )
            
            // Security Headers - Best Practice Addition
            .headers(headers -> headers
                .xssProtection(xss -> xss.headerValue(XXssProtectionHeaderWriter.HeaderValue.ENABLED_MODE_BLOCK))
                .contentSecurityPolicy(csp -> csp
                    .policyDirectives("default-src 'self'; script-src 'self' 'unsafe-inline' 'unsafe-eval'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; font-src 'self' data:;")
                )
                .frameOptions(frame -> frame.sameOrigin())
                .referrerPolicy(referrer -> referrer.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
            )
            
            // Request Caching - Prevents redirect loops after login
            .requestCache(cache -> cache
                .requestCache(new HttpSessionRequestCache())
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    static RoleHierarchy roleHierarchy() {
        return RoleHierarchyImpl.withDefaultRolePrefix()
            .role("ADMIN").implies("USER")
            .build();
    }

    // /**
    //  * From Spring Security 6.3 version
    //  * @return
    //  */
    // @Bean
    // public CompromisedPasswordChecker compromisedPasswordChecker() {
    //     return new HaveIBeenPwnedRestApiPasswordChecker();
    // }
}