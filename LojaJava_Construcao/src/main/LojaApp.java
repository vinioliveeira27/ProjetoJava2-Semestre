package main;

import exception.*;
import interfaces.Pagavel;
import model.*;
import service.*;

import javax.swing.*;
import java.awt.Dimension;
import java.awt.Font;
import java.util.*;

// ============================================================
// CLASSE: LojaApp  (ponto de entrada do sistema)
// Classe principal do Depósito Mão na Massa.
// Contém toda a interface gráfica (via JOptionPane) e
// orquestra a interação entre as camadas Model e Service.
//
// FLUXO GERAL:
//   main() → menuEntrar() → [loginCliente | loginAdm]
//   loginCliente → menuCliente → menuCompras → menuPagamento
//   loginAdm     → menuAdm    → [estoque | pedidos | clientes]
// ============================================================

public class LojaApp {

    // --------------------------------------------------------
    // SEÇÃO 1 — SERVIÇOS E CONSTANTES GLOBAIS
    // Instâncias únicas dos serviços (padrão similar ao
    // Singleton), compartilhadas por todos os métodos static.
    // ADM_USUARIO / ADM_SENHA: credenciais do administrador.
    // TITULO: título exibido em todos os diálogos.
    // --------------------------------------------------------
    static EstoqueService estoqueService = new EstoqueService();
    static ClienteService clienteService = new ClienteService();
    static PedidoService  pedidoService  = new PedidoService();

    static final String ADM_USUARIO = "admin";
    static final String ADM_SENHA   = "1234";
    static final String TITULO      = "🧱 Depósito Mão na Massa";

    // ============================================================
    // SEÇÃO 2 — MÉTODO PRINCIPAL (main)
    // Ponto de entrada da aplicação. Exibe o menu inicial
    // com as opções "Entrar" e "Sair" em loop contínuo.
    // O loop só termina quando o usuário clica em "Sair".
    // ============================================================
    public static void main(String[] args) {
        while (true) {
            String[] opcoes = {"Entrar", "Sair"};
            int escolha = JOptionPane.showOptionDialog(
                null,
                "Bem-vindo ao Depósito Mão na Massa!\n\nSua loja completa de materiais de construção.",
                TITULO,
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                opcoes,
                opcoes[0]
            );

            if (escolha == 0) {
                menuEntrar();
            } else {
                JOptionPane.showMessageDialog(null,
                    "Obrigado pela visita!\nVolte sempre ao Depósito Mão na Massa! 🧱",
                    TITULO, JOptionPane.INFORMATION_MESSAGE);
                System.exit(0);
            }
        }
    }

    // ============================================================
    // SEÇÃO 3 — MENU ENTRAR
    // Exibe as opções de tipo de acesso: Cliente ou ADM.
    // Direciona para o fluxo correto de login.
    // ============================================================
    static void menuEntrar() {
        String[] opcoes = {"👷 Cliente", "🔐 Administrador", "Voltar"};
        int escolha = JOptionPane.showOptionDialog(
            null,
            "Selecione o tipo de acesso:",
            TITULO + " — Login",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            opcoes,
            opcoes[0]
        );

        switch (escolha) {
            case 0 -> loginCliente();
            case 1 -> loginAdm();
            // case 2 ou fechou: volta ao menu principal
        }
    }

    // ============================================================
    // SEÇÃO 4 — LOGIN DO CLIENTE
    // Solicita CPF e e-mail. Busca no ClienteService.
    // Se não encontrado ou credenciais erradas, lança
    // LoginInvalidoException e oferece cadastro.
    // ============================================================
    static void loginCliente() {
        String cpf = JOptionPane.showInputDialog(null,
            "Digite seu CPF:", TITULO + " — Login Cliente", JOptionPane.PLAIN_MESSAGE);
        if (cpf == null) return;

        String email = JOptionPane.showInputDialog(null,
            "Digite seu E-mail:", TITULO + " — Login Cliente", JOptionPane.PLAIN_MESSAGE);
        if (email == null) return;

        Cliente cliente = clienteService.buscarPorCpf(cpf.trim());

        try {
            if (cliente == null || !cliente.getEmail().equals(email.trim())) {
                throw new LoginInvalidoException();
            }
            JOptionPane.showMessageDialog(null,
                "✅ Bem-vindo(a), " + cliente.getNome() + "!\nBoas compras no Depósito Mão na Massa!",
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

    // ============================================================
    // SEÇÃO 5 — CADASTRO DE NOVO CLIENTE
    // Coleta todos os dados necessários do cliente:
    // dados pessoais e endereço de entrega dos materiais.
    // Valida CPF duplicado antes de finalizar o cadastro.
    // Retorna o Cliente criado ou null se cancelado.
    // ============================================================
    static Cliente cadastrarNovoCliente() {
        try {
            String nome   = input("Nome completo:");        if (nome == null)   return null;
            String email  = input("E-mail:");               if (email == null)  return null;
            String cpf    = input("CPF:");                  if (cpf == null)    return null;
            String tel    = input("Telefone:");             if (tel == null)    return null;
            String bairro = input("Bairro da obra/entrega:"); if (bairro == null) return null;
            String rua    = input("Rua:");                  if (rua == null)    return null;
            String num    = input("Número:");               if (num == null)    return null;

            if (clienteService.cpfExiste(cpf.trim())) {
                throw new IllegalArgumentException("CPF já cadastrado no sistema.");
            }

            Cliente c = new Cliente(
                nome.trim(), email.trim(), cpf.trim(),
                tel.trim(), bairro.trim(), rua.trim(), num.trim()
            );
            clienteService.cadastrarCliente(c);

            JOptionPane.showMessageDialog(null,
                "✅ Cadastro realizado com sucesso!\nBem-vindo(a), " + c.getNome() + "!",
                TITULO, JOptionPane.INFORMATION_MESSAGE);
            return c;

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, "❌ " + e.getMessage(),
                TITULO, JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    // ============================================================
    // SEÇÃO 6 — MENU DO CLIENTE
    // Área principal do cliente após o login.
    // Por ora oferece acesso às compras ou saída.
    // O carrinho é criado aqui e passado para menuCompras.
    // ============================================================
    static void menuCliente(Cliente cliente) {
        List<ItemCarrinho> carrinho = new ArrayList<>();

        while (true) {
            String[] opcoes = {
                "🛒 Compras / Carrinho",
                "🚪 Sair (Menu Inicial)"
            };
            int escolha = JOptionPane.showOptionDialog(
                null,
                "Olá, " + cliente.getNome() + "! 👷\nO que deseja fazer?",
                TITULO + " — Área do Cliente",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                opcoes,
                opcoes[0]
            );

            if (escolha == 0) {
                menuCompras(cliente, carrinho);
            } else {
                return;
            }
        }
    }

    // ============================================================
    // SEÇÃO 7 — MENU DE COMPRAS E CARRINHO
    // Painel de compras do cliente. Permite:
    //   - Ver produtos disponíveis no estoque
    //   - Adicionar itens ao carrinho
    //   - Visualizar o carrinho atual
    //   - Remover itens do carrinho
    //   - Finalizar a compra (pagamento)
    // ============================================================
    static void menuCompras(Cliente cliente, List<ItemCarrinho> carrinho) {
        while (true) {
            String[] opcoes = {
                "📦 Ver Materiais",
                "➕ Adicionar ao Carrinho",
                "🛒 Ver Carrinho (" + carrinho.size() + " itens)",
                "➖ Remover do Carrinho",
                "💳 Finalizar Compra",
                "🔙 Voltar"
            };
            int escolha = JOptionPane.showOptionDialog(
                null,
                "Depósito Mão na Massa — Seção de Compras",
                TITULO + " — Compras",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                opcoes,
                opcoes[0]
            );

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
                        JOptionPane.showMessageDialog(null, "❌ " + e.getMessage(),
                            TITULO, JOptionPane.WARNING_MESSAGE);
                    }
                }
                default -> { return; }
            }
        }
    }

    // ============================================================
    // SEÇÃO 8 — EXIBIÇÃO DO CATÁLOGO DE MATERIAIS
    // Lista todos os produtos disponíveis no estoque,
    // formatados em colunas: ID, Nome, Preço, Qtd, Categoria.
    // ============================================================
    static void verProdutos() {
        List<Produto> lista = estoqueService.listarProdutos();
        if (lista.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "Nenhum material disponível no momento.", TITULO,
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("🧱 MATERIAIS DISPONÍVEIS\n");
        sb.append("─".repeat(70)).append("\n");
        sb.append(String.format("%-4s %-32s %10s %6s  %s%n",
            "ID", "Material", "Preço", "Qtd", "Categoria"));
        sb.append("─".repeat(70)).append("\n");

        // Agrupa por categoria para melhor visualização
        String catAtual = "";
        for (Produto p : lista) {
            if (!p.getCategoria().equals(catAtual)) {
                catAtual = p.getCategoria();
                sb.append("\n  ▶ ").append(catAtual.toUpperCase()).append("\n");
            }
            sb.append(String.format("[%2d]  %-30s R$%8.2f  %3d%n",
                p.getId(), p.getNome(), p.getPreco(), p.getQuantidade()));
        }
        mostrarComScroll(sb.toString(), TITULO + " — Catálogo", 620, 480);
    }

    // ============================================================
    // SEÇÃO 9 — ADICIONAR AO CARRINHO
    // Exibe o catálogo, solicita o ID do produto e a
    // quantidade. Valida estoque disponível.
    // Se o produto já estiver no carrinho, soma as quantidades.
    // Lança exceções para ID inválido ou estoque insuficiente.
    // ============================================================
    static void adicionarAoCarrinho(List<ItemCarrinho> carrinho) {
        verProdutos();
        String idStr = input("ID do material que deseja adicionar:");
        if (idStr == null) return;
        String qtdStr = input("Quantidade:");
        if (qtdStr == null) return;

        try {
            int id  = Integer.parseInt(idStr.trim());
            int qtd = Integer.parseInt(qtdStr.trim());
            if (qtd <= 0) throw new IllegalArgumentException("Quantidade deve ser maior que zero.");

            Produto p = estoqueService.buscarPorId(id);
            if (qtd > p.getQuantidade())
                throw new EstoqueInsuficienteException(p.getNome(), p.getQuantidade());

            boolean jaNoCarrinho = false;
            for (ItemCarrinho item : carrinho) {
                if (item.getProduto().getId() == id) {
                    int novaQtd = item.getQuantidade() + qtd;
                    if (novaQtd > p.getQuantidade())
                        throw new EstoqueInsuficienteException(p.getNome(), p.getQuantidade());
                    item.setQuantidade(novaQtd);
                    jaNoCarrinho = true;
                    break;
                }
            }
            if (!jaNoCarrinho) carrinho.add(new ItemCarrinho(p, qtd));

            JOptionPane.showMessageDialog(null,
                "✅ " + qtd + "x " + p.getNome() + " adicionado(s) ao carrinho!",
                TITULO, JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "❌ Digite apenas números.",
                TITULO, JOptionPane.ERROR_MESSAGE);
        } catch (ProdutoNaoEncontradoException | EstoqueInsuficienteException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, "❌ " + e.getMessage(),
                TITULO, JOptionPane.ERROR_MESSAGE);
        }
    }

    // ============================================================
    // SEÇÃO 10 — VISUALIZAR CARRINHO
    // Exibe todos os itens no carrinho com subtotais e o
    // valor total da compra de materiais.
    // ============================================================
    static void verCarrinho(List<ItemCarrinho> carrinho) {
        if (carrinho.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "🛒 Carrinho vazio. Adicione materiais para continuar.",
                TITULO, JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("🛒 SEU CARRINHO DE MATERIAIS\n");
        sb.append("─".repeat(65)).append("\n");
        double total = 0;
        int i = 1;
        for (ItemCarrinho item : carrinho) {
            sb.append(String.format("%2d. %-30s R$%7.2f x%2d = R$%8.2f%n",
                i++,
                item.getProduto().getNome(),
                item.getProduto().getPreco(),
                item.getQuantidade(),
                item.getSubtotal()));
            total += item.getSubtotal();
        }
        sb.append("─".repeat(65)).append("\n");
        sb.append(String.format("TOTAL DA COMPRA: R$ %.2f", total));
        mostrarComScroll(sb.toString(), TITULO + " — Carrinho", 600, 350);
    }

    // ============================================================
    // SEÇÃO 11 — REMOVER DO CARRINHO
    // Exibe os itens do carrinho como lista de seleção.
    // O item escolhido é removido completamente do carrinho.
    // ============================================================
    static void removerDoCarrinho(List<ItemCarrinho> carrinho) {
        if (carrinho.isEmpty()) {
            JOptionPane.showMessageDialog(null, "🛒 Carrinho vazio.",
                TITULO, JOptionPane.WARNING_MESSAGE);
            return;
        }
        String[] itens = new String[carrinho.size()];
        for (int i = 0; i < carrinho.size(); i++) {
            itens[i] = carrinho.get(i).getProduto().getNome()
                     + " (x" + carrinho.get(i).getQuantidade() + ")";
        }
        String escolhido = (String) JOptionPane.showInputDialog(
            null, "Selecione o item para remover:",
            TITULO + " — Remover Item",
            JOptionPane.PLAIN_MESSAGE, null, itens, itens[0]);

        if (escolhido == null) return;
        for (int i = 0; i < itens.length; i++) {
            if (itens[i].equals(escolhido)) {
                String nome = carrinho.get(i).getProduto().getNome();
                carrinho.remove(i);
                JOptionPane.showMessageDialog(null,
                    "✅ \"" + nome + "\" removido do carrinho.",
                    TITULO, JOptionPane.INFORMATION_MESSAGE);
                break;
            }
        }
    }

    // ============================================================
    // SEÇÃO 12 — MENU DE PAGAMENTO
    // Confirma o endereço de entrega dos materiais.
    // Oferece as formas de pagamento: PIX, Crédito, Débito.
    // Usa a interface Pagavel (polimorfismo) para processar.
    // Desconta o estoque, cria o Pedido e exibe o resumo.
    // Retorna true se a compra foi finalizada com sucesso.
    // Lança CarrinhoVazioException se não há itens.
    // ============================================================
    static boolean menuPagamento(Cliente cliente, List<ItemCarrinho> carrinho)
            throws CarrinhoVazioException {
        if (carrinho.isEmpty()) throw new CarrinhoVazioException();

        double total = carrinho.stream().mapToDouble(ItemCarrinho::getSubtotal).sum();

        // --- Confirmar endereço de entrega ---
        int trocar = JOptionPane.showConfirmDialog(null,
            "🚚 Endereço de entrega dos materiais:\n" + cliente.getEnderecoCompleto()
            + "\n\nDeseja alterar o endereço?",
            TITULO + " — Entrega", JOptionPane.YES_NO_OPTION);
        if (trocar == JOptionPane.YES_OPTION) {
            String bairro = input("Novo bairro:"); if (bairro != null) cliente.setBairro(bairro.trim());
            String rua    = input("Nova rua:");    if (rua != null)    cliente.setRua(rua.trim());
            String num    = input("Número:");      if (num != null)    cliente.setNumero(num.trim());
        }

        // --- Escolha da forma de pagamento ---
        String[] formas = {"💸 PIX", "💳 Cartão de Crédito", "💳 Cartão de Débito", "Cancelar"};
        int formEscolha = JOptionPane.showOptionDialog(
            null,
            String.format("💰 Total a pagar: R$ %.2f\n\nEscolha a forma de pagamento:", total),
            TITULO + " — Pagamento",
            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
            null, formas, formas[0]);

        if (formEscolha < 0 || formEscolha == 3) return false;

        Pagavel pagamento;
        String  nomePag;

        switch (formEscolha) {
            case 0 -> {
                String chave = input("Chave PIX (e-mail/CPF/telefone):"); if (chave == null) return false;
                pagamento = new PagamentoPix(chave.trim());
                nomePag   = "PIX";
            }
            case 1 -> {
                String parcStr = input("Número de parcelas (1 a 12):"); if (parcStr == null) return false;
                int parcelas;
                try { parcelas = Math.max(1, Math.min(12, Integer.parseInt(parcStr.trim()))); }
                catch (NumberFormatException e) { parcelas = 1; }
                pagamento = new PagamentoCartao("CRÉDITO", parcelas);
                nomePag   = pagamento.getNomePagamento();
            }
            default -> {
                pagamento = new PagamentoCartao("DÉBITO", 1);
                nomePag   = "Cartão de Débito";
            }
        }

        // --- Confirmação de pagamento ---
        StringBuilder msgPag = new StringBuilder("✅ Pagamento processado!\n\n");
        msgPag.append("Forma:  ").append(nomePag).append("\n");
        msgPag.append(String.format("Valor:  R$ %.2f%n", total));
        JOptionPane.showMessageDialog(null, msgPag.toString(),
            TITULO + " — Pagamento Aprovado", JOptionPane.INFORMATION_MESSAGE);

        // --- Descontar estoque ---
        for (ItemCarrinho item : carrinho) {
            try {
                estoqueService.atualizarQuantidade(item.getProduto().getId(), -item.getQuantidade());
            } catch (Exception ignored) { /* continua mesmo com erro pontual */ }
        }

        // --- Criar e exibir pedido ---
        Pedido pedido = pedidoService.criarPedido(cliente, carrinho, nomePag);

        StringBuilder resumo = new StringBuilder();
        resumo.append("🧱 PEDIDO #").append(pedido.getNumeroPedido()).append(" CONFIRMADO!\n");
        resumo.append("─".repeat(55)).append("\n");
        resumo.append("Cliente:   ").append(cliente.getNome()).append("\n");
        resumo.append("Entrega:   ").append(cliente.getEnderecoCompleto()).append("\n");
        resumo.append("─".repeat(55)).append("\n");
        for (ItemCarrinho item : pedido.getItens()) {
            resumo.append(String.format("• %-28s x%2d = R$%8.2f%n",
                item.getProduto().getNome(), item.getQuantidade(), item.getSubtotal()));
        }
        resumo.append("─".repeat(55)).append("\n");
        resumo.append(String.format("TOTAL:     R$ %.2f%n", pedido.getTotal()));
        resumo.append("Pagamento: ").append(nomePag).append("\n");
        resumo.append("Status:    ").append(pedido.getStatus());
        JOptionPane.showMessageDialog(null, resumo.toString(),
            TITULO + " — Resumo do Pedido", JOptionPane.PLAIN_MESSAGE);

        carrinho.clear();

        int cont = JOptionPane.showConfirmDialog(null,
            "Deseja continuar comprando materiais?", TITULO, JOptionPane.YES_NO_OPTION);
        return cont != JOptionPane.YES_OPTION;
    }

    // ============================================================
    // SEÇÃO 13 — LOGIN DO ADMINISTRADOR
    // Valida usuário e senha fixos do admin.
    // Lança LoginInvalidoException em caso de erro.
    // ============================================================
    static void loginAdm() {
        String user  = input("Usuário ADM:"); if (user == null)  return;
        String senha = input("Senha:");       if (senha == null) return;

        try {
            if (!user.trim().equals(ADM_USUARIO) || !senha.trim().equals(ADM_SENHA)) {
                throw new LoginInvalidoException();
            }
            JOptionPane.showMessageDialog(null,
                "✅ Bem-vindo, Administrador!\nDepósito Mão na Massa — Painel ADM.",
                TITULO, JOptionPane.INFORMATION_MESSAGE);
            menuAdm();
        } catch (LoginInvalidoException e) {
            JOptionPane.showMessageDialog(null, "❌ " + e.getMessage(),
                TITULO, JOptionPane.ERROR_MESSAGE);
        }
    }

    // ============================================================
    // SEÇÃO 14 — MENU ADMINISTRATIVO
    // Painel com as funções gerenciais do depósito:
    //   - Alterar estoque (add, remover, ajustar quantidade)
    //   - Visualizar estoque completo com valor total
    //   - Ver todos os pedidos realizados
    //   - Ver clientes cadastrados
    // ============================================================
    static void menuAdm() {
        while (true) {
            String[] opcoes = {
                "📦 Alterar Estoque",
                "📊 Visualizar Estoque",
                "📋 Ver Pedidos",
                "👥 Ver Clientes",
                "🚪 Sair (Menu Inicial)"
            };
            int escolha = JOptionPane.showOptionDialog(
                null,
                "⚙ Painel Administrativo — Depósito Mão na Massa",
                TITULO + " — ADM",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, opcoes, opcoes[0]);

            switch (escolha) {
                case 0 -> menuAlterarEstoque();
                case 1 -> menuVisualizarEstoque();
                case 2 -> menuPedidos();
                case 3 -> menuClientes();
                default -> { return; }
            }
        }
    }

    // ============================================================
    // SEÇÃO 15 — GESTÃO DE ESTOQUE (ADM)
    // Submenu para gerenciar produtos do depósito:
    //   Novo Produto: solicita dados e adiciona ao estoque.
    //   Remover Produto: remove pelo ID.
    //   Ajustar Quantidade: incrementa ou decrementa (ex: +50 ou -10).
    // ============================================================
    static void menuAlterarEstoque() {
        String[] opcoes = {
            "➕ Novo Material",
            "🗑 Remover Material",
            "🔧 Ajustar Quantidade",
            "🔙 Voltar"
        };
        int op = JOptionPane.showOptionDialog(null,
            "Gestão de Estoque de Materiais:",
            TITULO + " — Estoque",
            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
            null, opcoes, opcoes[0]);

        switch (op) {
            case 0 -> {
                try {
                    String nome  = input("Nome do material:");       if (nome == null)  return;
                    String prStr = input("Preço unitário (ex: 29.90):"); if (prStr == null) return;
                    String qtStr = input("Quantidade inicial:");     if (qtStr == null) return;
                    String cat   = input("Categoria (ex: Cimento, Ferramentas, Tintas...):"); if (cat == null) return;
                    double preco = Double.parseDouble(prStr.trim().replace(",", "."));
                    int    qtd   = Integer.parseInt(qtStr.trim());
                    estoqueService.adicionarProduto(new Produto(nome.trim(), preco, qtd, cat.trim()));
                    JOptionPane.showMessageDialog(null, "✅ Material adicionado ao estoque!",
                        TITULO, JOptionPane.INFORMATION_MESSAGE);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "❌ Valor inválido.", TITULO, JOptionPane.ERROR_MESSAGE);
                }
            }
            case 1 -> {
                verProdutos();
                String idStr = input("ID do material a remover:"); if (idStr == null) return;
                try {
                    estoqueService.removerProduto(Integer.parseInt(idStr.trim()));
                    JOptionPane.showMessageDialog(null, "✅ Material removido!",
                        TITULO, JOptionPane.INFORMATION_MESSAGE);
                } catch (ProdutoNaoEncontradoException e) {
                    JOptionPane.showMessageDialog(null, "❌ " + e.getMessage(), TITULO, JOptionPane.ERROR_MESSAGE);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "❌ ID inválido.", TITULO, JOptionPane.ERROR_MESSAGE);
                }
            }
            case 2 -> {
                verProdutos();
                String idStr  = input("ID do material:");                    if (idStr == null)  return;
                String delStr = input("Ajuste de quantidade (+entrada/-saída):"); if (delStr == null) return;
                try {
                    estoqueService.atualizarQuantidade(
                        Integer.parseInt(idStr.trim()), Integer.parseInt(delStr.trim()));
                    JOptionPane.showMessageDialog(null, "✅ Quantidade atualizada!",
                        TITULO, JOptionPane.INFORMATION_MESSAGE);
                } catch (ProdutoNaoEncontradoException | EstoqueInsuficienteException e) {
                    JOptionPane.showMessageDialog(null, "❌ " + e.getMessage(), TITULO, JOptionPane.ERROR_MESSAGE);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "❌ Valor inválido.", TITULO, JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    // ============================================================
    // SEÇÃO 16 — VISUALIZAR ESTOQUE COMPLETO (ADM)
    // Exibe todos os produtos com seus dados e ao final
    // mostra o total de itens e o valor total do estoque.
    // ============================================================
    static void menuVisualizarEstoque() {
        List<Produto> lista = estoqueService.listarProdutos();
        StringBuilder sb = new StringBuilder("📊 ESTOQUE COMPLETO — DEPÓSITO MÃO NA MASSA\n");
        sb.append("─".repeat(70)).append("\n");
        sb.append(String.format("%-4s %-32s %10s %6s  %s%n",
            "ID", "Material", "Preço", "Qtd", "Categoria"));
        sb.append("─".repeat(70)).append("\n");

        int totalItens = 0;
        String catAtual = "";
        for (Produto p : lista) {
            if (!p.getCategoria().equals(catAtual)) {
                catAtual = p.getCategoria();
                sb.append("\n  ▶ ").append(catAtual.toUpperCase()).append("\n");
            }
            sb.append(String.format("[%2d]  %-30s R$%8.2f  %3d   %s%n",
                p.getId(), p.getNome(), p.getPreco(), p.getQuantidade(), p.getCategoria()));
            totalItens += p.getQuantidade();
        }
        sb.append("─".repeat(70)).append("\n");
        sb.append("Total de itens em estoque: ").append(totalItens).append("\n");
        sb.append(String.format("Valor total do estoque:    R$ %.2f",
            estoqueService.calcularValorTotalEstoque()));
        mostrarComScroll(sb.toString(), TITULO + " — Estoque", 680, 520);
    }

    // ============================================================
    // SEÇÃO 17 — VER PEDIDOS (ADM)
    // Lista todos os pedidos realizados na sessão com
    // número, cliente, valor, pagamento e status.
    // ============================================================
    static void menuPedidos() {
        List<Pedido> pedidos = pedidoService.listarPedidos();
        if (pedidos.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "Nenhum pedido realizado ainda.", TITULO, JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("📋 PEDIDOS REALIZADOS (" + pedidos.size() + ")\n");
        sb.append("─".repeat(65)).append("\n");
        for (Pedido p : pedidos) {
            sb.append(String.format("Pedido #%d | %-20s | R$%8.2f | %-20s | %s%n",
                p.getNumeroPedido(),
                p.getCliente().getNome(),
                p.getTotal(),
                p.getFormaPagamento(),
                p.getStatus()));
        }
        mostrarComScroll(sb.toString(), TITULO + " — Pedidos", 680, 400);
    }

    // ============================================================
    // SEÇÃO 18 — VER CLIENTES (ADM)
    // Exibe os dados completos de todos os clientes
    // cadastrados no sistema.
    // ============================================================
    static void menuClientes() {
        List<Cliente> clientes = clienteService.listarClientes();
        if (clientes.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "Nenhum cliente cadastrado.", TITULO, JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("👥 CLIENTES CADASTRADOS (" + clientes.size() + ")\n");
        sb.append("─".repeat(55)).append("\n");
        for (Cliente c : clientes) {
            sb.append(c.exibirDados()).append("\n").append("─".repeat(55)).append("\n");
        }
        mostrarComScroll(sb.toString(), TITULO + " — Clientes", 580, 420);
    }

    // ============================================================
    // SEÇÃO 19 — EXIBIÇÃO COM SCROLL
    // Cria um JTextArea não editável dentro de um JScrollPane
    // para exibir textos longos (catálogo, estoque, pedidos)
    // com barra de rolagem, evitando que o conteúdo seja
    // cortado pela tela.
    // largura/altura definem o tamanho visível da área em px.
    // ============================================================
    static void mostrarComScroll(String conteudo, String titulo, int largura, int altura) {
        JTextArea area = new JTextArea(conteudo);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBackground(null);
        area.setCaretPosition(0); // garante que começa do topo

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(largura, altura));
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JOptionPane.showMessageDialog(null, scroll, titulo, JOptionPane.PLAIN_MESSAGE);
    }

    // ============================================================
    // SEÇÃO 20 — MÉTODO UTILITÁRIO DE INPUT
    // Abstrai o JOptionPane.showInputDialog para evitar
    // repetição de código em todos os métodos que pedem input.
    // ============================================================
    static String input(String mensagem) {
        return JOptionPane.showInputDialog(null, mensagem, TITULO, JOptionPane.PLAIN_MESSAGE);
    }
}
