package co.edu.uniminuto.techcommerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Mecanismo de verificacion de seguridad: autenticacion y autorizacion.
 * - GET (consulta) permitido sin autenticacion (recurso publico del catalogo).
 * - POST/PUT/DELETE (escritura) exigen autenticacion (mitiga BOLA/IDOR y
 *   modificacion no autorizada de datos).
 * Nota didactica: usuario en memoria solo para fines de laboratorio;
 * en produccion se recomienda OAuth2/JWT y gestion de credenciales externa.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername("admin")
                        .password(encoder.encode("CambiarEnProduccion123!"))
                        .roles("ADMIN")
                        .build()
        );
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable() // API sin estado; CSRF no aplica con auth basica + sin cookies de sesion
            .authorizeHttpRequests(auth -> auth
                .antMatchers(org.springframework.http.HttpMethod.GET, "/api/productos/**").permitAll()
                .anyRequest().authenticated()
            )
            .httpBasic();
        return http.build();
    }
}
