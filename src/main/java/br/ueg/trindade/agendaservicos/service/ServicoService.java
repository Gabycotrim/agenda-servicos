
package br.ueg.trindade.agendaservicos.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import br.ueg.trindade.agendaservicos.event.ImagemExclusaoEvent;
import br.ueg.trindade.agendaservicos.event.ImagemRollbackEvent;
import br.ueg.trindade.agendaservicos.exception.RecursoNaoEncontradoException;
import br.ueg.trindade.agendaservicos.exception.ServicoVinculadoException;
import br.ueg.trindade.agendaservicos.model.Servico;
import br.ueg.trindade.agendaservicos.repository.ServicoRepository;

@Service
public class ServicoService {

    private static final Logger logger =
            LoggerFactory.getLogger(ServicoService.class);

    private final ServicoRepository servicoRepository;
    private final ImagemService imagemService;
    private final ApplicationEventPublisher eventPublisher;

    public ServicoService(
            ServicoRepository servicoRepository,
            ImagemService imagemService,
            ApplicationEventPublisher eventPublisher) {

        this.servicoRepository = servicoRepository;
        this.imagemService = imagemService;
        this.eventPublisher = eventPublisher;
    }

    public List<Servico> listarTodos() {
        return servicoRepository.findAll();
    }

    public Servico buscarPorId(Long id) {
        return servicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Serviço não encontrado"
                ));
    }

    public Resource carregarImagem(Long id) {

        Servico servico = buscarPorId(id);

        if (servico.getImagem() == null
                || servico.getImagem().isBlank()) {

            throw new RecursoNaoEncontradoException(
                    "Este serviço não possui imagem cadastrada."
            );
        }

        return imagemService.carregarImagem(servico.getImagem());
    }

    // Cadastro sem imagem
    public Servico criar(Servico servico) {
        return criar(servico, null);
    }

    // Cadastro com imagem
    public Servico criar(Servico servico, MultipartFile arquivo) {

        validarServico(servico);

        String nomeImagem = null;

        try {
            if (arquivo != null && !arquivo.isEmpty()) {
                nomeImagem = imagemService.salvarImagem(arquivo);
                servico.setImagem(nomeImagem);
            }

            return servicoRepository.save(servico);

        } catch (RuntimeException e) {

            if (nomeImagem != null) {
                try {
                    imagemService.excluirImagem(nomeImagem);
                } catch (RuntimeException erroLimpeza) {
                    e.addSuppressed(erroLimpeza);
                }
            }

            throw e;
        }
    }

    // Atualização sem nova imagem
    @Transactional
    public Servico atualizar(Long id, Servico servicoAtualizado) {
        return atualizar(id, servicoAtualizado, null);
    }

    // Atualização com possibilidade de substituir imagem
    @Transactional
    public Servico atualizar(
            Long id,
            Servico servicoAtualizado,
            MultipartFile arquivo) {

        Servico servico = buscarPorId(id);

        validarServico(servicoAtualizado);

        servico.setNome(servicoAtualizado.getNome());
        servico.setDescricao(servicoAtualizado.getDescricao());
        servico.setPreco(servicoAtualizado.getPreco());
        servico.setDuracaoMinutos(
                servicoAtualizado.getDuracaoMinutos()
        );

        String imagemAnterior = servico.getImagem();
        String novaImagem = null;

        if (arquivo != null && !arquivo.isEmpty()) {

            novaImagem = imagemService.salvarImagem(arquivo);

            eventPublisher.publishEvent(
                    new ImagemRollbackEvent(novaImagem)
            );

            servico.setImagem(novaImagem);
        }

        Servico servicoSalvo = servicoRepository.save(servico);

        // A imagem antiga só será excluída após o commit.
        if (novaImagem != null
                && imagemAnterior != null
                && !imagemAnterior.isBlank()) {

            eventPublisher.publishEvent(
                    new ImagemExclusaoEvent(imagemAnterior)
            );
        }

        return servicoSalvo;
    }

    // Exclusão do serviço e de sua imagem
    @Transactional
    public void excluir(Long id) {

        Servico servico = buscarPorId(id);

        String imagem = servico.getImagem();

    if (servicoRepository.possuiAgendamentos(id)) {
        throw new ServicoVinculadoException(
            "Não é possível excluir este serviço, pois ele está vinculado a agendamentos existentes."
        );
    }

        servicoRepository.delete(servico);

        // A imagem será removida somente após o commit.
        if (imagem != null && !imagem.isBlank()) {

            eventPublisher.publishEvent(
                    new ImagemExclusaoEvent(imagem)
            );
        }
    }

    private void validarServico(Servico servico) {

        if (servico.getNome() == null
                || servico.getNome().isBlank()) {

            throw new IllegalArgumentException(
                    "O nome do serviço é obrigatório"
            );
        }

        if (servico.getPreco() == null
                || servico.getPreco() <= 0) {

            throw new IllegalArgumentException(
                    "O preço deve ser maior que zero"
            );
        }

        if (servico.getDuracaoMinutos() == null
                || servico.getDuracaoMinutos() <= 0) {

            throw new IllegalArgumentException(
                    "A duração deve ser maior que zero"
            );
        }
    }
}
