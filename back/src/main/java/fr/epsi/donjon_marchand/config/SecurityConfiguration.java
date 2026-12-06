package fr.epsi.donjon_marchand.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfiguration {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		return http
				.cors(Customizer.withDefaults())
				.authorizeHttpRequests(authorize -> authorize
						.requestMatchers("/csrf").permitAll()
						.requestMatchers("/api/test").hasRole("ADMIN")
						.requestMatchers("/api/objets", "/api/objets/**").hasAnyRole("ADMIN", "MARCHAND")
						.requestMatchers("/api/commandes", "/api/commandes/**").hasAnyRole("ADMIN", "MARCHAND")
						.anyRequest().authenticated())
				.csrf(csrf -> csrf.ignoringRequestMatchers(
						"/api/objets", "/api/objets/**",
						"/api/commandes", "/api/commandes/**")
						.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
						.csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
				.formLogin(form -> form
						.loginProcessingUrl("/login")
						.successHandler((request, response, authentication) -> response.setStatus(200))
						.failureHandler((request, response, exception) ->
								response.setStatus(HttpStatus.UNAUTHORIZED.value()))
						.permitAll())
				.httpBasic(Customizer.withDefaults())
				.build();
	}

	@Bean
	CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();
		configuration.setAllowedOrigins(List.of("http://localhost:5500"));
		configuration.setAllowedMethods(List.of("GET", "POST", "OPTIONS"));
		configuration.setAllowedHeaders(List.of("Content-Type", "X-XSRF-TOKEN"));
		configuration.setAllowCredentials(true);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		return source;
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
