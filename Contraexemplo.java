import java.util.*;

/**
 * CONTRAEXEMPLO AUTORAL — Browser: AVL vs Learned Treap
 *
 * Demonstra em 3 fases:
 *   FASE 1 — Oráculo observa histórico de buscas e estima frequências
 *   FASE 2 — Estruturas são construídas (AVL ignora oráculo, Treap usa)
 *   FASE 3 — Buscas são realizadas e os custos são comparados
 */
public class Contraexemplo {

    // =========================================================
    //  NÓS
    // =========================================================

    static class TreapNode {
        String url;
        int prioridade;
        TreapNode esq, dir;
        TreapNode(String url, int prioridade) {
            this.url = url;
            this.prioridade = prioridade;
        }
    }

    static class AVLNode {
        String url;
        int altura;
        AVLNode esq, dir;
        AVLNode(String url) {
            this.url = url;
            this.altura = 1;
        }
    }

    // =========================================================
    //  ORÁCULO
    //  Observa um histórico de buscas e estima frequências.
    //  Não usa ML — simula o comportamento de um estimador real.
    // =========================================================

    static class Oraculo {
        Map<String, Integer> frequencias = new HashMap<>();

        // Recebe um histórico de buscas e conta as ocorrências
        void observar(List<String> historico) {
            for (String url : historico) {
                frequencias.put(url, frequencias.getOrDefault(url, 0) + 1);
            }
        }

        // Retorna a frequência estimada de uma URL
        int estimarFrequencia(String url) {
            return frequencias.getOrDefault(url, 0);
        }

        void imprimirEstimativas() {
            System.out.println("  URLs observadas pelo oráculo:");
            System.out.printf("  %-25s %-15s%n", "URL", "Freq. Estimada");
            System.out.println("  ----------------------------------------");
            frequencias.entrySet()
                .stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .forEach(e -> System.out.printf("  %-25s %-15d%n",
                        e.getKey(), e.getValue()));
        }
    }

    // =========================================================
    //  TREAP
    // =========================================================

    static TreapNode raizTreap;
    static int compTreap;

    static TreapNode rotDir(TreapNode y) {
        TreapNode x = y.esq;
        y.esq = x.dir;
        x.dir = y;
        return x;
    }

    static TreapNode rotEsq(TreapNode x) {
        TreapNode y = x.dir;
        x.dir = y.esq;
        y.esq = x;
        return y;
    }

    static TreapNode insertTreap(TreapNode no, String url, int prio) {
        if (no == null) return new TreapNode(url, prio);
        if (url.compareTo(no.url) < 0) {
            no.esq = insertTreap(no.esq, url, prio);
            if (no.esq.prioridade > no.prioridade) no = rotDir(no);
        } else if (url.compareTo(no.url) > 0) {
            no.dir = insertTreap(no.dir, url, prio);
            if (no.dir.prioridade > no.prioridade) no = rotEsq(no);
        }
        return no;
    }

    static boolean buscaTreap(TreapNode no, String url) {
        if (no == null) return false;
        compTreap++;
        if (url.equals(no.url)) return true;
        if (url.compareTo(no.url) < 0) return buscaTreap(no.esq, url);
        return buscaTreap(no.dir, url);
    }

    // =========================================================
    //  AVL
    // =========================================================

    static AVLNode raizAVL;
    static int compAVL;

    static int altura(AVLNode n) { return n == null ? 0 : n.altura; }
    static int fatorBal(AVLNode n) { return n == null ? 0 : altura(n.esq) - altura(n.dir); }

    static AVLNode rotDirAVL(AVLNode y) {
        AVLNode x = y.esq;
        y.esq = x.dir;
        x.dir = y;
        y.altura = Math.max(altura(y.esq), altura(y.dir)) + 1;
        x.altura = Math.max(altura(x.esq), altura(x.dir)) + 1;
        return x;
    }

    static AVLNode rotEsqAVL(AVLNode x) {
        AVLNode y = x.dir;
        x.dir = y.esq;
        y.esq = x;
        x.altura = Math.max(altura(x.esq), altura(x.dir)) + 1;
        y.altura = Math.max(altura(y.esq), altura(y.dir)) + 1;
        return y;
    }

    static AVLNode insertAVL(AVLNode no, String url) {
        if (no == null) return new AVLNode(url);
        if (url.compareTo(no.url) < 0) no.esq = insertAVL(no.esq, url);
        else if (url.compareTo(no.url) > 0) no.dir = insertAVL(no.dir, url);
        else return no;

        no.altura = Math.max(altura(no.esq), altura(no.dir)) + 1;
        int bal = fatorBal(no);

        if (bal > 1  && url.compareTo(no.esq.url) < 0) return rotDirAVL(no);
        if (bal < -1 && url.compareTo(no.dir.url) > 0) return rotEsqAVL(no);
        if (bal > 1  && url.compareTo(no.esq.url) > 0) { no.esq = rotEsqAVL(no.esq); return rotDirAVL(no); }
        if (bal < -1 && url.compareTo(no.dir.url) < 0) { no.dir = rotDirAVL(no.dir); return rotEsqAVL(no); }
        return no;
    }

    static boolean buscaAVL(AVLNode no, String url) {
        if (no == null) return false;
        compAVL++;
        if (url.equals(no.url)) return true;
        if (url.compareTo(no.url) < 0) return buscaAVL(no.esq, url);
        return buscaAVL(no.dir, url);
    }

    // =========================================================
    //  IMPRESSÃO DAS ÁRVORES
    // =========================================================

    static void imprimirAVL(AVLNode no, String prefixo, boolean ehDir) {
        if (no == null) return;
        System.out.println(prefixo + (ehDir ? "direita-- " : "esquerda-- ") + no.url + " (h=" + no.altura + ")");
        String novoPrefixo = prefixo + (ehDir ? "|       " : "        ");
        imprimirAVL(no.esq, novoPrefixo, false);
        imprimirAVL(no.dir, novoPrefixo, true);
    }

    static void imprimirTreap(TreapNode no, String prefixo, boolean ehDir) {
        if (no == null) return;
        System.out.println(prefixo + (ehDir ? "direita-- " : "esquerda-- ") + no.url + " (p=" + no.prioridade + ")");
        String novoPrefixo = prefixo + (ehDir ? "|       " : "        ");
        imprimirTreap(no.esq, novoPrefixo, false);
        imprimirTreap(no.dir, novoPrefixo, true);
    }

    // =========================================================
    //  MAIN
    // =========================================================

    public static void main(String[] args) {

        // URLs do browser
        String[] urls = {
            "google.com", "youtube.com", "gmail.com",
            "github.com", "reddit.com",  "wikipedia.org",
            "stackoverflow.com", "site-raro1.com",
            "site-raro2.com", "site-raro3.com"
        };

        // -------------------------------------------------------
        // FASE 1 — ORÁCULO observa histórico de buscas
        // -------------------------------------------------------
        System.out.println("=================================================");
        System.out.println("  FASE 1 : ORACULO observa historico de buscas");
        System.out.println("=================================================");
        System.out.println("  Simulando historico de navegacao do usuario...");
        System.out.println("  (Sites populares aparecem muito mais que raros)\n");

        // Gera historico proporcional — simula uso real do browser
        List<String> historico = new ArrayList<>();
        int[] pesos = {30, 30, 30, 30, 30, 30, 30, 30, 30, 30};
        for (int i = 0; i < urls.length; i++) {
            for (int j = 0; j < pesos[i] / 20; j++) {
                historico.add(urls[i]);
            }
        }
        Collections.shuffle(historico);

        // Oráculo observa e estima
        Oraculo oraculo = new Oraculo();
        oraculo.observar(historico);
        oraculo.imprimirEstimativas();

        System.out.println("\n  O oraculo nao usa ML — apenas conta ocorrencias");
        System.out.println("  no historico e usa isso como estimativa de");
        System.out.println("  frequencia futura. Simples e eficaz.\n");

        // -------------------------------------------------------
        // FASE 2 — CONSTRUÇÃO DAS ESTRUTURAS
        // -------------------------------------------------------
        System.out.println("=================================================");
        System.out.println("  FASE 2 : CONSTRUCAO DAS ESTRUTURAS");
        System.out.println("=================================================");
        System.out.println("  AVL: ignora o oraculo, organiza so por ordem");
        System.out.println("  alfabetica e mantem altura balanceada.\n");
        System.out.println("  Treap: usa frequencia estimada pelo oraculo");
        System.out.println("  como prioridade — sites mais acessados sobem.\n");

        for (String url : urls) {
            int prioridade = oraculo.estimarFrequencia(url);
            raizTreap = insertTreap(raizTreap, url, prioridade);
            raizAVL   = insertAVL(raizAVL, url);
        }

        // Imprime estrutura da AVL
        System.out.println("  Estrutura da AVL (raiz = " + raizAVL.url + "):");
        System.out.println("  raiz-- " + raizAVL.url + " (h=" + raizAVL.altura + ")");
        imprimirAVL(raizAVL.esq, "  ", false);
        imprimirAVL(raizAVL.dir, "  ", true);

        System.out.println();

        // Imprime estrutura da Treap
        System.out.println("  Estrutura da Treap (raiz = " + raizTreap.url + ", p=" + raizTreap.prioridade + "):");
        System.out.println("  raiz-- " + raizTreap.url + " (p=" + raizTreap.prioridade + ")");
        imprimirTreap(raizTreap.esq, "  ", false);
        imprimirTreap(raizTreap.dir, "  ", true);

        System.out.println();

        // -------------------------------------------------------
        // FASE 3 — COMPARAÇÃO DE BUSCAS
        // -------------------------------------------------------
        System.out.println("=================================================");
        System.out.println("  FASE 3 : COMPARACAO DE BUSCAS");
        System.out.println("=================================================");
        System.out.printf("  %-22s %-10s %-8s %-8s %-10s%n",
                "URL", "Acessos", "AVL", "Treap", "Resultado");
        System.out.println("  -------------------------------------------------------");

        int totalAVL = 0, totalTreap = 0;

        for (int i = 0; i < urls.length; i++) {
            String url = urls[i];
            int acessos = pesos[i];

            compAVL = 0;
            buscaAVL(raizAVL, url);

            compTreap = 0;
            buscaTreap(raizTreap, url);

            totalAVL   += compAVL * acessos;
            totalTreap += compTreap * acessos;

            String resultado = compTreap < compAVL ? "Treap melhor"
                             : compAVL < compTreap ? "AVL melhor"
                             : "Igual";

            System.out.printf("  %-22s %-10d %-8d %-8d %-10s%n",
                    url, acessos, compAVL, compTreap, resultado);
        }

        // Resultado final
        System.out.println("  -------------------------------------------------------");
        System.out.println("\n  Custo total ponderado (comparacoes x acessos):\n");
        System.out.printf("  %-22s %d comparacoes%n", "AVL:", totalAVL);
        System.out.printf("  %-22s %d comparacoes%n", "Learned Treap:", totalTreap);
        System.out.println();

        int economia = totalAVL - totalTreap;
        double reducao = (double) economia / totalAVL * 100;

        if (economia > 0) {
            System.out.printf("  Learned Treap economizou %d comparacoes.%n", economia);
            System.out.printf("  Reducao de %.1f%% no custo total de busca.%n", reducao);
            System.out.println("\n  Conclusao: a Learned Treap se sobressai porque");
            System.out.println("  sites populares ficam na raiz — e sao justamente");
            System.out.println("  os mais buscados. A AVL nao considera isso.");
        } else {
            System.out.println("  AVL foi mais eficiente neste cenario.");
        }
        System.out.println("=================================================");
    }
}