# Templates práticos - Spring Boot e EventHub

Este guia reúne padrões que podem ser adaptados quando a prova mudar nomes, rotas ou regras. Primeiro identifique a entidade, os dados de entrada, a operação e as regras; depois adapte o template.

O projeto EventHub usa Java 21, Spring Boot, Maven, Spring Web, Spring Data JPA, Validation, H2, JUnit 5 e Mockito. Você informou que os testes solicitados passaram após a implementação.

## 1. Fluxo em camadas

~~~
Cliente HTTP
    -> Controller: rota, parâmetros, DTOs, status HTTP
    -> Service: regras de negócio e coordenação
    -> Repository: consulta e persistência
    -> Banco de dados
~~~

O Controller traduz HTTP para chamadas de aplicação. O Service decide o que deve acontecer. O Repository executa operações de persistência.

## 2. Rotas do EventHub

| Método | Rota | Operação |
|---|---|---|
| GET | /api/eventos | listar eventos |
| POST | /api/eventos | cadastrar evento |
| GET | /api/eventos/{id} | buscar evento |
| PUT | /api/eventos/{id} | atualizar evento |
| DELETE | /api/eventos/{id} | excluir evento |
| POST | /api/eventos/{id}/inscricoes | inscrever participante |
| GET | /api/eventos/{id}/inscricoes | listar inscrições do evento |
| DELETE | /api/inscricoes/{id} | cancelar inscrição |

POST e GET de inscrições compartilham a rota, mas o verbo HTTP diferencia as ações. O DELETE tem outro caminho-base, então o Controller de inscrições não usa um único prefixo comum na classe.

## 3. DTOs de entrada com Validation

Um DTO de entrada descreve o corpo que a API aceita. O Controller aplica **@Valid** junto de **@RequestBody**.

~~~java
public record EventoRequest(
        @NotBlank @Size(min = 3) String nome,
        @NotBlank String descricao,
        @NotNull @FutureOrPresent LocalDate data,
        @NotNull @Positive Integer capacidade,
        @NotBlank String local
) {}
~~~

~~~java
public record InscricaoRequest(
        @NotBlank String nomeParticipante,
        @NotBlank @Email String email
) {}
~~~

Adicione os imports de jakarta.validation.constraints e java.time.LocalDate. No Controller:

~~~java
public EventoResponse atualizar(
        @PathVariable Long id,
        @Valid @RequestBody EventoRequest request) {
    return EventoResponse.from(service.atualizar(id, request));
}
~~~

O **@Valid** deve ficar junto do DTO do corpo, não junto do ID do caminho. Bean Validation responde normalmente com 400 Bad Request quando o corpo não passa pelas restrições.

## 4. DTOs de resposta e JSON sem ciclo

Quando duas entidades apontam uma para a outra, retornar ambas diretamente pode fazer o JSON repetir o relacionamento sem fim. Um DTO de resposta decide exatamente quais campos a API expõe.

~~~java
public record EventoResponse(
        Long id, String nome, String descricao,
        LocalDate data, Integer capacidade, String local
) {
    public static EventoResponse from(Evento evento) {
        return new EventoResponse(
                evento.getId(), evento.getNome(), evento.getDescricao(),
                evento.getData(), evento.getCapacidade(), evento.getLocal()
        );
    }
}
~~~

~~~java
public record InscricaoResponse(
        Long id, String nomeParticipante, String email,
        LocalDate dataInscricao, Long eventoId
) {
    public static InscricaoResponse from(Inscricao inscricao) {
        return new InscricaoResponse(
                inscricao.getId(), inscricao.getNomeParticipante(),
                inscricao.getEmail(), inscricao.getDataInscricao(),
                inscricao.getEvento().getId()
        );
    }
}
~~~

O evento não inclui a lista de inscrições na resposta; a lista tem endpoint próprio. A inscrição inclui apenas eventoId, nunca o objeto Evento inteiro.

Mapeamento de lista:

~~~java
return service.listar().stream()
        .map(EventoResponse::from)
        .toList();
~~~

Mapeamento de criação:

~~~java
EventoResponse resposta = EventoResponse.from(service.cadastrar(request));
return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
~~~

No Controller de inscrições, use InscricaoResponse::from para a listagem e o cadastro.

## 5. Relação JPA

A chave estrangeira pertence à inscrição:

~~~java
// Em Inscricao
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "evento_id", nullable = false)
private Evento evento;
~~~

~~~java
// Em Evento
@OneToMany(mappedBy = "evento")
private List<Inscricao> inscricoes = new ArrayList<>();
~~~

**mappedBy** usa o nome do atributo Java evento. A chave SQL é evento_id. **FetchType.LAZY** evita carregar a entidade relacionada automaticamente quando ela não for acessada; **@ManyToOne** sem esse parâmetro usa EAGER por padrão.

Evento e inscrição não formam um @ManyToMany direto: inscrição tem dados próprios, como participante, e-mail e data, e funciona como entidade associativa.

## 6. Métodos de repositório derivados

~~~java
List<Inscricao> findByEvento_Id(Long eventoId);
long countByEvento_Id(Long eventoId);
boolean existsByEvento_IdAndEmailIgnoreCase(Long eventoId, String email);
~~~

O sublinhado torna explícito o caminho inscricao.evento.id. O Spring Data deriva a consulta pelo nome do método.

## 7. Regras no Service de inscrição

Ordem do fluxo:

1. Buscar o evento; se não existir, interromper com 404.
2. Impedir evento cuja data já passou.
3. Impedir e-mail duplicado dentro do mesmo evento.
4. Comparar inscrições atuais com a capacidade.
5. Criar a inscrição, associá-la ao evento e só então salvar.

~~~java
public Inscricao inscrever(Long eventoId, InscricaoRequest request) {
    Evento evento = eventoRepository.findById(eventoId)
            .orElseThrow(() -> new EventoNaoEncontradoException(
                    "Evento não encontrado: " + eventoId));

    if (evento.getData().isBefore(LocalDate.now())) {
        throw new RegraInscricaoException(
                "Não é possível se inscrever em um evento que já ocorreu");
    }

    if (inscricaoRepository.existsByEvento_IdAndEmailIgnoreCase(
            eventoId, request.email())) {
        throw new RegraInscricaoException(
                "Este e-mail já está inscrito neste evento");
    }

    if (inscricaoRepository.countByEvento_Id(eventoId)
            >= evento.getCapacidade()) {
        throw new RegraInscricaoException("O evento está lotado");
    }

    Inscricao inscricao = new Inscricao();
    inscricao.setEvento(evento);
    inscricao.setNomeParticipante(request.nomeParticipante());
    inscricao.setEmail(request.email());
    inscricao.setDataInscricao(LocalDate.now());

    return inscricaoRepository.save(inscricao);
}
~~~

isBefore(hoje) aceita evento que acontece hoje. O save fica depois das regras, então inscrições inválidas não são persistidas.

## 8. Exceções e respostas HTTP

Um **@RestControllerAdvice** centraliza a tradução entre exceções e HTTP.

~~~java
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(EventoNaoEncontradoException.class)
    public ResponseEntity<String> tratarNaoEncontrado(
            EventoNaoEncontradoException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(exception.getMessage());
    }

    @ExceptionHandler(RegraInscricaoException.class)
    public ResponseEntity<String> tratarConflito(
            RegraInscricaoException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(exception.getMessage());
    }
}
~~~

Use uma exceção específica para uma situação específica; o tipo no **@ExceptionHandler** deve corresponder ao parâmetro do método. **ResponseStatusException** é outra opção do Spring para um caso pontual, por exemplo inscrição inexistente:

~~~java
Inscricao inscricao = inscricaoRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Inscrição não encontrada"));
inscricaoRepository.delete(inscricao);
~~~

Status comuns: recurso inexistente 404; DTO inválido 400; estado que conflita com a operação, como evento lotado ou inscrição duplicada, 409; criação 201; exclusão bem-sucedida sem corpo 204.

## 9. Controller: estrutura de resposta

~~~java
@GetMapping("/{id}")
public EventoResponse buscarPorId(@PathVariable Long id) {
    return EventoResponse.from(service.buscarPorId(id));
}

@DeleteMapping("/{id}")
public ResponseEntity<Void> excluir(@PathVariable Long id) {
    service.excluir(id);
    return ResponseEntity.noContent().build();
}
~~~

Para inscrição:

~~~java
@PostMapping("/api/eventos/{id}/inscricoes")
public ResponseEntity<InscricaoResponse> inscrever(
        @PathVariable Long id,
        @Valid @RequestBody InscricaoRequest request) {
    InscricaoResponse resposta =
            InscricaoResponse.from(service.inscrever(id, request));
    return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
}
~~~

## 10. Template de teste unitário JUnit + Mockito

~~~java
@ExtendWith(MockitoExtension.class)
class AlgumServiceTest {
    @Mock
    private AlgumRepository repository;

    @InjectMocks
    private AlgumService service;

    @Test
    void deveExecutarCenarioEsperado() {
        // Arrange: cenário e comportamento dos mocks
        when(repository.buscar(1L)).thenReturn(Optional.of(objeto));

        // Act: uma chamada ao método sob teste
        Resultado resultado = service.executar(1L);

        // Assert: resultado, exceção ou estado
        assertEquals(valorEsperado, resultado.valor());

        // Verify: interação necessária com dependência
        verify(repository).buscar(1L);
    }
}
~~~

Para verificar erro:

~~~java
assertThrows(RegraInscricaoException.class,
        () -> service.inscrever(eventoId, request));
verify(inscricaoRepository, never()).save(any(Inscricao.class));
~~~

Arrange configura mocks; Act chama o método; Assert compara resultado ou exceção; Verify confere chamadas importantes.

### Cenários solicitados para EventHub

| Teste | Configuração do mock | Verificação principal |
|---|---|---|
| Buscar evento existente (já havia um teste) | findById devolve evento | ID e dados conferidos |
| Buscar evento inexistente | findById devolve Optional.empty() | EventoNaoEncontradoException |
| Cadastrar evento válido | save devolve a entidade recebida | campos mapeados e save chamado |
| Inscrever com sucesso | evento futuro, e-mail novo, vaga livre | campos, evento e save |
| Inscrição duplicada | consulta de duplicidade devolve true | RegraInscricaoException, nenhum save |
| Evento lotado | duplicidade false, contagem = capacidade | RegraInscricaoException, nenhum save |
| Evento inexistente | busca do evento vazia | EventoNaoEncontradoException, nenhum save |
| Evento passado | evento com data anterior a hoje | RegraInscricaoException, nenhum save |

O enunciado pede sete cenários adicionais ao teste de sucesso de busca que já vinha no projeto. São testes unitários: mocks de repositório, sem @SpringBootTest e sem banco.

## 11. JWT - template opcional, fora do escopo EventHub

Este é um exemplo educacional para outro projeto. O projeto da prova não pede JWT. O fluxo completo é: autenticar credenciais, emitir token assinado, enviar o token como Bearer e validar assinatura/expiração antes de autorizar a rota. O exemplo usa um usuário em memória apenas para demonstrar; não é configuração de produção.

Referências: [documentação oficial do Spring Security sobre JWT Bearer](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html) e [README oficial do JJWT](https://github.com/jwtk/jjwt).

### Dependências Maven

Spring Boot gerencia a versão de Spring Security. O JJWT 0.13.0 usa os três artefatos abaixo:

~~~xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.13.0</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.13.0</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.13.0</version>
    <scope>runtime</scope>
</dependency>
~~~

Configure um segredo Base64 gerado aleatoriamente, de pelo menos 32 bytes antes da codificação. Guarde-o como variável de ambiente JWT_SECRET_BASE64; não coloque uma chave real no Git.

~~~properties
app.jwt.secret=${JWT_SECRET_BASE64}
~~~

### Login DTOs

~~~java
package br.edu.eventhub.security.dto;

public record LoginRequest(String username, String password) {}
~~~

~~~java
package br.edu.eventhub.security.dto;

public record TokenResponse(String accessToken, String tokenType) {}
~~~

Salve cada record público em seu próprio arquivo.

### Serviço de token

~~~java
package br.edu.eventhub.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtService {
    private final SecretKey key;

    public JwtService(@Value("${app.jwt.secret}") String secretBase64) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretBase64));
    }

    public String gerarToken(String username) {
        Date agora = new Date();
        Date expiracao = new Date(agora.getTime() + 15 * 60 * 1000L);

        return Jwts.builder()
                .issuer("eventhub-demo")
                .subject(username)
                .issuedAt(agora)
                .expiration(expiracao)
                .signWith(key)
                .compact();
    }

    public String extrairUsername(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public boolean ehValido(String token, String username) {
        return username.equals(extrairUsername(token));
    }
}
~~~

O parser verifica a assinatura e as claims temporais, incluindo expiração. Keys.hmacShaKeyFor recebe bytes de uma chave criptográfica Base64; não use uma senha comum como chave.

### Filtro Bearer

~~~java
package br.edu.eventhub.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        String token = header.substring(7);
        try {
            String username = jwtService.extrairUsername(token);
            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails user = userDetailsService.loadUserByUsername(username);
                if (jwtService.ehValido(token, user.getUsername())) {
                    var authentication =
                            new UsernamePasswordAuthenticationToken(
                                    user, null, user.getAuthorities());
                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request));
                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);
                }
            }
        } catch (JwtException | UsernameNotFoundException exception) {
            SecurityContextHolder.clearContext();
        }

        chain.doFilter(request, response);
    }
}
~~~

### Segurança e usuário de demonstração

~~~java
package br.edu.eventhub.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.InMemoryUserDetailsManager;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(PasswordEncoder encoder) {
        UserDetails aluno = User.withUsername("aluno")
                .password(encoder.encode("troque-esta-senha"))
                .roles("USER")
                .build();
        return new InMemoryUserDetailsManager(aluno);
    }

    @Bean
    AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtService jwtService,
            UserDetailsService users) throws Exception {
        JwtAuthenticationFilter jwtFilter =
                new JwtAuthenticationFilter(jwtService, users);

        http.csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/auth/login")
                        .permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(jwtFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
~~~

### Endpoint de login

~~~java
package br.edu.eventhub.security;

import br.edu.eventhub.security.dto.LoginRequest;
import br.edu.eventhub.security.dto.TokenResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @PostMapping("/login")
    public TokenResponse login(@RequestBody LoginRequest request) {
        Authentication autenticacao =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.username(), request.password()));

        return new TokenResponse(
                jwtService.gerarToken(autenticacao.getName()),
                "Bearer");
    }
}
~~~

O login aceita username e senha, Spring confere a senha com BCrypt e, se válida, a aplicação devolve o token. Nas outras rotas, o cliente envia Authorization: Bearer SEU_TOKEN. Em produção, use usuários persistidos, segredo fora do código, expiração adequada, HTTPS e política de renovação/revogação.
