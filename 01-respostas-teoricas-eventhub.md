# Respostas teóricas

Respostas revisadas para as questões 6 a 15. A ideia é explicar os conceitos de forma geral; adapte os exemplos ao enunciado da prova.

## 6. REST e HTTP

Uma API REST organiza a comunicação em torno de recursos identificados por URLs e usa os métodos HTTP para indicar a operação desejada. Os dados são frequentemente trocados em JSON.

- **GET** consulta um recurso ou uma coleção.
- **POST** envia dados para criar um recurso.
- **PUT** substitui ou atualiza a representação de um recurso identificado.
- **DELETE** solicita a remoção de um recurso.

O código de status HTTP comunica o resultado. Exemplos comuns são **200 OK** para uma operação concluída com resposta, **201 Created** para criação, **204 No Content** quando a operação foi concluída sem corpo de resposta, **400 Bad Request** para uma requisição inválida e **404 Not Found** quando o recurso solicitado não foi encontrado.

## 7. JPA e mapeamento objeto-relacional

JPA é uma especificação Java para mapear objetos para tabelas relacionais e persistir dados. Hibernate é uma implementação comum dessa especificação, e Spring Data JPA oferece recursos que simplificam a criação de repositórios.

Relacionamentos são representados com anotações como **@OneToOne**, **@OneToMany**, **@ManyToOne** e **@ManyToMany**. A escolha depende da cardinalidade entre os dados. Em um relacionamento bidirecional, um dos lados é o dono da relação e define a chave estrangeira; o outro pode usar **mappedBy** para apontar para o atributo que mantém esse mapeamento.

Serializar entidades relacionadas diretamente pode gerar respostas muito grandes ou ciclos de referência quando os objetos apontam uns para os outros. DTOs de resposta permitem escolher explicitamente quais dados serão expostos e ajudam a controlar o formato da API.

## 8. Validation

Bean Validation permite declarar restrições para os dados, geralmente por meio de anotações. Exemplos: **@NotBlank** exige texto não vazio, **@Email** verifica o formato de um endereço de e-mail e **@Positive** exige um número positivo. **@Valid** solicita que as restrições do objeto recebido sejam verificadas no ponto de entrada configurado.

Restrições sobre o formato e a presença dos dados costumam ficar nos DTOs. Regras que dependem do estado da aplicação ou de outros dados — como verificar se um registro existe, se há disponibilidade ou se uma operação é permitida — são verificadas na camada de serviço.

## 9. Testes automatizados

Testes automatizados executam verificações repetíveis sobre o comportamento do software. Eles ajudam a encontrar defeitos, registram comportamentos esperados e reduzem o risco de regressões quando o código muda. Eles cobrem os cenários que foram escritos e não garantem, por si só, que o sistema esteja livre de defeitos.

Um teste unitário verifica uma unidade de comportamento de forma isolada. Dependências podem ser simuladas para controlar as respostas e verificar interações, sem iniciar toda a aplicação ou acessar serviços externos.

## 10. Pirâmide de testes

A pirâmide de testes representa uma estratégia com muitos testes unitários, menos testes de integração e poucos testes ponta a ponta.

~~~
                 /\
                /  \       Ponta a ponta (E2E)
               /----\      Integração
              /      \     Unidade
             /________\
~~~

- **Unidade:** verifica uma classe ou comportamento isolado. Em geral, é o nível mais rápido e numeroso.
- **Integração:** verifica se componentes reais colaboram corretamente, por exemplo, aplicação e banco de dados. Costuma ter velocidade e quantidade intermediárias.
- **Ponta a ponta:** percorre o sistema por uma interface ou API como um usuário faria. Costuma ser mais lento e em menor quantidade.

Os níveis se complementam. A pirâmide indica uma proporção geral, não uma contagem fixa para todo projeto.

## 11. JUnit e Mockito

JUnit é uma biblioteca usada para organizar e executar testes Java. Mockito permite criar dependências simuladas, configurar respostas e verificar interações.

- **@Test:** marca um método como teste.
- **@Mock:** cria uma dependência simulada.
- **@InjectMocks:** cria a classe sob teste e injeta nela os mocks disponíveis.
- **when(...).thenReturn(...):** configura o valor retornado por uma chamada simulada.
- **assertEquals(...):** compara o valor esperado com o obtido.
- **assertThrows(...):** verifica se uma operação lança uma exceção do tipo esperado.
- **verify(...):** verifica se uma dependência recebeu determinada chamada.

Em um teste de serviço, por exemplo, pode-se configurar a resposta de um repositório simulado, chamar o método do serviço e conferir o resultado ou a exceção produzida.

## 12. Git e GitHub

Git é um sistema distribuído de controle de versão que registra o histórico de alterações de um projeto. GitHub é uma plataforma que hospeda repositórios Git e oferece recursos para colaboração.

- **Commit:** registro de um conjunto de alterações no histórico.
- **Branch:** linha de trabalho separada, útil para desenvolver uma mudança sem alterar imediatamente a branch principal.
- **Merge:** integração das alterações de uma branch em outra; conflitos podem exigir resolução manual.
- **Pull Request (PR):** proposta para revisar e integrar alterações de uma branch em outra. Não é o comando usado para baixar o projeto para a máquina.

## 13. DevOps e CI/CD

DevOps reúne práticas e princípios culturais que aproximam desenvolvimento e operações, buscando colaboração, automação e ciclos de feedback mais curtos.

- **Continuous Integration (CI):** integra alterações frequentemente e executa verificações automatizadas, como compilação e testes.
- **Continuous Delivery:** mantém as alterações aprovadas prontas para publicação; a implantação em produção pode depender de uma aprovação.
- **Continuous Deployment:** publica automaticamente em produção as alterações que passam pelas verificações e regras definidas.

Em resumo, Continuous Delivery prepara o software para publicação; Continuous Deployment automatiza a publicação em produção.

## 14. GitHub Actions

GitHub Actions automatiza workflows iniciados por eventos do GitHub ou por outros gatilhos configurados.

- **Workflow:** processo automatizado definido em um arquivo YAML.
- **Event:** gatilho que inicia o workflow, como um push ou a abertura de um pull request.
- **Runner:** máquina que executa o workflow.
- **Job:** conjunto de etapas executado em um runner; jobs podem depender de outros jobs.
- **Step:** ação reutilizável ou comando executado dentro de um job.

## 15. Integração contínua e falhas nos testes

Quando um teste falha, o job que executa os testes normalmente termina com falha, e o workflow registra esse resultado. A pessoa desenvolvedora pode consultar os logs, identificar o teste e a mensagem da falha, corrigir o problema e enviar uma nova alteração.

Uma falha não bloqueia automaticamente o merge em toda configuração. Para exigir verificações aprovadas, o repositório precisa configurar as regras de proteção correspondentes. Essa exigência evita integrar alterações que não passaram pelos critérios definidos. Testes reduzem o risco de regressões, mas não garantem ausência total de defeitos.
