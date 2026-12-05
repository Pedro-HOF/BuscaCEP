package br.com.buscacep;

import java.awt.*;
import java.net.URI;
import java.net.http.HttpTimeoutException;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Interface desktop. SwingWorker mantém a janela responsiva durante a requisição. */
public final class TelaPrincipal extends JFrame {
    private final ViaCepService service;
    private final JTextField cep=new JTextField(15), cidade=new JTextField(16), rua=new JTextField(22);
    private final JComboBox<String> uf=new JComboBox<>(new String[]{"MG","AC","AL","AP","AM","BA","CE","DF","ES","GO","MA","MT","MS","PA","PB","PR","PE","PI","RJ","RN","RS","RO","RR","SC","SP","SE","TO"});
    private final JButton buscarCep=new JButton("Buscar CEP"), buscarEndereco=new JButton("Buscar endereço"), limpar=new JButton("Limpar");
    private final JTabbedPane modos=new JTabbedPane(), saidas=new JTabbedPane();
    private final JLabel status=new JLabel("Aguardando consulta."), http=new JLabel("HTTP —"), detalhe=new JLabel("Selecione um endereço na tabela para ver os detalhes.");
    private final JTextField url=new JTextField();
    private final JTextArea json=new JTextArea();
    private final DefaultTableModel modelo=new DefaultTableModel(new String[]{"CEP","Logradouro","Bairro","Cidade","UF","DDD","IBGE","Complemento"},0) {
        @Override public boolean isCellEditable(int r,int c) { return false; }
    };
    private final JTable tabela=new JTable(modelo);
    private final Color azul=new Color(24,52,79), verde=new Color(0,111,89);
    public TelaPrincipal() { this(new ViaCepService()); }
    TelaPrincipal(ViaCepService service) {
        super("BuscaCEP | Cliente REST"); this.service=service;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); setMinimumSize(new Dimension(800,550)); setSize(1030,670); setLocationRelativeTo(null);
        JPanel raiz=new JPanel(new BorderLayout(0,12)); raiz.setBorder(new EmptyBorder(18,22,18,22)); raiz.setBackground(new Color(245,248,251)); setContentPane(raiz);
        JPanel topo=new JPanel(new BorderLayout()); topo.setBackground(azul); topo.setBorder(new EmptyBorder(18,20,18,20));
        JLabel titulo=new JLabel("BuscaCEP"); titulo.setForeground(Color.WHITE); titulo.setFont(titulo.getFont().deriveFont(Font.BOLD,28f)); topo.add(titulo,BorderLayout.WEST);
        JLabel subtitulo=new JLabel("CLIENTE REST  /  ViaCEP"); subtitulo.setForeground(new Color(202,224,240)); topo.add(subtitulo,BorderLayout.EAST); raiz.add(topo,BorderLayout.NORTH);
        JPanel centro=new JPanel(new BorderLayout(0,12)); centro.setOpaque(false); raiz.add(centro);
        JPanel pesquisa=new JPanel(new BorderLayout(0,8)); pesquisa.setOpaque(false);
        JPanel porCep=new JPanel(new FlowLayout(FlowLayout.LEFT,12,14)); porCep.add(new JLabel("CEP:")); porCep.add(cep); porCep.add(buscarCep); porCep.add(new JLabel("Ex.: 01001-000"));
        JPanel porEndereco=new JPanel(new FlowLayout(FlowLayout.LEFT,9,14)); porEndereco.add(new JLabel("UF:")); porEndereco.add(uf); porEndereco.add(new JLabel("Cidade:")); porEndereco.add(cidade); porEndereco.add(new JLabel("Logradouro:")); porEndereco.add(rua); porEndereco.add(buscarEndereco);
        modos.addTab("Consulta por CEP",porCep); modos.addTab("Consulta por endereço",porEndereco); pesquisa.add(modos);
        JPanel meta=new JPanel(new BorderLayout(9,0)); meta.setOpaque(false); meta.add(new JLabel("GET"),BorderLayout.WEST); url.setEditable(false); url.setToolTipText("URL da última requisição"); meta.add(url); meta.add(limpar,BorderLayout.EAST); pesquisa.add(meta,BorderLayout.SOUTH); centro.add(pesquisa,BorderLayout.NORTH);
        tabela.setRowHeight(27); tabela.setAutoCreateRowSorter(true); tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); tabela.getTableHeader().setReorderingAllowed(false);
        int[] larguras={95,220,140,145,45,45,85,125}; for(int j=0;j<larguras.length;j++) tabela.getColumnModel().getColumn(j).setPreferredWidth(larguras[j]);
        tabela.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JPanel resultados=new JPanel(new BorderLayout(0,8)); resultados.add(new JScrollPane(tabela)); detalhe.setBorder(new EmptyBorder(8,8,8,8)); resultados.add(detalhe,BorderLayout.SOUTH);
        json.setEditable(false); json.setFont(new Font(Font.MONOSPACED,Font.PLAIN,13)); json.setLineWrap(true); json.setWrapStyleWord(true); json.setBorder(new EmptyBorder(10,10,10,10));
        saidas.addTab("Endereços encontrados",resultados); saidas.addTab("Resposta JSON / HTTP",new JScrollPane(json)); centro.add(saidas);
        JPanel rodape=new JPanel(new BorderLayout()); rodape.setOpaque(false); status.setForeground(azul); http.setForeground(verde); rodape.add(status); rodape.add(http,BorderLayout.EAST); raiz.add(rodape,BorderLayout.SOUTH);
        buscarCep.addActionListener(e->iniciar(true)); buscarEndereco.addActionListener(e->iniciar(false)); cep.addActionListener(e->iniciar(true)); rua.addActionListener(e->iniciar(false)); limpar.addActionListener(e->limpar());
        tabela.getSelectionModel().addListSelectionListener(e->{ if(!e.getValueIsAdjusting()) atualizarDetalhe(); });
    }
    private void atualizarDetalhe() {
        int r=tabela.getSelectedRow(); if(r<0) { detalhe.setText("Selecione um endereço na tabela para ver os detalhes."); return; }
        r=tabela.convertRowIndexToModel(r);
        detalhe.setText(modelo.getValueAt(r,0)+" | "+modelo.getValueAt(r,1)+" | "+modelo.getValueAt(r,3)+" - "+modelo.getValueAt(r,4)+" | DDD "+modelo.getValueAt(r,5));
    }
    private void limpar() { cep.setText(""); cidade.setText(""); rua.setText(""); uf.setSelectedItem("MG"); url.setText(""); modelo.setRowCount(0); json.setText(""); http.setText("HTTP —"); status.setText("Aguardando consulta."); atualizarDetalhe(); }
    private void ocupado(boolean b) { buscarCep.setEnabled(!b); buscarEndereco.setEnabled(!b); limpar.setEnabled(!b); cep.setEnabled(!b); rua.setEnabled(!b); cidade.setEnabled(!b); uf.setEnabled(!b); setCursor(Cursor.getPredefinedCursor(b?Cursor.WAIT_CURSOR:Cursor.DEFAULT_CURSOR)); }
    private void iniciar(boolean porCep) {
        if(!buscarCep.isEnabled()) return;
        URI destino;
        try { destino=porCep?service.urlCep(cep.getText()):service.urlEndereco((String)uf.getSelectedItem(),cidade.getText(),rua.getText()); }
        catch(IllegalArgumentException e) { modelo.setRowCount(0); json.setText(""); url.setText(""); http.setText("Sem requisição"); status.setText(e.getMessage()); return; }
        modelo.setRowCount(0); json.setText(""); url.setText(destino.toString()); http.setText("HTTP ..."); status.setText("Consultando a API ViaCEP..."); ocupado(true); saidas.setSelectedIndex(0);
        new SwingWorker<ViaCepService.Resposta,Void>() {
            @Override protected ViaCepService.Resposta doInBackground() throws Exception { return service.consultar(destino); }
            @Override protected void done() {
                try {
                    var res=get(); http.setText("HTTP "+res.status()); json.setText(res.json()); json.setCaretPosition(0);
                    for(var d:res.enderecos()) modelo.addRow(new Object[]{d.cep(),d.logradouro(),d.bairro(),d.localidade(),d.uf(),d.ddd(),d.ibge(),d.complemento()});
                    status.setText(res.mensagem()); if(tabela.getRowCount()>0) tabela.setRowSelectionInterval(0,0);
                } catch(InterruptedException e) { Thread.currentThread().interrupt(); status.setText("Consulta interrompida."); http.setText("Sem resposta HTTP"); }
                catch(ExecutionException e) { status.setText(e.getCause() instanceof HttpTimeoutException?"Tempo limite excedido. Tente novamente.":"Falha de comunicação. Verifique a internet e tente novamente."); http.setText("Sem resposta HTTP"); }
                finally { ocupado(false); }
            }
        }.execute();
    }
}
