package br.com.buscacep;

import java.util.*;

/** Leitor JSON pequeno, sem dependências externas. Aceita objetos, listas e valores JSON. */
final class Json {
    private final String s;
    private int i;
    private Json(String s) { this.s = s; }
    static Object ler(String s) {
        Json p = new Json(s);
        Object v = p.valor(); p.espacos();
        if (p.i != s.length()) throw p.erro();
        return v;
    }
    private void espacos() { while (i < s.length() && " \r\n\t".indexOf(s.charAt(i)) >= 0) i++; }
    private boolean aceita(char c) { espacos(); if (i < s.length() && s.charAt(i)==c) { i++; return true; } return false; }
    private void exige(char c) { if (!aceita(c)) throw erro(); }
    private IllegalArgumentException erro() { return new IllegalArgumentException("JSON inválido na posição " + i); }
    private Object valor() {
        espacos(); if (i >= s.length()) throw erro();
        return switch (s.charAt(i)) {
            case '{' -> objeto(); case '[' -> lista(); case '"' -> texto();
            case 't' -> literal("true", Boolean.TRUE); case 'f' -> literal("false", Boolean.FALSE);
            case 'n' -> literal("null", null); default -> numero();
        };
    }
    private Object literal(String t, Object v) { if (!s.startsWith(t,i)) throw erro(); i+=t.length(); return v; }
    private Map<String,Object> objeto() {
        exige('{'); Map<String,Object> m = new LinkedHashMap<>();
        if (aceita('}')) return m;
        do { String k=texto(); exige(':'); m.put(k,valor()); } while (aceita(','));
        exige('}'); return m;
    }
    private List<Object> lista() {
        exige('['); List<Object> l=new ArrayList<>();
        if (aceita(']')) return l;
        do { l.add(valor()); } while (aceita(','));
        exige(']'); return l;
    }
    private String texto() {
        exige('"'); StringBuilder b=new StringBuilder();
        while (i<s.length()) {
            char c=s.charAt(i++);
            if (c=='"') return b.toString();
            if (c<32) throw erro();
            if (c!='\\') { b.append(c); continue; }
            if (i>=s.length()) throw erro();
            c=s.charAt(i++);
            switch(c) {
                case '"','\\','/' -> b.append(c);
                case 'b' -> b.append('\b'); case 'f' -> b.append('\f');
                case 'n' -> b.append('\n'); case 'r' -> b.append('\r'); case 't' -> b.append('\t');
                case 'u' -> { if(i+4>s.length()) throw erro();
                    try { b.append((char)Integer.parseInt(s.substring(i,i+4),16)); } catch(NumberFormatException e) { throw erro(); } i+=4; }
                default -> throw erro();
            }
        }
        throw erro();
    }
    private Number numero() {
        var m=java.util.regex.Pattern.compile("-?(?:0|[1-9][0-9]*)(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?").matcher(s);
        m.region(i,s.length()); if(!m.lookingAt()) throw erro();
        i=m.end(); return new java.math.BigDecimal(m.group());
    }
}
