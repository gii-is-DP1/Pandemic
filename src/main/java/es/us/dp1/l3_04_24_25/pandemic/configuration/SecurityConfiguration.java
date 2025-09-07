package es.us.dp1.l3_04_24_25.pandemic.configuration;

import static org.springframework.security.config.Customizer.withDefaults;
/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

import javax.sql.DataSource;

import es.us.dp1.l3_04_24_25.pandemic.configuration.jwt.AuthEntryPointJwt;
import es.us.dp1.l3_04_24_25.pandemic.configuration.jwt.AuthTokenFilter;
import es.us.dp1.l3_04_24_25.pandemic.configuration.services.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

	@Autowired
    UserDetailsServiceImpl userDetailsService;

	@Autowired
	private AuthEntryPointJwt unauthorizedHandler;

	@Autowired
	DataSource dataSource;

	private static final String ADMIN = "ADMIN";
    private static final String PLAYER = "PLAYER";

	@Bean
	protected SecurityFilterChain configure(HttpSecurity http) throws Exception {

		http
			.cors(withDefaults())
			.csrf(AbstractHttpConfigurer::disable)
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.headers((headers) -> headers.frameOptions((frameOptions) -> frameOptions.disable()))
			.exceptionHandling((exepciontHandling) -> exepciontHandling.authenticationEntryPoint(unauthorizedHandler))

			.authorizeHttpRequests(authorizeRequests ->	authorizeRequests
            .requestMatchers("api/v1/developers").permitAll()
			.requestMatchers(AntPathRequestMatcher.antMatcher("/resources/**")).permitAll()
			.requestMatchers(AntPathRequestMatcher.antMatcher("/webjars/**")).permitAll()
			.requestMatchers(AntPathRequestMatcher.antMatcher("/static/**")).permitAll()
			.requestMatchers(AntPathRequestMatcher.antMatcher("/swagger-resources/**")).permitAll()
			.requestMatchers(AntPathRequestMatcher.antMatcher("/")).permitAll()
			.requestMatchers(AntPathRequestMatcher.antMatcher("/oups")).permitAll()
			.requestMatchers(AntPathRequestMatcher.antMatcher("/api/v1/auth/**")).permitAll()
			.requestMatchers(AntPathRequestMatcher.antMatcher("/v3/api-docs/**")).permitAll()
			.requestMatchers(AntPathRequestMatcher.antMatcher("/swagger-ui.html")).permitAll()
			.requestMatchers(AntPathRequestMatcher.antMatcher("/swagger-ui/**")).permitAll()
			.requestMatchers(AntPathRequestMatcher.antMatcher("/api/v1/developers")).permitAll()
            .requestMatchers(HttpMethod.POST,"/api/v1/achievements").hasAuthority(ADMIN)
			.requestMatchers(AntPathRequestMatcher.antMatcher("/api/v1/plan")).permitAll()
			.requestMatchers(AntPathRequestMatcher.antMatcher("/api/v1/users/search")).hasAnyAuthority(ADMIN,PLAYER)
            .requestMatchers(AntPathRequestMatcher.antMatcher("api/v1/users/authorities")).permitAll()
            .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET,"/api/v1/users/{id}")).permitAll()
            .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET,"/api/v1/users")).hasAuthority(ADMIN)
            .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,"/api/v1/users")).permitAll()
            .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT,"/api/v1/users/{userId}")).hasAnyAuthority(ADMIN,PLAYER)
            .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE,"/api/v1/users/{userId}")).hasAnyAuthority(ADMIN,PLAYER)
            .requestMatchers(AntPathRequestMatcher.antMatcher("/api/v1/users/{userId}/friends")).hasAuthority(PLAYER)
            .requestMatchers(AntPathRequestMatcher.antMatcher("/api/v1/users/{userId}/friends/{friendId}/remove")).hasAuthority(PLAYER)
            .requestMatchers(AntPathRequestMatcher.antMatcher("/api/v1/friend-requests/**")).hasAuthority(PLAYER)
            .requestMatchers(AntPathRequestMatcher.antMatcher( HttpMethod.GET,"/api/v1/users/{userId}/invitations")).hasAuthority(PLAYER)
            .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,"/api/v1/users/invitations/new")).hasAuthority(PLAYER)
            .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE,"/api/v1/users/invitations/{invitationId}/remove")).hasAuthority(PLAYER)
			.requestMatchers(AntPathRequestMatcher.antMatcher("/api/v1/users/**")).permitAll()
			.requestMatchers(AntPathRequestMatcher.antMatcher("/h2-console/**")).permitAll()
            .requestMatchers(AntPathRequestMatcher.antMatcher("/api/v1/currentUser/**")).permitAll()
            .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, "/api/v1/games/finished/{userId}")).hasAnyAuthority(ADMIN,PLAYER)
            .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, "/api/v1/games/progress/{userId}")).hasAnyAuthority(ADMIN,PLAYER)
            .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, "/api/v1/statistics/{userId}")).hasAnyAuthority(ADMIN,PLAYER)
            .requestMatchers(AntPathRequestMatcher.antMatcher("api/v1/games/**")).hasRole(PLAYER)
            .requestMatchers(AntPathRequestMatcher.antMatcher("api/v1/game/**")).hasRole(PLAYER)
            .anyRequest().permitAll()
            )

			.addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);
		return http.build();
	}

	@Bean
	public AuthTokenFilter authenticationJwtTokenFilter() {
		return new AuthTokenFilter();
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception{
		return config.getAuthenticationManager();
	}


	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}



}
