
package br.ueg.trindade.agendaservicos.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;

import br.ueg.trindade.agendaservicos.exception.RecursoNaoEncontradoException;
import br.ueg.trindade.agendaservicos.model.Servico;
import br.ueg.trindade.agendaservicos.repository.ServicoRepository;

@Service
public class ServicoService {

    private static final Logger logger =
            LoggerFactory.getLogger(ServicoService.class);

    private final ServicoRepository servicoRepository;
    private final ImagemService imagemService;

    public ServicoService(
            ServicoRepository servicoRepository,
            ImagemService imagemService) {

        this.servicoRepository = servicoRepository;
        this.imagemService = imagemService;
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
    public Servico atualizar(Long id, Servico servicoAtualizado) {
        return atualizar(id, servicoAtualizado, null);
    }

    // Atualização com possibilidade de substituir imagem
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
            servico.setImagem(novaImagem);
        }

        Servico servicoSalvo;

        try {
            servicoSalvo = servicoRepository.save(servico);

        } catch (RuntimeException e) {

            if (novaImagem != null) {
                try {
                    imagemService.excluirImagem(novaImagem);
                } catch (RuntimeException erroLimpeza) {
                    e.addSuppressed(erroLimpeza);
                }
            }

            throw e;
        }

        // Exclui a imagem anterior após salvar a atualização
        if (novaImagem != null
                && imagemAnterior != null
                && !imagemAnterior.isBlank()) {

            try {
                imagemService.excluirImagem(imagemAnterior);

            } catch (RuntimeException e) {
                logger.warn(
                        "Não foi possível excluir a imagem antiga: {}",
                        imagemAnterior,
                        e
                );
            }
        }

        return servicoSalvo;
    }

    // Exclusão do serviço e de sua imagem
    public void excluir(Long id) {

        Servico servico = buscarPorId(id);

        servicoRepository.delete(servico);

        try {
            imagemService.excluirImagem(servico.getImagem());

        } catch (RuntimeException e) {
            logger.warn(
                    "Não foi possível excluir a imagem do serviço: {}",
                    servico.getImagem(),
                    e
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
