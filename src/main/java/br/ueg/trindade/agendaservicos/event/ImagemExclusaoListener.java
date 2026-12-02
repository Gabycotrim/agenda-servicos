
package br.ueg.trindade.agendaservicos.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import br.ueg.trindade.agendaservicos.service.ImagemService;

@Component
public class ImagemExclusaoListener {

    private static final Logger logger =
            LoggerFactory.getLogger(ImagemExclusaoListener.class);

    private final ImagemService imagemService;

    public ImagemExclusaoListener(ImagemService imagemService) {
        this.imagemService = imagemService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void excluirImagemAposCommit(ImagemExclusaoEvent evento) {
        excluirImagem(evento.nomeArquivo(), "após commit");
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_ROLLBACK)
    public void excluirImagemAposRollback(ImagemRollbackEvent evento) {
        excluirImagem(evento.nomeArquivo(), "após rollback");
    }

    private void excluirImagem(String nomeArquivo, String operacao) {

        if (nomeArquivo == null || nomeArquivo.isBlank()) {
            return;
        }

        try {
            imagemService.excluirImagem(nomeArquivo);

            logger.info(
                    "Imagem excluída com sucesso {}: {}",
                    operacao,
                    nomeArquivo
            );

        } catch (RuntimeException e) {
            logger.error(
                    "Falha ao excluir imagem {}: {}",
                    operacao,
                    nomeArquivo,
                    e
            );
        }
    }
}
