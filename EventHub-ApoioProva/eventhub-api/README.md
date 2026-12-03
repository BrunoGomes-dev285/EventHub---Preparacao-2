# EventHub API

API REST para gerenciamento de eventos e inscrições, desenvolvida como projeto acadêmico com Spring Boot.

## Funcionalidades

- Cadastrar, listar, consultar, atualizar e excluir eventos.
- Inscrever participantes em eventos.
- Listar as inscrições de um evento e cancelar uma inscrição.
- Validar os dados recebidos e aplicar regras de negócio para inscrições.
- Retornar DTOs para controlar os dados expostos pela API.

## Tecnologias

- Java 21
- Spring Boot 3.5
- Spring Web
- Spring Data JPA e Hibernate
- Bean Validation
- H2 em memória
- Maven
- JUnit e Mockito para testes

## Organização do código

O código principal está em `src/main/java/br/edu/eventhub`:

| Pacote | Responsabilidade |
| --- | --- |
| `controller` | Recebe requisições HTTP e monta as respostas da API. |
| `dto` | Define os objetos de entrada e saída da API. |
| `model` | Contém as entidades persistidas com JPA. |
| `repository` | Acessa e consulta os dados persistidos. |
| `service` | Implementa operações e regras de negócio. |
| `exception` | Contém exceções da aplicação e o tratamento global de erros. |

Os testes automatizados ficam em `src/test/java`.

## Executar a aplicação

É necessário ter Java 21 e Maven instalados. Na pasta deste módulo, execute:

```bash
mvn spring-boot:run
```

Por padrão, a aplicação inicia em `http://localhost:8080`.

## Endpoints

### Eventos

| Método | Caminho | Operação |
| --- | --- | --- |
| `GET` | `/api/eventos` | Lista eventos. |
| `GET` | `/api/eventos/{id}` | Consulta um evento pelo identificador. |
| `POST` | `/api/eventos` | Cadastra um evento. |
| `PUT` | `/api/eventos/{id}` | Atualiza um evento existente. |
| `DELETE` | `/api/eventos/{id}` | Exclui um evento. |

Exemplo de corpo para cadastro ou atualização:

```json
{
  "nome": "Festival de Tecnologia",
  "descricao": "Palestras e atividades sobre tecnologia",
  "data": "2099-10-15",
  "capacidade": 120,
  "local": "Auditório Central"
}
```

Os campos são validados: nome e descrição não podem ficar em branco, o nome deve ter pelo menos três caracteres, a data deve ser hoje ou futura, a capacidade deve ser positiva e o local não pode ficar em branco.

### Inscrições

| Método | Caminho | Operação |
| --- | --- | --- |
| `GET` | `/api/eventos/{id}/inscricoes` | Lista as inscrições de um evento. |
| `POST` | `/api/eventos/{id}/inscricoes` | Inscreve um participante no evento. |
| `DELETE` | `/api/inscricoes/{id}` | Cancela uma inscrição. |

Exemplo de corpo para inscrição:

```json
{
  "nomeParticipante": "Ana Silva",
  "email": "ana@example.com"
}
```

A inscrição exige nome e e-mail válidos. O serviço também verifica se o evento existe, se ainda não ocorreu, se o e-mail ainda não foi usado naquele evento e se há vagas disponíveis.

## Respostas e erros

As respostas de eventos e inscrições usam DTOs para expor os dados necessários sem serializar diretamente os relacionamentos entre entidades.

O tratamento global converte `EventoNaoEncontradoException` em `404 Not Found` e `RegraInscricaoException` em `409 Conflict`. Para criação bem-sucedida, os controllers retornam `201 Created`; para exclusão bem-sucedida, retornam `204 No Content`.

## Banco de dados de desenvolvimento

A configuração padrão usa H2 em memória. Os dados são temporários e podem ser perdidos quando a aplicação é encerrada. O console do H2 está habilitado em:

```text
http://localhost:8080/h2-console
```

Configuração JDBC padrão: `jdbc:h2:mem:eventhub`, usuário `sa`, senha vazia.

## Executar os testes

Na pasta do módulo, execute:

```bash
mvn test
```

Os testes de serviço estão organizados por funcionalidade em `EventoServiceTest` e `InscricaoServiceTest`.
