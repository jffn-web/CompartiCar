package br.edu.cesar.comparticar.infraestrutura;

import br.edu.cesar.comparticar.aplicacao.*;
import br.edu.cesar.comparticar.aplicacao.portas.*;
import br.edu.cesar.comparticar.dominio.entidades.Conta;
import java.time.*;
import java.util.List;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class Configuracao {
    @Bean Clock relogio(){return Clock.system(ZoneId.of("America/Recife"));}
    @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
    @Bean Senhas senhas(PasswordEncoder encoder){return encoder::encode;}
    @Bean Contas contas(Repositorio banco,Clock relogio,Senhas senhas){return new Contas(banco,relogio,senhas);}
    @Bean Financas financas(Repositorio banco,Clock relogio){return new Financas(banco,relogio);}
    @Bean Cobrancas cobrancas(Repositorio banco,Clock relogio,Financas financas){return new Cobrancas(banco,relogio,financas);}
    @Bean Viagens viagens(Repositorio banco,Clock relogio,Financas financas,Mapas mapas){return new Viagens(banco,relogio,List.of(financas),mapas);}
    @Bean Conversas conversas(Repositorio banco,Clock relogio){return new Conversas(banco,relogio);}
    @Bean Perfis perfis(Repositorio banco,Clock relogio){return new Perfis(banco,relogio);}
    @Bean Utilidades utilidades(Repositorio banco,Clock relogio){return new Utilidades(banco,relogio);}
    @Bean ConsultaComprovante comprovantes(Repositorio banco){return new ComprovanteProtegido(banco,new ComprovanteDoCadastro(banco));}
    @Bean UserDetailsService usuarios(Repositorio banco,Transacoes transacoes){
        return email -> transacoes.ler(() -> {
            Conta c=banco.listar(Conta.class).stream().filter(x -> x.getEmail().equalsIgnoreCase(email.trim())).findFirst().orElseThrow(() -> new UsernameNotFoundException("Credenciais inválidas"));
            return User.withUsername(c.getEmail()).password(c.getSenha()).roles(c.getPapel()).build();
        });
    }
    @Bean SecurityFilterChain seguranca(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(a -> a.requestMatchers("/entrar","/cadastro","/css/**","/js/vinculo.js","/error").permitAll().anyRequest().authenticated())
            .formLogin(f -> f.loginPage("/entrar").defaultSuccessUrl("/painel",true).permitAll())
            .logout(l -> l.logoutUrl("/sair").logoutSuccessUrl("/entrar?saiu"))
            .build();
    }
}
