package com.example.pbw_tubes.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    // pake bcrypt untuk encoding pass
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                //nonaktifkan csrf biar bisa masuk, biar "satpamnya" spring boot ga nahan kita mulu
                .csrf(AbstractHttpConfigurer::disable)

                // url yang dikasih dikonfigurasi aksesnya
                .authorizeHttpRequests(auth -> auth
                        // kasih akses untuk melihat /api/
                        .requestMatchers("/api/**").permitAll()

                        // kasih akses ke file statis (buat liat meme dan komen)
                        .requestMatchers("/uploads/**").permitAll()

                        // sisanya biarin aja wkkwkw
                        .anyRequest().authenticated())
                .formLogin(form -> form.permitAll());

        return http.build();
    }
}
