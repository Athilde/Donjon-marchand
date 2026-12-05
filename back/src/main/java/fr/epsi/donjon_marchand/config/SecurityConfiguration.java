package fr.epsi.donjon_marchand.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
public class SecurityConfiguration {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		return http
				.authorizeHttpRequests(authorize -> authorize
						.requestMatchers("/api/test").hasRole("ADMIN")
						.requestMatchers("/api/objets", "/api/objets/**").hasAnyRole("ADMIN", "MARCHAND")
						.requestMatchers("/api/commandes", "/api/commandes/**").hasAnyRole("ADMIN", "MARCHAND")
						.anyRequest().authenticated())
				.csrf(csrf -> csrf.ignoringRequestMatchers(
						"/api/objets", "/api/objets/**",
						"/api/commandes", "/api/commandes/**")) // Disable CSRF for API endpoints to test in command line
				.httpBasic(Customizer.withDefaults())
				.build();
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

	@Bean
	UserDetailsService userDetailsService(
			@Value("${spring.security.user.name:admin}") String adminUsername,
			@Value("${spring.security.user.password}") String adminPassword,
			@Value("${spring.security.user.roles:ADMIN}") String adminRole,
			@Value("${app.security.merchant.name:dragan}") String merchantUsername,
			@Value("${app.security.merchant.password}") String merchantPassword,
			PasswordEncoder passwordEncoder) {
		return new InMemoryUserDetailsManager(
				User.withUsername(adminUsername)
						.password(passwordEncoder.encode(adminPassword))
						.roles(adminRole)
						.build(),
				User.withUsername(merchantUsername)
						.password(passwordEncoder.encode(merchantPassword))
						.roles("MARCHAND")
						.build());
	}
}
