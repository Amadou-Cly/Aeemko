package config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	// Spring Security's configuration DSL is written with lambdas (->), there is no other way.
	// Read each block as: "for authorizeHttpRequests, configure it like this".
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.authorizeHttpRequests(auth -> auth
				// open to everybody
				.requestMatchers("/login", "/register", "/error").permitAll()
				// only the Admin and Manager roles
				.requestMatchers("/admin/**").hasAnyRole("Admin", "Manager")
				// everything else needs a login
				.anyRequest().authenticated())
			.formLogin(form -> form
				.loginPage("/login")
				.defaultSuccessUrl("/", true)
				.permitAll())
			.logout(logout -> logout
				.logoutSuccessUrl("/login?logout")
				.permitAll());

		return http.build();
	}
}
