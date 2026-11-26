package cabenobolso.model;

/**
 * Classe utilitária para valores em dinheiro.
 *
 * Todo o sistema guarda os valores em CENTAVOS, usando o tipo long (inteiro).
 * Assim não acontecem erros de arredondamento que o double causaria
 * (por exemplo, 0.1 + 0.2 em double não dá exatamente 0.3).
 * Ex.: R$ 90,00 fica guardado como 9000.
 */
public class Dinheiro {

    /**
     * Converte o texto digitado pelo usuário em centavos.
     * Aceita "90", "90,00", "90,5", "90.50" e "R$ 90,00".
     * Valores negativos são convertidos normalmente; quem decide se
     * eles são permitidos é o Planejamento.
     */
    public static long paraCentavos(String texto) throws RegraNegocioException {
        if (texto == null || texto.trim().length() == 0) {
            throw new RegraNegocioException("Informe um valor.");
        }
        String limpo = texto.trim().replace("R$", "").trim().replace(",", ".");

        boolean negativo = false;
        if (limpo.startsWith("-")) {
            negativo = true;
            limpo = limpo.substring(1).trim();
        }

        String parteReais = limpo;
        String parteCentavos = "0";
        int ponto = limpo.indexOf(".");
        if (ponto >= 0) {
            if (limpo.indexOf(".", ponto + 1) >= 0) {
                throw new RegraNegocioException("Valor inválido: \"" + texto.trim() + "\".");
            }
            parteReais = limpo.substring(0, ponto);
            parteCentavos = limpo.substring(ponto + 1);
            if (parteCentavos.length() == 0 || parteCentavos.length() > 2) {
                throw new RegraNegocioException("Use no máximo duas casas decimais (centavos).");
            }
            if (parteCentavos.length() == 1) {
                parteCentavos = parteCentavos + "0"; // "90,5" vira 90 reais e 50 centavos
            }
        }
        if (parteReais.length() == 0) {
            parteReais = "0";
        }

        long reais;
        long centavos;
        try {
            reais = Long.parseLong(parteReais);
            centavos = Long.parseLong(parteCentavos);
        } catch (NumberFormatException e) {
            throw new RegraNegocioException("Valor inválido: \"" + texto.trim() + "\". Use números, por exemplo 90,00.");
        }
        if (reais < 0 || centavos < 0) {
            throw new RegraNegocioException("Valor inválido: \"" + texto.trim() + "\".");
        }

        long total = reais * 100 + centavos;
        if (negativo) {
            return -total;
        }
        return total;
    }

    /** Formata centavos como texto em reais. Ex.: 7500 vira "R$ 75,00". */
    public static String formatar(long centavos) {
        String sinal = "";
        if (centavos < 0) {
            sinal = "-";
            centavos = -centavos;
        }
        long reais = centavos / 100;
        long resto = centavos % 100;
        String textoCentavos;
        if (resto < 10) {
            textoCentavos = "0" + resto;
        } else {
            textoCentavos = "" + resto;
        }
        return sinal + "R$ " + reais + "," + textoCentavos;
    }
}
