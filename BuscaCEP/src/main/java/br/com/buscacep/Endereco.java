package br.com.buscacep;

import java.util.Map;

/** Representação local dos campos de endereço retornados pela ViaCEP. */
public record Endereco(String cep, String logradouro, String complemento,
        String bairro, String localidade, String uf, String ddd, String ibge) {
    static Endereco deJson(Map<?, ?> dados) {
        return new Endereco(campo(dados,"cep"), campo(dados,"logradouro"),
            campo(dados,"complemento"), campo(dados,"bairro"),
            campo(dados,"localidade"), campo(dados,"uf"), campo(dados,"ddd"),
            campo(dados,"ibge"));
    }
    private static String campo(Map<?, ?> dados, String chave) {
        Object valor = dados.get(chave);
        return valor == null ? "" : valor.toString();
    }
}
