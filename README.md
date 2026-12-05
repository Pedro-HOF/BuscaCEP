# BuscaCEP

**Cliente REST para consulta de endereços brasileiros por CEP ou localização.**

O BuscaCEP é uma aplicação desktop desenvolvida em Java que permite consultar endereços brasileiros a partir de um CEP ou encontrar CEPs utilizando informações de endereço, como estado, cidade e logradouro.

A aplicação utiliza a API pública e gratuita [ViaCEP](https://viacep.com.br/) para realizar consultas por meio de requisições HTTP, apresentando os resultados em uma interface gráfica e disponibilizando os dados recebidos no formato JSON.

## Funcionalidades

- **Busca por CEP:** consulta os dados de um endereço utilizando um CEP de oito dígitos.
- **Busca por endereço:** encontra CEPs informando UF, cidade e logradouro.
- **Exibição de resultados:** apresenta os endereços encontrados em uma tabela.
- **Visualização JSON:** permite visualizar a resposta original recebida da API.
- **Informações HTTP:** exibe a URL utilizada e o status HTTP da requisição.
- **Validação de entradas:** verifica os dados informados antes de realizar as consultas.
- **Tratamento de erros:** identifica CEPs inexistentes, entradas inválidas, falhas de conexão, timeouts e respostas inesperadas.
- **Interface responsiva durante consultas:** utiliza SwingWorker para executar as requisições em segundo plano, evitando o congelamento da interface.

## Tecnologias utilizadas

| Tecnologia | Aplicação |
|---|---|
| Java 17+ | Linguagem de programação |
| Java Swing | Desenvolvimento da interface gráfica |
| HttpClient | Comunicação HTTP com a API |
| JSON | Formato de troca de dados |
| ViaCEP API | Serviço externo de consulta de endereços |
| Maven | Gerenciamento e compilação do projeto |
| Apache NetBeans | Ambiente de desenvolvimento |

## API utilizada

O projeto utiliza a API [ViaCEP](https://viacep.com.br/), um serviço gratuito para consulta de informações de endereços brasileiros.

Não é necessário cadastro, token ou chave de autenticação.

### 1. Consulta por CEP

Realiza a busca de um endereço a partir de um CEP de oito dígitos.

**Requisição:**

```http
GET https://viacep.com.br/ws/{cep}/json/
```

**Exemplo:**

```http
GET https://viacep.com.br/ws/01001000/json/
```

### 2. Consulta por endereço

Permite localizar CEPs informando a unidade federativa, cidade e logradouro.

**Requisição:**

```http
GET https://viacep.com.br/ws/{uf}/{cidade}/{logradouro}/json/
```

**Exemplo:**

```http
GET https://viacep.com.br/ws/SP/São Paulo/Praça da Sé/json/
```

A cidade e o logradouro devem possuir pelo menos três caracteres. Os parâmetros são codificados em UTF-8 para compor corretamente a URL.

## Arquitetura do projeto

A aplicação foi organizada em classes com responsabilidades específicas:

| Classe | Responsabilidade |
|---|---|
| `Main` | Inicialização da aplicação |
| `TelaPrincipal` | Interface gráfica e interação com o usuário |
| `ViaCepService` | Gerenciamento das requisições à API ViaCEP |
| `Endereco` | Representação dos dados de endereço |
| `Json` | Interpretação das respostas JSON |

A comunicação com a API é realizada por meio de requisições HTTPS GET. O processamento ocorre em segundo plano utilizando SwingWorker, enquanto a interface gráfica permanece disponível para o usuário.

A aplicação não utiliza banco de dados local nem servidor próprio, pois os dados são obtidos diretamente da API ViaCEP.

## Pré-requisitos

Para executar o projeto, é necessário ter:

- Java JDK 17 ou superior.
- Conexão com a internet para realizar consultas.
- Apache NetBeans (opcional, caso deseje abrir e modificar o código-fonte).

## Como executar

### Opção 1: Executar pelo arquivo JAR

1. Baixe ou clone este repositório.
2. Extraia os arquivos, caso necessário.
3. Abra um terminal na pasta do projeto.
4. Verifique se o Java está instalado:

```bash
java -version
```

5. Execute a aplicação:

```bash
java -jar dist/BuscaCEP.jar
```

No Windows, também é possível iniciar a aplicação executando o arquivo `executar.bat`, quando disponível.

### Opção 2: Executar pelo Apache NetBeans

1. Abra o Apache NetBeans.
2. Acesse **File > Open Project**.
3. Selecione a pasta `BuscaCEP`, que contém o arquivo `pom.xml`.
4. Clique em **Run Project (F6)**.

A classe principal do projeto é:

```java
br.com.buscacep.Main
```

Para gerar novamente o arquivo JAR, utilize a opção **Clean and Build**. O artefato compilado será disponibilizado em:

```text
target/BuscaCEP.jar
```

## Testes

Foram realizados testes para verificar o funcionamento das principais operações da aplicação.

| Teste | Entrada | Resultado esperado |
|---|---|---|
| Busca por CEP | `01001-000` | Endereço da Praça da Sé, São Paulo/SP |
| Busca por endereço | SP / São Paulo / Praça da Sé | Lista de endereços encontrados |
| CEP inválido | `123` | Aviso de formato inválido |
| CEP inexistente | `99999999` | Mensagem de CEP não encontrado |
| Falha de conexão | Sem internet | Aviso de falha ou timeout |

**Validação técnica:** o projeto foi compilado com JDK 21, utilizando Java 17 como alvo de compilação. Foram aprovados 11 testes automatizados utilizando um servidor HTTP local simulado.

Para repetir os testes locais, execute:

```bash
testar.bat
```

Para realizar os testes utilizando o serviço real da ViaCEP:

```bash
testar.bat --real
```

> Observação: a validação automatizada foi realizada com servidor local simulado. As consultas diretamente ao serviço ViaCEP ainda precisam ser verificadas em um ambiente com acesso ao serviço.

## Objetivo acadêmico

O BuscaCEP foi desenvolvido como atividade prática da disciplina de **Sistemas Distribuídos**, do curso de Ciência da Computação da Pontifícia Universidade Católica de Minas Gerais (PUC Minas).

O projeto tem como objetivo aplicar conceitos de comunicação entre sistemas por meio de serviços Web REST, utilizando requisições HTTP, transferência de dados em JSON e integração com uma API externa.

## Referências

- [ViaCEP – Webservice CEP e IBGE gratuito](https://viacep.com.br/)
- [Oracle – Java SE 17 API: HttpClient](https://docs.oracle.com/en/java/javase/17/docs/api/java.net.http/java/net/http/HttpClient.html)

---

**Desenvolvido por Pedro Henrique de Oliveira Fonseca e Pedro Victor Costa Barbosa**

Ciência da Computação – PUC Minas  
Poços de Caldas – MG | 2026
