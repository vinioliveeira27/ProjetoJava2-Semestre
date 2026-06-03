package main;

import exception.*;
import interfaces.Pagavel;
import model.*;
import service.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.regex.*;

public class LojaApp {

    static EstoqueService estoqueService = new EstoqueService();
    static ClienteService clienteService = new ClienteService();
    static PedidoService  pedidoService  = new PedidoService();

    static final String ADM_USUARIO = "admin";
    static final String ADM_SENHA   = "1234";
    static final String TITULO      = "🧱 Depósito Do Saulo";

    // ─────────────────────────── CORES / ESTILOS ───────────────────────────
    static final Color COR_FUNDO    = new Color(245, 241, 234);
    static final Color COR_PRIMARIA = new Color(180, 100, 30);
    static final Color COR_ERRO     = new Color(180, 30, 30);
    static final Color COR_OK       = new Color(34, 120, 34);
    static final Font  FONTE_MONO   = new Font(Font.MONOSPACED, Font.PLAIN, 13);
    static final Font  FONTE_LABEL  = new Font("SansSerif", Font.BOLD, 12);

    // ─────────────────────────── ÍCONE CUSTOMIZADO ─────────────────────────
    static final ImageIcon ICONE_PERGUNTA = carregarIcone(48);
    static final ImageIcon ICONE_TELA     = carregarIcone(64);

    private static ImageIcon carregarIcone(int tamanho) {
        String caminho = "C:\\Users\\10471\\Downloads\\ChatGPT Image 3 de jun. de 2026, 19_11_50.png";
        java.io.File arquivo = new java.io.File(caminho);
        if (!arquivo.exists()) return null;
        ImageIcon original = new ImageIcon(caminho);
        Image img = original.getImage().getScaledInstance(tamanho, tamanho, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  MAIN / MENUS PRINCIPAIS
    // ═══════════════════════════════════════════════════════════════════════

    /** Exceção interna usada para sinalizar retorno ao menu inicial. */
    static class VoltarMenuInicial extends RuntimeException {}

    public static void main(String[] args) {
        while (true) {
            String[] opcoes = {"Entrar", "Sair"};
            int escolha = JOptionPane.showOptionDialog(null,
                    "Bem-vindo ao Depósito do Saulo!\n\nSua loja completa de materiais de construção.",
                    TITULO, JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    ICONE_TELA, opcoes, opcoes[0]);
            if (escolha == 0) {
                try { menuEntrar(); } catch (VoltarMenuInicial ignored) {}
            } else {
                JOptionPane.showMessageDialog(null,
                        "Obrigado pela visita!\nVolte sempre ao Depósito do Saulo! 🧱",
                        TITULO, JOptionPane.INFORMATION_MESSAGE);
                System.exit(0);
            }
        }
    }

    static void menuEntrar() {
        String[] opcoes = {"👷 Cliente", "🔐 Administrador", "Voltar"};
        int escolha = JOptionPane.showOptionDialog(null, "Selecione o tipo de acesso:",
                TITULO + " — Login", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                ICONE_PERGUNTA, opcoes, opcoes[0]);
        switch (escolha) {
            case 0 -> loginCliente();
            case 1 -> loginAdm();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  VALIDAÇÕES
    // ═══════════════════════════════════════════════════════════════════════

    /** Remove tudo que não for dígito e verifica se o CPF tem 11 dígitos + dígitos verificadores. */
    static String validarCPF(String cpf) {
        if (cpf == null) return null;
        String digitos = cpf.replaceAll("[.\\-\\s]", "");
        if (!digitos.matches("\\d{11}")) return "CPF deve ter 11 dígitos numéricos (ex: 123.456.789-09)";
        if (digitos.chars().distinct().count() == 1) return "CPF inválido (todos os dígitos iguais)";

        int soma = 0;
        for (int i = 0; i < 9; i++) soma += (digitos.charAt(i) - '0') * (10 - i);
        int r1 = (soma * 10) % 11;
        if (r1 == 10 || r1 == 11) r1 = 0;
        if (r1 != (digitos.charAt(9) - '0')) return "CPF inválido (dígito verificador incorreto)";

        soma = 0;
        for (int i = 0; i < 10; i++) soma += (digitos.charAt(i) - '0') * (11 - i);
        int r2 = (soma * 10) % 11;
        if (r2 == 10 || r2 == 11) r2 = 0;
        if (r2 != (digitos.charAt(10) - '0')) return "CPF inválido (dígito verificador incorreto)";

        return null; // OK
    }

    /** Aceita formatos: (11) 91234-5678 | 11912345678 | 1191234-5678 | etc. */
    static String validarTelefone(String tel) {
        if (tel == null || tel.isBlank()) return "Telefone é obrigatório";
        String digitos = tel.replaceAll("[()\\s\\-]", "");
        if (!digitos.matches("\\d{10,11}"))
            return "Telefone inválido. Use: (11) 91234-5678 ou 11912345678";
        return null;
    }

    static String validarEmail(String email) {
        if (email == null || email.isBlank()) return "E-mail é obrigatório";
        if (!email.matches("^[\\w.+\\-]+@[\\w\\-]+(\\.[\\w\\-]+)*\\.[a-zA-Z]{2,}$"))
            return "E-mail inválido. Use o formato: usuario@dominio.com";
        return null;
    }

    static String validarNome(String nome) {
        if (nome == null || nome.isBlank()) return "Nome é obrigatório";
        if (nome.trim().length() < 3) return "Nome deve ter pelo menos 3 caracteres";
        if (!nome.trim().matches("[\\p{L} .'-]+")) return "Nome não pode conter números ou símbolos especiais";
        return null;
    }

    static String validarNumeroResidencial(String num) {
        if (num == null || num.isBlank()) return "Número é obrigatório";
        if (!num.trim().matches("[0-9A-Za-z/\\-]+")) return "Número inválido (ex: 123 ou 45-B)";
        return null;
    }

    static String validarCampoTexto(String valor, String nomeCampo) {
        if (valor == null || valor.isBlank()) return nomeCampo + " é obrigatório";
        if (valor.trim().length() < 2) return nomeCampo + " deve ter pelo menos 2 caracteres";
        return null;
    }

    static String validarPreco(String valor) {
        if (valor == null || valor.isBlank()) return "Preço é obrigatório";
        try {
            double d = Double.parseDouble(valor.trim().replace(",", "."));
            if (d <= 0) return "Preço deve ser maior que zero";
        } catch (NumberFormatException e) {
            return "Preço inválido. Use formato: 29.90 ou 29,90";
        }
        return null;
    }

    static String validarQuantidadeInt(String valor, String campo) {
        if (valor == null || valor.isBlank()) return campo + " é obrigatório";
        try {
            int i = Integer.parseInt(valor.trim());
            if (i < 0) return campo + " não pode ser negativo";
        } catch (NumberFormatException e) {
            return campo + " deve ser um número inteiro";
        }
        return null;
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  CADASTRO DE CLIENTE — DIALOG COM VALIDAÇÕES
    // ═══════════════════════════════════════════════════════════════════════

    static Cliente cadastrarNovoCliente() {
        // Painel de formulário com GridBagLayout
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(4, 4, 4, 4);

        // Labels de erro por campo
        JLabel errNome   = new JLabel(); errNome.setForeground(COR_ERRO);   errNome.setFont(new Font("SansSerif", Font.ITALIC, 11));
        JLabel errEmail  = new JLabel(); errEmail.setForeground(COR_ERRO);  errEmail.setFont(new Font("SansSerif", Font.ITALIC, 11));
        JLabel errCpf    = new JLabel(); errCpf.setForeground(COR_ERRO);    errCpf.setFont(new Font("SansSerif", Font.ITALIC, 11));
        JLabel errTel    = new JLabel(); errTel.setForeground(COR_ERRO);    errTel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        JLabel errBairro = new JLabel(); errBairro.setForeground(COR_ERRO); errBairro.setFont(new Font("SansSerif", Font.ITALIC, 11));
        JLabel errRua    = new JLabel(); errRua.setForeground(COR_ERRO);    errRua.setFont(new Font("SansSerif", Font.ITALIC, 11));
        JLabel errNum    = new JLabel(); errNum.setForeground(COR_ERRO);    errNum.setFont(new Font("SansSerif", Font.ITALIC, 11));

        // Campos
        JTextField fNome   = new JTextField(22);
        JTextField fEmail  = new JTextField(22);
        JTextField fCpf    = new JTextField(22);
        JTextField fTel    = new JTextField(22);
        JTextField fBairro = new JTextField(22);
        JTextField fRua    = new JTextField(22);
        JTextField fNum    = new JTextField(10);

        // Placeholders
        setPlaceholder(fCpf,   "ex: 123.456.789-09");
        setPlaceholder(fTel,   "ex: (11) 91234-5678");
        setPlaceholder(fEmail, "ex: joao@email.com");
        setPlaceholder(fNum,   "ex: 42");

        // Máscara automática no CPF: insere pontos e traço
        fCpf.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String text = fCpf.getText().replaceAll("[^0-9]", "");
                if (text.length() > 11) text = text.substring(0, 11);
                StringBuilder sb = new StringBuilder(text);
                if (sb.length() > 9) sb.insert(9, '-');
                if (sb.length() > 6) sb.insert(6, '.');
                if (sb.length() > 3) sb.insert(3, '.');
                fCpf.setText(sb.toString());
                fCpf.setCaretPosition(fCpf.getText().length());
            }
        });

        // Máscara automática no Telefone: (XX) XXXXX-XXXX
        fTel.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String digits = fTel.getText().replaceAll("[^0-9]", "");
                if (digits.length() > 11) digits = digits.substring(0, 11);
                StringBuilder sb = new StringBuilder();
                if (digits.length() > 0) sb.append("(");
                for (int i = 0; i < digits.length(); i++) {
                    if (i == 2) sb.append(") ");
                    else if (i == (digits.length() <= 10 ? 6 : 7)) sb.append("-");
                    sb.append(digits.charAt(i));
                }
                fTel.setText(sb.toString());
                fTel.setCaretPosition(fTel.getText().length());
            }
        });

        int row = 0;

        // Título
        JLabel titulo = new JLabel("📋 Novo Cadastro de Cliente");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 14));
        gc.gridx = 0; gc.gridy = row; gc.gridwidth = 2;
        painel.add(titulo, gc);
        gc.gridwidth = 1;
        row++;

        Object[][] campos = {
            {"Nome completo:", fNome, errNome},
            {"E-mail:", fEmail, errEmail},
            {"CPF:", fCpf, errCpf},
            {"Telefone:", fTel, errTel},
            {"Bairro (entrega):", fBairro, errBairro},
            {"Rua:", fRua, errRua},
            {"Número:", fNum, errNum}
        };

        for (Object[] c : campos) {
            JLabel lbl = new JLabel((String)c[0]);
            lbl.setFont(FONTE_LABEL);
            gc.gridx = 0; gc.gridy = row; gc.weightx = 0.3;
            painel.add(lbl, gc);
            gc.gridx = 1; gc.weightx = 0.7;
            painel.add((JComponent)c[1], gc);
            row++;
            gc.gridx = 1;
            painel.add((JLabel)c[2], gc);
            row++;
        }

        JScrollPane scroll = new JScrollPane(painel);
        scroll.setPreferredSize(new Dimension(460, 380));
        scroll.setBorder(BorderFactory.createEmptyBorder());

        // Loop de validação
        while (true) {
            int resultado = JOptionPane.showConfirmDialog(null, scroll,
                    TITULO + " — Cadastro de Cliente",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, ICONE_TELA);
            if (resultado != JOptionPane.OK_OPTION) return null;

            String nome   = fNome.getText().trim();
            String email  = fEmail.getText().trim();
            String cpf    = fCpf.getText().trim();
            String tel    = fTel.getText().trim();
            String bairro = fBairro.getText().trim();
            String rua    = fRua.getText().trim();
            String num    = fNum.getText().trim();

            // Limpa placeholders se ainda estiverem
            if (nome.equals("ex: joao@email.com") || nome.isEmpty()) nome = "";
            if (email.equals("ex: joao@email.com")) email = "";
            if (cpf.equals("ex: 123.456.789-09")) cpf = "";
            if (tel.equals("ex: (11) 91234-5678")) tel = "";
            if (num.equals("ex: 42")) num = "";

            String eNome   = validarNome(nome);
            String eEmail  = validarEmail(email);
            String eCpf    = validarCPF(cpf);
            String eTel    = validarTelefone(tel);
            String eBairro = validarCampoTexto(bairro, "Bairro");
            String eRua    = validarCampoTexto(rua, "Rua");
            String eNum    = validarNumeroResidencial(num);

            errNome.setText(eNome   != null ? "⚠ " + eNome   : "");
            errEmail.setText(eEmail != null ? "⚠ " + eEmail  : "");
            errCpf.setText(eCpf     != null ? "⚠ " + eCpf    : "");
            errTel.setText(eTel     != null ? "⚠ " + eTel    : "");
            errBairro.setText(eBairro != null ? "⚠ " + eBairro : "");
            errRua.setText(eRua     != null ? "⚠ " + eRua    : "");
            errNum.setText(eNum     != null ? "⚠ " + eNum    : "");

            painel.revalidate();
            painel.repaint();

            boolean tudoOk = (eNome == null && eEmail == null && eCpf == null &&
                              eTel == null && eBairro == null && eRua == null && eNum == null);

            if (!tudoOk) {
                // reabre o mesmo JScrollPane com erros visíveis
                continue;
            }

            // Verifica CPF duplicado
            String cpfLimpo = cpf.replaceAll("[.\\-\\s]", "");
            if (clienteService.cpfExiste(cpfLimpo)) {
                errCpf.setText("⚠ CPF já cadastrado no sistema");
                painel.revalidate(); painel.repaint();
                continue;
            }

            Cliente c = new Cliente(nome, email, cpfLimpo, tel, bairro, rua, num);
            clienteService.cadastrarCliente(c);
            JOptionPane.showMessageDialog(null,
                    "✅ Cadastro realizado com sucesso!\nBem-vindo(a), " + c.getNome() + "!",
                    TITULO, JOptionPane.INFORMATION_MESSAGE);
            return c;
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  TELA DE ADICIONAR AO CARRINHO — SCROLL + BOTÕES + E -
    // ═══════════════════════════════════════════════════════════════════════

    static void adicionarAoCarrinho(List<ItemCarrinho> carrinho) {
        List<Produto> lista = estoqueService.listarProdutos();
        if (lista.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Nenhum material disponível no momento.", TITULO,
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Mapa de quantidade desejada por produto
        Map<Integer, Integer> quantidades = new LinkedHashMap<>();
        for (Produto p : lista) quantidades.put(p.getId(), 0);

        // ─── Painel principal ──────────────────────────────────────────────
        JPanel painelPrincipal = new JPanel(new BorderLayout(0, 8));
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Título
        JLabel tituloLbl = new JLabel("📦 Selecione os materiais e as quantidades");
        tituloLbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        painelPrincipal.add(tituloLbl, BorderLayout.NORTH);

        // Painel de produtos (linhas com scroll)
        JPanel painelProdutos = new JPanel();
        painelProdutos.setLayout(new BoxLayout(painelProdutos, BoxLayout.Y_AXIS));
        painelProdutos.setBackground(Color.WHITE);

        String catAtual = "";
        Map<Integer, JLabel> labelsQtd = new LinkedHashMap<>();

        for (Produto p : lista) {
            // Separador de categoria
            if (!p.getCategoria().equals(catAtual)) {
                catAtual = p.getCategoria();
                JLabel catLabel = new JLabel("  ▶ " + catAtual.toUpperCase());
                catLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
                catLabel.setForeground(COR_PRIMARIA);
                catLabel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 180, 150)),
                    BorderFactory.createEmptyBorder(6, 4, 2, 4)
                ));
                catLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                catLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
                painelProdutos.add(catLabel);
            }

            // Linha do produto
            JPanel linha = criarLinhaProduto(p, quantidades, labelsQtd);
            linha.setAlignmentX(Component.LEFT_ALIGNMENT);
            painelProdutos.add(linha);
        }

        // Label total dinâmico
        JLabel lblTotal = new JLabel("Total selecionado: R$ 0,00  |  0 itens");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTotal.setForeground(COR_OK);
        lblTotal.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        // Atualiza total quando qualquer botão é clicado
        // (isso é feito via ActionListener nos botões — passamos lblTotal por referência na criação)
        // Precisamos re-criar o painel com referência ao lblTotal.
        // Solução: recriamos com callback lambda:
        painelProdutos.removeAll();
        catAtual = "";
        labelsQtd.clear();
        for (Produto p : lista) {
            if (!p.getCategoria().equals(catAtual)) {
                catAtual = p.getCategoria();
                JLabel catLabel = new JLabel("  ▶ " + catAtual.toUpperCase());
                catLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
                catLabel.setForeground(COR_PRIMARIA);
                catLabel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 180, 150)),
                    BorderFactory.createEmptyBorder(6, 4, 2, 4)
                ));
                catLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                catLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
                painelProdutos.add(catLabel);
            }

            // Linha com callback de atualização do total
            JPanel linha = criarLinhaProdutoComTotal(p, quantidades, labelsQtd, lista, lblTotal, carrinho);
            linha.setAlignmentX(Component.LEFT_ALIGNMENT);
            painelProdutos.add(linha);
        }

        JScrollPane scrollProdutos = new JScrollPane(painelProdutos);
        scrollProdutos.setPreferredSize(new Dimension(580, 380));
        scrollProdutos.getVerticalScrollBar().setUnitIncrement(20);
        scrollProdutos.setBorder(BorderFactory.createLineBorder(new Color(200, 180, 150)));

        painelPrincipal.add(scrollProdutos, BorderLayout.CENTER);
        painelPrincipal.add(lblTotal, BorderLayout.SOUTH);

        int resultado = JOptionPane.showConfirmDialog(null, painelPrincipal,
                TITULO + " — Adicionar ao Carrinho",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, ICONE_TELA);

        if (resultado != JOptionPane.OK_OPTION) return;

        // Processa os itens selecionados
        int adicionados = 0;
        StringBuilder erros = new StringBuilder();

        for (Produto p : lista) {
            int qtd = quantidades.get(p.getId());
            if (qtd <= 0) continue;

            try {
                if (qtd > p.getQuantidade())
                    throw new EstoqueInsuficienteException(p.getNome(), p.getQuantidade());

                boolean jaNoCarrinho = false;
                for (ItemCarrinho item : carrinho) {
                    if (item.getProduto().getId() == p.getId()) {
                        int novaQtd = item.getQuantidade() + qtd;
                        if (novaQtd > p.getQuantidade())
                            throw new EstoqueInsuficienteException(p.getNome(), p.getQuantidade());
                        item.setQuantidade(novaQtd);
                        jaNoCarrinho = true;
                        break;
                    }
                }
                if (!jaNoCarrinho) carrinho.add(new ItemCarrinho(p, qtd));
                adicionados++;

            } catch (EstoqueInsuficienteException e) {
                erros.append("• ").append(e.getMessage()).append("\n");
            }
        }

        if (adicionados > 0)
            JOptionPane.showMessageDialog(null,
                    "✅ " + adicionados + " material(is) adicionado(s) ao carrinho!",
                    TITULO, JOptionPane.INFORMATION_MESSAGE);

        if (erros.length() > 0)
            JOptionPane.showMessageDialog(null,
                    "⚠ Alguns itens não puderam ser adicionados:\n" + erros,
                    TITULO, JOptionPane.WARNING_MESSAGE);
    }

    /** Cria uma linha de produto com botões +/- e indicador de quantidade */
    static JPanel criarLinhaProdutoComTotal(Produto p, Map<Integer, Integer> quantidades,
                                             Map<Integer, JLabel> labelsQtd,
                                             List<Produto> lista, JLabel lblTotal,
                                             List<ItemCarrinho> carrinho) {
        JPanel linha = new JPanel(new BorderLayout(6, 0));
        linha.setBackground(Color.WHITE);
        linha.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 220, 210)),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        // Info do produto (esquerda)
        JPanel infoPanel = new JPanel(new GridLayout(2, 1, 0, 1));
        infoPanel.setOpaque(false);

        JLabel lblNome = new JLabel(p.getNome());
        lblNome.setFont(new Font("SansSerif", Font.BOLD, 12));

        int jaNoCarrinho = 0;
        for (ItemCarrinho ic : carrinho)
            if (ic.getProduto().getId() == p.getId()) jaNoCarrinho = ic.getQuantidade();

        String estoqueDisp = p.getQuantidade() - jaNoCarrinho > 0
                ? "R$ " + String.format("%.2f", p.getPreco()) + "  |  Estoque: " + (p.getQuantidade() - jaNoCarrinho)
                : "ESGOTADO";
        JLabel lblInfo = new JLabel(estoqueDisp);
        lblInfo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblInfo.setForeground(p.getQuantidade() - jaNoCarrinho > 0 ? Color.GRAY : COR_ERRO);

        infoPanel.add(lblNome);
        infoPanel.add(lblInfo);

        // Controles +/- (direita)
        JPanel controles = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        controles.setOpaque(false);

        JButton btnMenos = criarBotaoQtd("−");
        JLabel  lblQtd   = new JLabel("0", SwingConstants.CENTER);
        lblQtd.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblQtd.setPreferredSize(new Dimension(36, 28));
        lblQtd.setBorder(BorderFactory.createLineBorder(new Color(200, 180, 150)));
        JButton btnMais  = criarBotaoQtd("+");

        labelsQtd.put(p.getId(), lblQtd);

        int estoqueDisponivel = p.getQuantidade() - jaNoCarrinho;
        btnMenos.setEnabled(false);
        btnMais.setEnabled(estoqueDisponivel > 0);

        btnMenos.addActionListener(e -> {
            int atual = quantidades.get(p.getId());
            if (atual <= 0) return;
            atual--;
            quantidades.put(p.getId(), atual);
            lblQtd.setText(String.valueOf(atual));
            btnMenos.setEnabled(atual > 0);
            btnMais.setEnabled(atual < estoqueDisponivel);
            atualizarTotal(lista, quantidades, lblTotal);
        });

        btnMais.addActionListener(e -> {
            int atual = quantidades.get(p.getId());
            if (atual >= estoqueDisponivel) {
                JOptionPane.showMessageDialog(null,
                        "⚠ Estoque disponível: " + estoqueDisponivel + " unidade(s).",
                        TITULO, JOptionPane.WARNING_MESSAGE);
                return;
            }
            atual++;
            quantidades.put(p.getId(), atual);
            lblQtd.setText(String.valueOf(atual));
            btnMenos.setEnabled(atual > 0);
            btnMais.setEnabled(atual < estoqueDisponivel);
            atualizarTotal(lista, quantidades, lblTotal);
        });

        controles.add(btnMenos);
        controles.add(lblQtd);
        controles.add(btnMais);

        linha.add(infoPanel, BorderLayout.CENTER);
        linha.add(controles, BorderLayout.EAST);

        return linha;
    }

    static JPanel criarLinhaProduto(Produto p, Map<Integer, Integer> quantidades,
                                     Map<Integer, JLabel> labelsQtd) {
        // Versão sem callback de total (não usada diretamente)
        return new JPanel();
    }

    static JButton criarBotaoQtd(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setPreferredSize(new Dimension(34, 28));
        btn.setMargin(new Insets(0, 0, 0, 0));
        btn.setFocusPainted(false);
        btn.setBackground(new Color(240, 230, 215));
        btn.setBorder(BorderFactory.createLineBorder(new Color(180, 140, 80)));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    static void atualizarTotal(List<Produto> lista, Map<Integer, Integer> quantidades, JLabel lblTotal) {
        double total = 0;
        int itens = 0;
        for (Produto p : lista) {
            int qtd = quantidades.getOrDefault(p.getId(), 0);
            total += qtd * p.getPreco();
            itens += qtd;
        }
        lblTotal.setText(String.format("Total selecionado: R$ %.2f  |  %d item(ns)", total, itens));
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  PLACEHOLDER HELPER
    // ═══════════════════════════════════════════════════════════════════════

    static void setPlaceholder(JTextField field, String placeholder) {
        field.setForeground(Color.GRAY);
        field.setText(placeholder);
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                }
            }
            public void focusLost(FocusEvent e) {
                if (field.getText().isBlank()) {
                    field.setForeground(Color.GRAY);
                    field.setText(placeholder);
                }
            }
        });
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  FLUXO DE CLIENTE
    // ═══════════════════════════════════════════════════════════════════════

    static void loginCliente() {
        String cpf = JOptionPane.showInputDialog(null, "Digite seu CPF:", TITULO + " — Login Cliente",
                JOptionPane.PLAIN_MESSAGE);
        if (cpf == null) return;

        String email = JOptionPane.showInputDialog(null, "Digite seu E-mail:", TITULO + " — Login Cliente",
                JOptionPane.PLAIN_MESSAGE);
        if (email == null) return;

        Cliente cliente = clienteService.buscarPorCpf(cpf.replaceAll("[.\\-\\s]", "").trim());

        try {
            if (cliente == null || !cliente.getEmail().equals(email.trim()))
                throw new LoginInvalidoException();
            JOptionPane.showMessageDialog(null,
                    "✅ Bem-vindo(a), " + cliente.getNome() + "!\nBoas compras no Depósito do Saulo!",
                    TITULO, JOptionPane.INFORMATION_MESSAGE);
            menuCliente(cliente);

        } catch (LoginInvalidoException e) {
            int resp = JOptionPane.showConfirmDialog(null,
                    "❌ " + e.getMessage() + "\n\nDeseja se cadastrar agora?",
                    TITULO, JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (resp == JOptionPane.YES_OPTION) {
                Cliente novo = cadastrarNovoCliente();
                if (novo != null) menuCliente(novo);
            }
        }
    }

    static void menuCliente(Cliente cliente) {
        List<ItemCarrinho> carrinho = new ArrayList<>();
        while (true) {
            String[] opcoes = {"🛒 Compras / Carrinho", "🚪 Sair (Menu Inicial)"};
            int escolha = JOptionPane.showOptionDialog(null,
                    "Olá, " + cliente.getNome() + "! 👷\nO que deseja fazer?",
                    TITULO + " — Área do Cliente", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    ICONE_TELA, opcoes, opcoes[0]);
            if (escolha == 0) menuCompras(cliente, carrinho);
            else return;
        }
    }

    static void menuCompras(Cliente cliente, List<ItemCarrinho> carrinho) {
        while (true) {
            String[] opcoes = {"📦 Ver Materiais", "➕ Adicionar ao Carrinho",
                    "🛒 Ver Carrinho (" + carrinho.size() + " itens)", "➖ Remover do Carrinho",
                    "💳 Finalizar Compra", "🔙 Voltar"};
            int escolha = JOptionPane.showOptionDialog(null, "Depósito do Saulo — Seção de Compras",
                    TITULO + " — Compras", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    ICONE_TELA, opcoes, opcoes[0]);
            switch (escolha) {
                case 0 -> verProdutos();
                case 1 -> adicionarAoCarrinho(carrinho);
                case 2 -> verCarrinho(carrinho);
                case 3 -> removerDoCarrinho(carrinho);
                case 4 -> {
                    try {
                        boolean finalizado = menuPagamento(cliente, carrinho);
                        if (finalizado) return;
                    } catch (CarrinhoVazioException e) {
                        JOptionPane.showMessageDialog(null, "❌ " + e.getMessage(), TITULO, JOptionPane.WARNING_MESSAGE);
                    }
                }
                default -> { return; }
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  VER / CARRINHO
    // ═══════════════════════════════════════════════════════════════════════

    static void verProdutos() {
        List<Produto> lista = estoqueService.listarProdutos();
        if (lista.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Nenhum material disponível no momento.", TITULO,
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("🧱 MATERIAIS DISPONÍVEIS\n");
        sb.append("─".repeat(70)).append("\n");
        sb.append(String.format("%-4s %-32s %10s %6s  %s%n", "ID", "Material", "Preço", "Qtd", "Categoria"));
        sb.append("─".repeat(70)).append("\n");
        String catAtual = "";
        for (Produto p : lista) {
            if (!p.getCategoria().equals(catAtual)) {
                catAtual = p.getCategoria();
                sb.append("\n  ▶ ").append(catAtual.toUpperCase()).append("\n");
            }
            sb.append(String.format("[%2d]  %-30s R$%8.2f  %3d%n", p.getId(), p.getNome(), p.getPreco(), p.getQuantidade()));
        }
        mostrarComScroll(sb.toString(), TITULO + " — Catálogo", 620, 480);
    }

    static void verCarrinho(List<ItemCarrinho> carrinho) {
        if (carrinho.isEmpty()) {
            JOptionPane.showMessageDialog(null, "🛒 Carrinho vazio. Adicione materiais para continuar.",
                    TITULO, JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("🛒 SEU CARRINHO DE MATERIAIS\n");
        sb.append("─".repeat(65)).append("\n");
        double total = 0;
        int i = 1;
        for (ItemCarrinho item : carrinho) {
            sb.append(String.format("%2d. %-30s R$%7.2f x%2d = R$%8.2f%n", i++,
                    item.getProduto().getNome(), item.getProduto().getPreco(),
                    item.getQuantidade(), item.getSubtotal()));
            total += item.getSubtotal();
        }
        sb.append("─".repeat(65)).append("\n");
        sb.append(String.format("TOTAL DA COMPRA: R$ %.2f", total));
        mostrarComScroll(sb.toString(), TITULO + " — Carrinho", 600, 350);
    }

    static void removerDoCarrinho(List<ItemCarrinho> carrinho) {
        if (carrinho.isEmpty()) {
            JOptionPane.showMessageDialog(null, "🛒 Carrinho vazio.", TITULO, JOptionPane.WARNING_MESSAGE);
            return;
        }
        String[] itens = new String[carrinho.size()];
        for (int i = 0; i < carrinho.size(); i++)
            itens[i] = carrinho.get(i).getProduto().getNome() + " (x" + carrinho.get(i).getQuantidade() + ")";
        String escolhido = (String) JOptionPane.showInputDialog(null, "Selecione o item para remover:",
                TITULO + " — Remover Item", JOptionPane.PLAIN_MESSAGE, null, itens, itens[0]);
        if (escolhido == null) return;
        for (int i = 0; i < itens.length; i++) {
            if (itens[i].equals(escolhido)) {
                String nome = carrinho.get(i).getProduto().getNome();
                carrinho.remove(i);
                JOptionPane.showMessageDialog(null, "✅ \"" + nome + "\" removido do carrinho.",
                        TITULO, JOptionPane.INFORMATION_MESSAGE);
                break;
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  PAGAMENTO
    // ═══════════════════════════════════════════════════════════════════════

    static boolean menuPagamento(Cliente cliente, List<ItemCarrinho> carrinho) throws CarrinhoVazioException {
        if (carrinho.isEmpty()) throw new CarrinhoVazioException();
        double total = carrinho.stream().mapToDouble(ItemCarrinho::getSubtotal).sum();

        int trocar = JOptionPane.showConfirmDialog(null,
                "🚚 Endereço de entrega dos materiais:\n" + cliente.getEnderecoCompleto() + "\n\nDeseja alterar o endereço?",
                TITULO + " — Entrega", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, ICONE_PERGUNTA);
        if (trocar == JOptionPane.YES_OPTION) {
            String bairro = input("Novo bairro:"); if (bairro != null) cliente.setBairro(bairro.trim());
            String rua    = input("Nova rua:");    if (rua != null) cliente.setRua(rua.trim());
            String num    = input("Número:");      if (num != null) cliente.setNumero(num.trim());
        }

        String[] formas = {"💸 PIX", "💳 Cartão de Crédito", "💳 Cartão de Débito", "Cancelar"};
        int formEscolha = JOptionPane.showOptionDialog(null,
                String.format("💰 Total a pagar: R$ %.2f\n\nEscolha a forma de pagamento:", total),
                TITULO + " — Pagamento", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                ICONE_TELA, formas, formas[0]);
        if (formEscolha < 0 || formEscolha == 3) return false;

        Pagavel pagamento; String nomePag;
        switch (formEscolha) {
            case 0 -> {
                String chave = input("Chave PIX (e-mail/CPF/telefone):");
                if (chave == null) return false;
                pagamento = new PagamentoPix(chave.trim());
                nomePag = "PIX";
            }
            case 1 -> {
                String parcStr = input("Número de parcelas (1 a 12):");
                if (parcStr == null) return false;
                int parcelas;
                try { parcelas = Math.max(1, Math.min(12, Integer.parseInt(parcStr.trim()))); }
                catch (NumberFormatException e) { parcelas = 1; }
                pagamento = new PagamentoCartao("CRÉDITO", parcelas);
                nomePag = pagamento.getNomePagamento();
            }
            default -> {
                pagamento = new PagamentoCartao("DÉBITO", 1);
                nomePag = "Cartão de Débito";
            }
        }

        JOptionPane.showMessageDialog(null,
                String.format("✅ Pagamento processado!\n\nForma:  %s\nValor:  R$ %.2f", nomePag, total),
                TITULO + " — Pagamento Aprovado", JOptionPane.INFORMATION_MESSAGE);

        for (ItemCarrinho item : carrinho) {
            try { estoqueService.atualizarQuantidade(item.getProduto().getId(), -item.getQuantidade()); }
            catch (Exception ignored) {}
        }

        Pedido pedido = pedidoService.criarPedido(cliente, carrinho, nomePag);
        StringBuilder resumo = new StringBuilder();
        resumo.append("🧱 PEDIDO #").append(pedido.getNumeroPedido()).append(" CONFIRMADO!\n");
        resumo.append("─".repeat(55)).append("\n");
        resumo.append("Cliente:   ").append(cliente.getNome()).append("\n");
        resumo.append("Entrega:   ").append(cliente.getEnderecoCompleto()).append("\n");
        resumo.append("─".repeat(55)).append("\n");
        for (ItemCarrinho item : pedido.getItens())
            resumo.append(String.format("• %-28s x%2d = R$%8.2f%n",
                    item.getProduto().getNome(), item.getQuantidade(), item.getSubtotal()));
        resumo.append("─".repeat(55)).append("\n");
        resumo.append(String.format("TOTAL:     R$ %.2f%n", pedido.getTotal()));
        resumo.append("Pagamento: ").append(nomePag).append("\n");
        resumo.append("Status:    ").append(pedido.getStatus());
        JOptionPane.showMessageDialog(null, resumo.toString(), TITULO + " — Resumo do Pedido", JOptionPane.PLAIN_MESSAGE, ICONE_TELA);

        carrinho.clear();
        int cont = JOptionPane.showConfirmDialog(null, "Deseja continuar comprando materiais?",
                TITULO, JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, ICONE_PERGUNTA);
        if (cont != JOptionPane.YES_OPTION) throw new VoltarMenuInicial();
        return false;
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  ADM
    // ═══════════════════════════════════════════════════════════════════════

    static void loginAdm() {
        String user = input("Usuário ADM:"); if (user == null) return;
        String senha = input("Senha:");       if (senha == null) return;
        try {
            if (!user.trim().equals(ADM_USUARIO) || !senha.trim().equals(ADM_SENHA))
                throw new LoginInvalidoException();
            JOptionPane.showMessageDialog(null,
                    "✅ Bem-vindo, Administrador!\nDepósito do Saulo — Painel ADM.", TITULO, JOptionPane.INFORMATION_MESSAGE);
            menuAdm();
        } catch (LoginInvalidoException e) {
            JOptionPane.showMessageDialog(null, "❌ " + e.getMessage(), TITULO, JOptionPane.ERROR_MESSAGE);
        }
    }

    static void menuAdm() {
        while (true) {
            String[] opcoes = {"📦 Alterar Estoque", "📊 Visualizar Estoque", "📋 Ver Pedidos",
                               "👥 Ver Clientes", "🚪 Sair (Menu Inicial)"};
            int escolha = JOptionPane.showOptionDialog(null,
                    "⚙ Painel Administrativo — Depósito do Saulo",
                    TITULO + " — ADM", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    ICONE_TELA, opcoes, opcoes[0]);
            switch (escolha) {
                case 0 -> menuAlterarEstoque();
                case 1 -> menuVisualizarEstoque();
                case 2 -> menuPedidos();
                case 3 -> menuClientes();
                default -> { return; }
            }
        }
    }

    static void menuAlterarEstoque() {
        String[] opcoes = {"➕ Novo Material", "🗑 Remover Material", "🔧 Ajustar Quantidade", "🔙 Voltar"};
        int op = JOptionPane.showOptionDialog(null, "Gestão de Estoque de Materiais:",
                TITULO + " — Estoque", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                ICONE_TELA, opcoes, opcoes[0]);
        switch (op) {
            case 0 -> adicionarNovoProdutoAdm();
            case 1 -> {
                verProdutos();
                String idStr = input("ID do material a remover:"); if (idStr == null) return;
                try {
                    estoqueService.removerProduto(Integer.parseInt(idStr.trim()));
                    JOptionPane.showMessageDialog(null, "✅ Material removido!", TITULO, JOptionPane.INFORMATION_MESSAGE);
                } catch (ProdutoNaoEncontradoException e) {
                    JOptionPane.showMessageDialog(null, "❌ " + e.getMessage(), TITULO, JOptionPane.ERROR_MESSAGE);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "❌ ID inválido.", TITULO, JOptionPane.ERROR_MESSAGE);
                }
            }
            case 2 -> {
                verProdutos();
                String idStr = input("ID do material:"); if (idStr == null) return;
                String delStr = input("Ajuste de quantidade (+entrada/-saída):"); if (delStr == null) return;
                try {
                    estoqueService.atualizarQuantidade(Integer.parseInt(idStr.trim()), Integer.parseInt(delStr.trim()));
                    JOptionPane.showMessageDialog(null, "✅ Quantidade atualizada!", TITULO, JOptionPane.INFORMATION_MESSAGE);
                } catch (ProdutoNaoEncontradoException | EstoqueInsuficienteException e) {
                    JOptionPane.showMessageDialog(null, "❌ " + e.getMessage(), TITULO, JOptionPane.ERROR_MESSAGE);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "❌ Valor inválido.", TITULO, JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    /** Formulário com validação para cadastro de novo produto pelo ADM */
    static void adicionarNovoProdutoAdm() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(4, 4, 4, 4);

        JLabel errNome  = new JLabel(); errNome.setForeground(COR_ERRO);  errNome.setFont(new Font("SansSerif", Font.ITALIC, 11));
        JLabel errPreco = new JLabel(); errPreco.setForeground(COR_ERRO); errPreco.setFont(new Font("SansSerif", Font.ITALIC, 11));
        JLabel errQtd   = new JLabel(); errQtd.setForeground(COR_ERRO);   errQtd.setFont(new Font("SansSerif", Font.ITALIC, 11));
        JLabel errCat   = new JLabel(); errCat.setForeground(COR_ERRO);   errCat.setFont(new Font("SansSerif", Font.ITALIC, 11));

        JTextField fNome  = new JTextField(20);
        JTextField fPreco = new JTextField(20);
        JTextField fQtd   = new JTextField(20);
        JTextField fCat   = new JTextField(20);

        setPlaceholder(fPreco, "ex: 29.90");
        setPlaceholder(fQtd,   "ex: 100");

        // Permite apenas dígitos e , . no campo preço
        fPreco.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != ',' && c != '.' && c != KeyEvent.VK_BACK_SPACE)
                    e.consume();
            }
        });
        // Permite apenas dígitos no campo qtd
        fQtd.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                if (!Character.isDigit(e.getKeyChar()) && e.getKeyChar() != KeyEvent.VK_BACK_SPACE)
                    e.consume();
            }
        });

        int row = 0;
        JLabel titulo = new JLabel("➕ Novo Material no Estoque");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 14));
        gc.gridx = 0; gc.gridy = row; gc.gridwidth = 2; painel.add(titulo, gc);
        gc.gridwidth = 1; row++;

        Object[][] campos = {
            {"Nome do material:", fNome, errNome},
            {"Preço unitário:", fPreco, errPreco},
            {"Quantidade inicial:", fQtd, errQtd},
            {"Categoria:", fCat, errCat}
        };
        for (Object[] c : campos) {
            JLabel lbl = new JLabel((String)c[0]); lbl.setFont(FONTE_LABEL);
            gc.gridx = 0; gc.gridy = row; gc.weightx = 0.3; painel.add(lbl, gc);
            gc.gridx = 1; gc.weightx = 0.7; painel.add((JComponent)c[1], gc); row++;
            gc.gridx = 1; painel.add((JLabel)c[2], gc); row++;
        }

        while (true) {
            int resultado = JOptionPane.showConfirmDialog(null, painel,
                    TITULO + " — Novo Material", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, ICONE_TELA);
            if (resultado != JOptionPane.OK_OPTION) return;

            String nome  = fNome.getText().trim();
            String precoS = fPreco.getText().trim().replace(",", ".");
            String qtdS  = fQtd.getText().trim();
            String cat   = fCat.getText().trim();

            if (precoS.equals("ex: 29.90")) precoS = "";
            if (qtdS.equals("ex: 100")) qtdS = "";

            String eNome  = validarCampoTexto(nome, "Nome");
            String ePreco = validarPreco(precoS);
            String eQtd   = validarQuantidadeInt(qtdS, "Quantidade");
            String eCat   = validarCampoTexto(cat, "Categoria");

            errNome.setText(eNome  != null ? "⚠ " + eNome  : "");
            errPreco.setText(ePreco != null ? "⚠ " + ePreco : "");
            errQtd.setText(eQtd    != null ? "⚠ " + eQtd   : "");
            errCat.setText(eCat    != null ? "⚠ " + eCat   : "");
            painel.revalidate(); painel.repaint();

            if (eNome != null || ePreco != null || eQtd != null || eCat != null) continue;

            double preco = Double.parseDouble(precoS);
            int    qtd   = Integer.parseInt(qtdS);
            estoqueService.adicionarProduto(new Produto(nome, preco, qtd, cat));
            JOptionPane.showMessageDialog(null, "✅ Material adicionado ao estoque!", TITULO, JOptionPane.INFORMATION_MESSAGE);
            return;
        }
    }

    static void menuVisualizarEstoque() {
        List<Produto> lista = estoqueService.listarProdutos();
        StringBuilder sb = new StringBuilder("📊 ESTOQUE COMPLETO — DEPÓSITO DO SAULO\n");
        sb.append("─".repeat(70)).append("\n");
        sb.append(String.format("%-4s %-32s %10s %6s  %s%n", "ID", "Material", "Preço", "Qtd", "Categoria"));
        sb.append("─".repeat(70)).append("\n");
        int totalItens = 0; String catAtual = "";
        for (Produto p : lista) {
            if (!p.getCategoria().equals(catAtual)) { catAtual = p.getCategoria(); sb.append("\n  ▶ ").append(catAtual.toUpperCase()).append("\n"); }
            sb.append(String.format("[%2d]  %-30s R$%8.2f  %3d   %s%n", p.getId(), p.getNome(), p.getPreco(), p.getQuantidade(), p.getCategoria()));
            totalItens += p.getQuantidade();
        }
        sb.append("─".repeat(70)).append("\n");
        sb.append("Total de itens em estoque: ").append(totalItens).append("\n");
        sb.append(String.format("Valor total do estoque:    R$ %.2f", estoqueService.calcularValorTotalEstoque()));
        mostrarComScroll(sb.toString(), TITULO + " — Estoque", 680, 520);
    }

    static void menuPedidos() {
        List<Pedido> pedidos = pedidoService.listarPedidos();
        if (pedidos.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Nenhum pedido realizado ainda.", TITULO, JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("📋 PEDIDOS REALIZADOS (" + pedidos.size() + ")\n");
        sb.append("─".repeat(65)).append("\n");
        for (Pedido p : pedidos)
            sb.append(String.format("Pedido #%d | %-20s | R$%8.2f | %-20s | %s%n",
                    p.getNumeroPedido(), p.getCliente().getNome(), p.getTotal(), p.getFormaPagamento(), p.getStatus()));
        mostrarComScroll(sb.toString(), TITULO + " — Pedidos", 680, 400);
    }

    static void menuClientes() {
        List<Cliente> clientes = clienteService.listarClientes();
        if (clientes.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Nenhum cliente cadastrado.", TITULO, JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("👥 CLIENTES CADASTRADOS (" + clientes.size() + ")\n");
        sb.append("─".repeat(55)).append("\n");
        for (Cliente c : clientes) sb.append(c.exibirDados()).append("\n").append("─".repeat(55)).append("\n");
        mostrarComScroll(sb.toString(), TITULO + " — Clientes", 580, 420);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  UTILITÁRIOS
    // ═══════════════════════════════════════════════════════════════════════

    static void mostrarComScroll(String conteudo, String titulo, int largura, int altura) {
        JTextArea area = new JTextArea(conteudo);
        area.setEditable(false);
        area.setFont(FONTE_MONO);
        area.setBackground(null);
        area.setCaretPosition(0);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(largura, altura));
        scroll.setBorder(BorderFactory.createEmptyBorder());
        JOptionPane.showMessageDialog(null, scroll, titulo, JOptionPane.PLAIN_MESSAGE, ICONE_TELA);
    }

    static String input(String mensagem) {
        return JOptionPane.showInputDialog(null, mensagem, TITULO, JOptionPane.PLAIN_MESSAGE);
    }
}
