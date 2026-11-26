package cabenobolso.persistencia;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;

import cabenobolso.model.Planejamento;

/**
 * Implementação da interface Persistencia usando serialização de objetos
 * (ObjectOutputStream / ObjectInputStream) em um arquivo local.
 *
 * A serialização é recursiva: ao gravar o Planejamento, são gravados juntos os
 * participantes e as despesas. Como cada despesa aponta para os MESMOS objetos
 * Participante do planejamento, ao carregar o Java recria essas ligações sem
 * duplicar ninguém.
 */
public class PersistenciaArquivo implements Persistencia {

    @Override
    public void salvar(Planejamento planejamento, String caminho) throws PersistenciaException {
        FileOutputStream fos = null;
        ObjectOutputStream oos = null;
        try {
            fos = new FileOutputStream(new File(caminho));
            oos = new ObjectOutputStream(fos);
            oos.writeObject(planejamento);
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao salvar o arquivo \"" + caminho + "\": " + e.getMessage());
        } finally {
            fechar(oos);
            fechar(fos);
        }
    }

    @Override
    public Planejamento carregar(String caminho) throws PersistenciaException {
        File arquivo = new File(caminho);
        if (!arquivo.exists() || !arquivo.isFile()) {
            throw new PersistenciaException("Arquivo não encontrado: \"" + caminho + "\".");
        }

        FileInputStream fis = null;
        ObjectInputStream ois = null;
        try {
            fis = new FileInputStream(arquivo);
            ois = new ObjectInputStream(fis);
            Object lido = ois.readObject();
            if (!(lido instanceof Planejamento)) {
                throw new PersistenciaException("O arquivo \"" + caminho + "\" não contém um planejamento.");
            }
            return (Planejamento) lido;
        } catch (ClassNotFoundException e) {
            throw new PersistenciaException("Arquivo inválido ou de outra versão: \"" + caminho + "\".");
        } catch (IOException e) {
            throw new PersistenciaException("Arquivo inválido ou corrompido: \"" + caminho + "\".");
        } finally {
            fechar(ois);
            fechar(fis);
        }
    }

    /** Fecha o fluxo de saída, se ele tiver sido aberto. */
    private void fechar(OutputStream fluxo) {
        if (fluxo != null) {
            try {
                fluxo.close();
            } catch (IOException e) {
                // nada a fazer: o arquivo já foi processado
            }
        }
    }

    /** Fecha o fluxo de entrada, se ele tiver sido aberto. */
    private void fechar(InputStream fluxo) {
        if (fluxo != null) {
            try {
                fluxo.close();
            } catch (IOException e) {
                // nada a fazer: o arquivo já foi processado
            }
        }
    }
}
