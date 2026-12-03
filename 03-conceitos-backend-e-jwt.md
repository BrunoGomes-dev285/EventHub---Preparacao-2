# Conceitos gerais de Backend e JWT

Este guia complementa as perguntas da prova. A ideia é reconhecer padrões e adaptar a solução quando o enunciado mudar o cenário.

## 1. Caminho de uma requisição

~~~
Cliente -> HTTP Controller -> Service -> Repository -> Banco
                   DTO         regras       JPA
~~~

1. O Controller recebe método, rota, parâmetros e corpo HTTP.
2. O DTO representa os dados externos da API.
3. O Service aplica as regras e coordena a operação.
4. O Repository consulta ou grava entidades.
5. O Controller converte a resposta e escolhe o status HTTP.

Separar responsabilidades facilita testes e evita colocar regras de negócio no Controller ou SQL no Service.

## 2. Como desmontar uma questão prática

Antes de codificar, identifique:

1. **Recurso:** qual entidade é criada, consultada ou alterada?
2. **Verbo e rota:** GET consulta, POST cria, PUT atualiza, DELETE remove.
3. **Entradas:** ID na URL com @PathVariable, filtros com @RequestParam ou JSON com @RequestBody.
4. **Validação de entrada:** formato, campos obrigatórios e limites.
5. **Regra de negócio:** condições que dependem do estado atual do sistema.
6. **Persistência:** quais consultas e operações o Repository precisa expor?
7. **Resposta:** DTO de saída e status HTTP.
8. **Testes:** cenário de sucesso, cenário de falha e prova de que operação inválida não persistiu.

## 3. Entity, DTO de entrada e DTO de resposta

- **Entity/model:** representa dados persistidos e relações JPA.
- **DTO de entrada/request:** limita e valida o que o cliente pode enviar.
- **DTO de resposta/response:** controla o que a API devolve, sem expor detalhes internos ou relações circulares.

Não é necessário usar o mesmo formato para request e response. Um POST pode receber nome e e-mail, mas responder também com ID, data de criação e ID do recurso relacionado.

## 4. Relacionamentos e lado dono

Em uma relação um-para-muitos, a tabela que tem a chave estrangeira é o lado muitos:

- Um evento tem várias inscrições: @OneToMany.
- Cada inscrição referencia um evento: @ManyToOne.
- O atributo de inscrição aponta para o evento e a coluna FK fica na tabela de inscrição.
- mappedBy indica que o outro lado mantém a chave estrangeira.

Em um @ManyToMany, vários registros de A se relacionam com vários de B, normalmente por uma tabela de junção. Se a associação tem atributos próprios, como data, status ou preço, modele a associação como entidade própria, como Inscricao.

JSON e JPA são assuntos diferentes: uma relação pode estar correta no banco e ainda criar recursão quando as entidades forem serializadas. DTOs de resposta quebram o ciclo ao expor somente IDs ou resumos.

## 5. Carregamento LAZY e EAGER

- **EAGER:** carrega a relação junto com a entidade.
- **LAZY:** busca a relação quando o código a acessa.

@ManyToOne usa EAGER por padrão; @OneToMany usa LAZY por padrão. LAZY reduz carregamentos desnecessários, mas o acesso precisa ocorrer enquanto a sessão/transação pode carregar a relação. Ao construir DTOs, planeje onde a conversão acontece.

## 6. Validação de entrada e regra de domínio

**Bean Validation** verifica a forma do dado recebido: campo vazio, e-mail inválido, número negativo ou data passada. Use restrições no DTO e @Valid no Controller.

**Regra de domínio** verifica se a operação faz sentido no estado atual: e-mail já inscrito, evento lotado, recurso inexistente. Essas decisões pertencem ao Service.

Uma validação de campo não substitui uma regra de negócio. E-mail pode ter formato correto e ainda assim já estar registrado.

## 7. Exceções e status HTTP

Uma exceção expressa uma falha; um handler decide como apresentá-la ao cliente HTTP. Um handler global evita repetir a mesma tradução em cada Controller.

- **404 Not Found:** recurso identificado não existe.
- **400 Bad Request:** corpo ou parâmetro não atende ao formato/restrições esperadas.
- **409 Conflict:** a operação conflita com o estado atual, como vaga esgotada ou duplicidade.
- **500 Internal Server Error:** falha inesperada; não exponha detalhes internos.

Uma classe de exceção personalizada não é obrigatória em toda aplicação. As opções incluem exceção específica com @RestControllerAdvice ou ResponseStatusException para um caso pontual. Escolha um padrão claro e reutilize-o; não mapeie qualquer erro como 404.

## 8. Idempotência e atualização

GET não deve alterar o estado do sistema. PUT costuma representar atualização completa de uma representação e deve ser repetível com o mesmo conteúdo sem criar duplicatas. DELETE deve expressar remoção; uma resposta comum de sucesso sem corpo é 204. As decisões de idempotência e resposta precisam seguir o contrato pedido.

Ao atualizar um evento, inscrições existentes continuam relacionadas ao mesmo evento. Uma regra extra, como impedir reduzir capacidade abaixo do total atual, só deve ser adicionada se o requisito ou a regra de domínio a exigir.

## 9. Testes unitários e Mockito

Um teste unitário de Service não precisa de banco nem de contexto Spring. Mockito simula o Repository. A estrutura Arrange-Act-Assert organiza:

- **Arrange:** preparar entidades, requests e retorno dos mocks.
- **Act:** chamar exatamente o método em teste.
- **Assert:** comparar valores ou confirmar exceção.
- **Verify:** confirmar chamadas importantes, como save, ou que save nunca ocorreu.

Para adaptar um teste, troque o cenário e o retorno do mock, mantenha a chamada real ao Service e ajuste as verificações ao resultado esperado. Testes de falha devem confirmar também que o fluxo não salvou dados inválidos.

## 10. Pirâmide e seleção de testes

Testes de unidade são rápidos e numerosos; testes de integração verificam combinação real de componentes; testes ponta a ponta percorrem a aplicação por uma interface pública e são mais lentos. Concentre a base em testes unitários e use níveis mais altos para fluxos críticos.

Uma lista útil por operação:

- sucesso;
- ID ou relacionamento inexistente;
- dados inválidos;
- regra de domínio violada;
- dependência chamada ou não chamada como esperado.

## 11. Git, CI e automação

Git registra o histórico local e permite branches. GitHub hospeda repositórios e facilita colaboração. PR é uma proposta de integração com revisão.

CI integra alterações frequentemente e executa checks. Um workflow do GitHub Actions é iniciado por um event, roda jobs em runners e executa steps. Se um teste falha, o status do job fica falho; bloquear merge depende de regras de proteção configuradas.

## 12. JWT

JWT é um formato compacto de token com claims. Um token assinado geralmente tem três partes separadas por pontos: header, payload e assinatura.

- **Header:** tipo e algoritmo.
- **Payload:** claims, como subject (sub), issuer (iss), issued-at (iat) e expiration (exp).
- **Signature:** permite verificar que o conteúdo não foi alterado e que foi assinado por alguém com a chave correta.

JWT assinado não é automaticamente criptografado. O payload costuma ser legível após Base64URL; não coloque senhas ou segredos nele.

Fluxo comum:

1. Cliente envia credenciais ao endpoint de login por HTTPS.
2. Servidor autentica usuário e senha.
3. Servidor emite token assinado com subject e expiração.
4. Cliente envia Authorization: Bearer SEU_TOKEN em chamadas protegidas.
5. Filtro/resource server valida assinatura e claims temporais.
6. Spring cria a autenticação do request e aplica regras de autorização.

Autenticação responde “quem é o usuário?”; autorização responde “o que ele pode fazer?”. Um JWT válido identifica uma sessão/usuário, mas ainda é preciso verificar papéis ou permissões.

**Assinatura simétrica (HMAC):** emissor e validador compartilham o mesmo segredo. **Assinatura assimétrica (RSA/ECDSA):** o emissor assina com chave privada e validadores podem conferir com chave pública. Segredos devem ser fortes, guardados fora do repositório e rotacionados conforme a política do sistema.

O template prático de login, emissão, filtro Bearer e proteção de rotas está em [02-templates-praticos-eventhub.md](02-templates-praticos-eventhub.md). JWT é conteúdo complementar: não faz parte dos requisitos do PDF do EventHub.

## 13. Quando adaptar o template

Ao mudar o cenário, adapte as partes que representam a regra:

- nomes dos DTOs e propriedades;
- rota e verbo HTTP;
- Repository e caminho de relacionamento;
- exceção e status HTTP;
- retorno DTO;
- cenários dos testes.

Mantenha o princípio: o Controller fala HTTP, o Service decide as regras, o Repository acessa dados e o teste prova o comportamento esperado.
