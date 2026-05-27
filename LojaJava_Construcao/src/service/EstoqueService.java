package service;

import exception.EstoqueInsuficienteException;
import exception.ProdutoNaoEncontradoException;
import model.Produto;

import java.util.ArrayList;
import java.util.List;

// ============================================================
// CLASSE: EstoqueService
// Gerencia o estoque de materiais de construção do depósito.
// Responsável por: listar, buscar, adicionar, remover produtos
// e controlar a quantidade disponível de cada item.
// O construtor pré-popula o catálogo com produtos reais do
// setor de construção civil.
// ============================================================

public class EstoqueService {

    // --------------------------------------------------------
    // SEÇÃO 1 — REPOSITÓRIO EM MEMÓRIA
    // Lista que armazena todos os produtos do estoque.
    // --------------------------------------------------------
    private List<Produto> produtos = new ArrayList<>();

    // --------------------------------------------------------
    // SEÇÃO 2 — CARGA INICIAL DO ESTOQUE
    // O construtor preenche o estoque com produtos típicos
    // de um depósito de material de construção, organizados
    // por categorias: Cimento, Ferramentas, Alvenaria,
    // Tintas, Hidráulica, Elétrica, Acabamento e Segurança.
    // --------------------------------------------------------
    public EstoqueService() {

        // --- Cimentos ---
        produtos.add(new Produto("Cimento Votoran CP II 50kg",       35.90, 200, "Cimento"));
        produtos.add(new Produto("Cimento Itambé CP III 50kg",        34.50, 150, "Cimento"));
        produtos.add(new Produto("Cimento Cauê CP V ARI 50kg",        38.00, 100, "Cimento"));
        produtos.add(new Produto("Cimento Nassau CP II 50kg",         33.90, 180, "Cimento"));

        // --- Alvenaria / Argamassas ---
        produtos.add(new Produto("Tijolo Baiano (cx 100 un)",         89.00,  80, "Alvenaria"));
        produtos.add(new Produto("Bloco de Concreto 14x19x39",         2.50, 500, "Alvenaria"));
        produtos.add(new Produto("Argamassa ACII Weber 20kg",         22.90,  90, "Alvenaria"));
        produtos.add(new Produto("Areia Média Lavada (saco 20kg)",    15.00, 300, "Alvenaria"));
        produtos.add(new Produto("Brita 1 (saco 20kg)",               14.50, 250, "Alvenaria"));

        // --- Ferramentas ---
        produtos.add(new Produto("Pá de Bico Tramontina",             62.90,  40, "Ferramentas"));
        produtos.add(new Produto("Enxada Reta 2,5lb Tramontina",      54.90,  35, "Ferramentas"));
        produtos.add(new Produto("Colher de Pedreiro 8\" Tramontina", 29.90,  60, "Ferramentas"));
        produtos.add(new Produto("Martelo Carpinteiro 20oz",          48.00,  30, "Ferramentas"));
        produtos.add(new Produto("Nível de Bolha 60cm Vonder",        39.90,  25, "Ferramentas"));
        produtos.add(new Produto("Picareta 3kg Tramontina",           79.90,  20, "Ferramentas"));
        produtos.add(new Produto("Carrinho de Mão 80L Importway",    189.00,  15, "Ferramentas"));

        // --- Tintas ---
        produtos.add(new Produto("Tinta Coral Acrílica 18L Branco",  229.90,  30, "Tintas"));
        produtos.add(new Produto("Tinta Suvinil Fosca 18L",          219.00,  25, "Tintas"));
        produtos.add(new Produto("Massa Corrida Suvinil 25kg",        64.90,  40, "Tintas"));
        produtos.add(new Produto("Selador Acrílico Coral 18L",        98.90,  20, "Tintas"));
        produtos.add(new Produto("Tinta Piso Coral 3,6L Cinza",       89.90,  18, "Tintas"));

        // --- Hidráulica ---
        produtos.add(new Produto("Tubo PVC Soldável 25mm 6m",         18.90,  80, "Hidráulica"));
        produtos.add(new Produto("Tubo PVC Esgoto 100mm 6m",          42.00,  50, "Hidráulica"));
        produtos.add(new Produto("Registro de Gaveta 3/4 Deca",       39.90,  30, "Hidráulica"));
        produtos.add(new Produto("Vaso Sanitário Axis Deca",         249.00,  12, "Hidráulica"));
        produtos.add(new Produto("Torneira Cozinha Lorenzetti Bica",  79.90,  20, "Hidráulica"));

        // --- Elétrica ---
        produtos.add(new Produto("Cabo Flexível 2,5mm² 100m",         89.90,  25, "Elétrica"));
        produtos.add(new Produto("Disjuntor Bipolar 20A Schneider",   34.50,  40, "Elétrica"));
        produtos.add(new Produto("Tomada 2P+T Tramontina 10A",          8.90, 100, "Elétrica"));
        produtos.add(new Produto("Interruptor Simples Tramontina",      6.90, 100, "Elétrica"));
        produtos.add(new Produto("Caixa de Luz 4x2 Tigre",             2.50, 200, "Elétrica"));

        // --- Acabamento ---
        produtos.add(new Produto("Cerâmica 45x45 Portinari (m²)",     48.90,  60, "Acabamento"));
        produtos.add(new Produto("Porcelanato 60x60 Polido (m²)",     89.00,  40, "Acabamento"));
        produtos.add(new Produto("Rejunte Cinza 1kg Quartzolit",        9.50,  80, "Acabamento"));
        produtos.add(new Produto("Cola Branca p/ Cerâmica 20kg",      29.90,  50, "Acabamento"));
        produtos.add(new Produto("Rodapé MDF 7cm 2,4m",               18.90,  70, "Acabamento"));

        // --- Segurança ---
        produtos.add(new Produto("Capacete de Obra Amarelo",          22.90,  30, "Segurança"));
        produtos.add(new Produto("Luva de Raspa de Couro (par)",      18.50,  50, "Segurança"));
        produtos.add(new Produto("Óculos de Proteção Incolor",        12.90,  45, "Segurança"));
        produtos.add(new Produto("Bota de PVC Cano Longo Nr.42",      69.90,  20, "Segurança"));
    }

    // --------------------------------------------------------
    // SEÇÃO 3 — CONSULTAS
    // listarProdutos(): retorna toda a lista do estoque.
    // buscarPorId(): localiza um produto pelo ID;
    //   lança ProdutoNaoEncontradoException se não achar.
    // --------------------------------------------------------
    public List<Produto> listarProdutos() {
        return produtos;
    }

    public Produto buscarPorId(int id) throws ProdutoNaoEncontradoException {
        for (Produto p : produtos) {
            if (p.getId() == id) return p;
        }
        throw new ProdutoNaoEncontradoException(id);
    }

    // --------------------------------------------------------
    // SEÇÃO 4 — GESTÃO DO ESTOQUE (ADM)
    // adicionarProduto(): insere um novo item no catálogo.
    // removerProduto(): exclui o produto pelo ID.
    // --------------------------------------------------------
    public void adicionarProduto(Produto p) {
        produtos.add(p);
    }

    public void removerProduto(int id) throws ProdutoNaoEncontradoException {
        Produto p = buscarPorId(id);
        produtos.remove(p);
    }

    // --------------------------------------------------------
    // SEÇÃO 5 — ATUALIZAÇÃO DE QUANTIDADE
    // Aplica um delta (positivo para entrada, negativo para
    // saída) na quantidade do produto.
    // Lança EstoqueInsuficienteException se o resultado
    // ficar abaixo de zero (não pode ter estoque negativo).
    // --------------------------------------------------------
    public void atualizarQuantidade(int id, int delta)
            throws ProdutoNaoEncontradoException, EstoqueInsuficienteException {
        Produto p = buscarPorId(id);
        int novaQtd = p.getQuantidade() + delta;
        if (novaQtd < 0)
            throw new EstoqueInsuficienteException(p.getNome(), p.getQuantidade());
        p.setQuantidade(novaQtd);
    }

    // --------------------------------------------------------
    // SEÇÃO 6 — VALORIZAÇÃO DO ESTOQUE
    // Calcula o valor total de todos os produtos em estoque.
    // Útil para relatórios gerenciais do depósito.
    // --------------------------------------------------------
    public double calcularValorTotalEstoque() {
        double total = 0;
        for (Produto p : produtos) total += p.getPreco() * p.getQuantidade();
        return total;
    }
}
