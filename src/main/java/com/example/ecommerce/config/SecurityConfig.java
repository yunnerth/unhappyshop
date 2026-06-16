package com.example.ecommerce.config;

import com.example.ecommerce.entity.User;
import com.example.ecommerce.repository.UserRepository;
import com.example.ecommerce.security.CustomUserDetails;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserRepository userRepository;

    public SecurityConfig(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/register", "/login", "/css/**", "/js/**", "/images/**", "/img/**")
                        .permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/products", true)
                        .failureUrl("/login?error=true")
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .permitAll())
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/login?denied"))
                .userDetailsService(userDetailsService());

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            System.out.println(" UserDetailsService 被调用，用户名: " + username);
            System.out.println("UserRepository: " + userRepository);

            try {
                User user = userRepository.findByUsername(username)
                        .orElseThrow(() -> {
                            System.out.println("用户未找到: " + username);
                            return new UsernameNotFoundException("用户不存在: " + username);
                        });

                System.out.println(" 找到用户: " + user.getUsername());
                System.out.println(" 密码长度: " + user.getPassword().length());
                System.out.println(" 角色: " + user.getRole());

                // 返回自定义的 CustomUserDetails，这样在控制器中可以访问原始实体
                return new CustomUserDetails(user);
            } catch (Exception e) {
                System.out.println("UserDetailsService 异常: " + e.getMessage());
                e.printStackTrace();
                throw e;
            }
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}