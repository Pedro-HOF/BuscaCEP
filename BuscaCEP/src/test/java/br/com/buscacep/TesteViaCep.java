package br.com.buscacep;

import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.nio.charset.StandardCharsets;

/** Testes executáveis sem bibliotecas extras: usa respostas simuladas em HTTP local. */
public class TesteViaCep {
    static final String END = "{\"cep\":\"01001-000\",\"logradouro\":\"Praça da Sé\",\"bairro\":\"Sé\",\"localidade\":\"São Paulo\",\"uf\":\"SP\",\"ddd\":\"11\",\"ibge\":\"3550308\"}";
    static int total;
    static void verificar(boolean ok,String nome) { if(!ok) throw new AssertionError(nome); total++; System.out.println("OK - "+nome); }
    public static void main(String[] args) throws Exception {
        if(args.length>0 && args[0].equals("--real")) {
            var s=new ViaCepService();
            var a=s.consultar(s.urlCep("01001-000")); var b=s.consultar(s.urlEndereco("SP","São Paulo","Praça da Sé"));
            System.out.println(a.status()+" "+a.json()); System.out.println(b.status()+" "+b.json());
            verificar(a.status()==200 && a.enderecos().stream().anyMatch(e->e.cep().equals("01001-000")),"CEP real");
            verificar(b.status()==200 && !b.enderecos().isEmpty(),"Endereço real"); return;
        }
        var servidor=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        servidor.createContext("/ws/", x->{
            String path=x.getRequestURI().getPath(); int status=200; String resposta;
            if(!x.getRequestMethod().equals("GET") || !"application/json".equals(x.getRequestHeaders().getFirst("Accept"))) { status=405; resposta="{}"; }
            else if(path.equals("/ws/01001000/json/")) resposta=END;
            else if(path.equals("/ws/SP/São Paulo/Praça da Sé/json/")) resposta="["+END+","+END.replace("01001-000","01001-001")+"]";
            else if(path.contains("99999999")) resposta="{\"erro\":true}";
            else if(path.contains("99999998")) resposta="{\"erro\":\"true\"}";
            else if(path.contains("11111111")) { status=503; resposta="indisponível"; }
            else if(path.contains("22222222")) resposta="<html>";
            else resposta="[]";
            byte[] bytes=resposta.getBytes(StandardCharsets.UTF_8); x.getResponseHeaders().set("Content-Type","application/json; charset=UTF-8"); x.sendResponseHeaders(status,bytes.length); try(var out=x.getResponseBody()){out.write(bytes);}
        }); servidor.start();
        try {
            var s=new ViaCepService(URI.create("http://127.0.0.1:"+servidor.getAddress().getPort()+"/ws/"));
            var a=s.consultar(s.urlCep("01001-000")); verificar(a.status()==200 && a.enderecos().size()==1 && a.enderecos().get(0).logradouro().equals("Praça da Sé"),"GET por CEP e JSON objeto");
            var uri=s.urlEndereco("sp","São Paulo","Praça da Sé"); verificar(uri.toString().contains("S%C3%A3o%20Paulo") && uri.toString().contains("Pra%C3%A7a%20da%20S%C3%A9"),"Codificação UTF-8 de URL");
            var b=s.consultar(uri); verificar(b.status()==200 && b.enderecos().size()==2,"GET por endereço e JSON lista");
            verificar(s.consultar(s.urlCep("99999999")).mensagem().equals("CEP não encontrado."),"CEP inexistente - booleano");
            verificar(s.consultar(s.urlCep("99999998")).mensagem().equals("CEP não encontrado."),"CEP inexistente - string");
            verificar(s.consultar(s.urlEndereco("MG","Cidade","Rua desconhecida")).enderecos().isEmpty(),"Lista vazia");
            verificar(s.consultar(s.urlCep("11111111")).status()==503,"Falha HTTP 503");
            verificar(s.consultar(s.urlCep("22222222")).mensagem().contains("inesperada"),"Resposta inválida");
            try {s.urlCep("123"); throw new AssertionError();} catch(IllegalArgumentException e){verificar(true,"Validação de CEP");}
            try {s.urlEndereco("SP","A","Rua"); throw new AssertionError();} catch(IllegalArgumentException e){verificar(true,"Validação de endereço");}
            verificar(((java.util.Map<?,?>)Json.ler("{\"x\":\"S\\u00e3o\"}")).get("x").equals("São"),"Escape Unicode JSON");
        } finally { servidor.stop(0); }
        System.out.println(total+" testes aprovados (servidor local simulado).");
    }
}
