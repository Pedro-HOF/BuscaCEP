# BuscaCEP — Cliente REST

Projeto desktop de Sistemas Distribuídos. Java 17+, Swing, HttpClient e ViaCEP.

## Executar no Windows
1. Extraia o ZIP inteiro. Instale JDK 17 ou superior e confirme `java -version`.
2. Clique em `executar.bat` ou execute `java -jar dist/BuscaCEP.jar` no terminal aberto na pasta BuscaCEP.
3. É necessária conexão à internet para consultas reais. Não há API key.

## Abrir no NetBeans
File > Open Project > selecione a pasta BuscaCEP (a que contém pom.xml). Use um JDK 17 ou superior. Clique em Run Project (F6). A classe principal é `br.com.buscacep.Main`. O Maven pode precisar baixar seus plugins na primeira compilação. Para gerar novo JAR, use Clean and Build; o arquivo fica em `target/BuscaCEP.jar`. O JAR pré-compilado está em `dist/BuscaCEP.jar`.

## Teste operacional
- Consulta por CEP: 01001-000; espere endereço na Praça da Sé, São Paulo/SP.
- Consulta por endereço: UF SP, cidade São Paulo, logradouro Praça da Sé; espere uma lista de endereços.
- CEP 123: validação local, nenhuma requisição.
- CEP 99999999: espera-se CEP não encontrado (se serviço disponível).
- Na aba Resposta JSON / HTTP, confira o corpo recebido; a URL e o status aparecem na janela.
- Sem internet: deve aparecer mensagem de falha de comunicação ou tempo limite.

## Testes de desenvolvimento
Com JDK instalado, execute `testar.bat` (Windows) ou `./testar.sh` (Linux/macOS). Os 11 testes usam um servidor HTTP local com respostas simuladas, não a ViaCEP real. Para testar a API real pelo terminal, execute `testar.bat --real` ou `./testar.sh --real`. Os resultados reais dependem da disponibilidade do serviço e não foram verificados no ambiente de desenvolvimento, que estava sem acesso direto à internet.

## Estrutura
- Main: inicialização Swing.
- TelaPrincipal: interface, validação e SwingWorker para não bloquear a interface.
- ViaCepService: URLs, GET, HttpClient, timeout e interpretação da resposta.
- Endereco: modelo de dados.
- Json: leitor JSON sem bibliotecas externas.
- TesteViaCep: testes executáveis com servidor local e opção real.

Documentação oficial: https://viacep.com.br/
Não faça consultas em massa: o provedor pode limitar o acesso. O aplicativo só envia requisições sob ação do usuário.

Projeto desenvolvido com apoio do ChatGPT (OpenAI). Revise o código e faça os testes reais antes da entrega.
