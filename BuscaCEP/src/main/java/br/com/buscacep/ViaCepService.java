package br.com.buscacep;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;

/** Camada cliente REST: constrói URLs, envia GET e interpreta a resposta. */
public final class ViaCepService {
    public static final String BASE = "https://viacep.com.br/ws/";
    private final URI base;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
    public ViaCepService() { this(URI.create(BASE)); }
    // Permite testar o cliente com um servidor HTTP local, sem acessar a internet.
    ViaCepService(URI base) { this.base=base; }
    public record Resposta(URI url, int status, String json, List<Endereco> enderecos, String mensagem) {}
    public URI urlCep(String cep) {
        cep=cep.strip();
        if (!cep.matches("[0-9]{5}-?[0-9]{3}")) throw new IllegalArgumentException("Informe um CEP com 8 dígitos (ex.: 01001-000).");
        return base.resolve(cep.replace("-", "")+"/json/");
    }
    public URI urlEndereco(String uf, String cidade, String rua) {
        uf=uf.strip().toUpperCase(Locale.ROOT); cidade=cidade.strip(); rua=rua.strip();
        if (!Set.of("AC","AL","AP","AM","BA","CE","DF","ES","GO","MA","MT","MS","MG","PA","PB","PR","PE","PI","RJ","RN","RS","RO","RR","SC","SP","SE","TO").contains(uf))
            throw new IllegalArgumentException("Selecione uma UF válida.");
        if(cidade.length()<3 || rua.length()<3) throw new IllegalArgumentException("Cidade e logradouro precisam de pelo menos 3 caracteres.");
        return base.resolve(uf+"/"+codificar(cidade)+"/"+codificar(rua)+"/json/");
    }
    private static String codificar(String texto) {
        return URLEncoder.encode(texto, StandardCharsets.UTF_8).replace("+", "%20");
    }
    public Resposta consultar(URI url) throws IOException, InterruptedException {
        HttpRequest req=HttpRequest.newBuilder(url).timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json").GET().build();
        HttpResponse<String> res=http.send(req,HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        int status=res.statusCode(); String corpo=res.body();
        if(status!=200) return new Resposta(url,status,corpo,List.of(),"A API retornou HTTP "+status+". Confira os dados ou tente novamente.");
        List<Endereco> encontrados=new ArrayList<>();
        try {
            Object dados=Json.ler(corpo);
            if(dados instanceof Map<?,?> m) {
                if("true".equalsIgnoreCase(String.valueOf(m.get("erro"))))
                    return new Resposta(url,status,corpo,List.of(),"CEP não encontrado.");
                encontrados.add(endereco(m));
            } else if(dados instanceof List<?> lista) {
                for(Object item:lista) {
                    if(!(item instanceof Map<?,?> m)) throw new IllegalArgumentException();
                    encontrados.add(endereco(m));
                }
            } else throw new IllegalArgumentException();
        } catch(IllegalArgumentException e) {
            return new Resposta(url,status,corpo,List.of(),"A API retornou uma representação JSON inesperada.");
        }
        return new Resposta(url,status,corpo,List.copyOf(encontrados),encontrados.isEmpty()?"Nenhum endereço encontrado.":encontrados.size()+" endereço(s) encontrado(s).");
    }
    private static Endereco endereco(Map<?,?> m) {
        if (!(m.get("cep") instanceof String cep) || cep.isBlank()) throw new IllegalArgumentException();
        return Endereco.deJson(m);
    }
}
