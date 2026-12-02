
package br.ueg.trindade.agendaservicos.controller;

import java.util.List;
import java.util.Locale;

import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import br.ueg.trindade.agendaservicos.model.Servico;
import br.ueg.trindade.agendaservicos.service.ServicoService;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api")
public class ServicoController {

    private final ServicoService servicoService;

    public ServicoController(ServicoService servicoService) {
        this.servicoService = servicoService;
    }

    @GetMapping("/servicos")
    public List<Servico> listarTodos() {
        return servicoService.listarTodos();
    }

    @GetMapping("/servicos/{id}")
    public Servico buscarPorId(@PathVariable Long id) {
        return servicoService.buscarPorId(id);
    }

    // Visualização da imagem - usuários autenticados
    @GetMapping("/servicos/{id}/imagem")
    public ResponseEntity<Resource> visualizarImagem(
            @PathVariable Long id) {

        Resource imagem = servicoService.carregarImagem(id);

        return ResponseEntity.ok()
                .contentType(identificarTipoImagem(imagem))
                .body(imagem);
    }

    private MediaType identificarTipoImagem(Resource imagem) {

        String nome = imagem.getFilename();

        if (nome == null) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }

        String nomeMinusculo = nome.toLowerCase(Locale.ROOT);

        if (nomeMinusculo.endsWith(".jpg")
                || nomeMinusculo.endsWith(".jpeg")) {
            return MediaType.IMAGE_JPEG;
        }

        if (nomeMinusculo.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        }

        if (nomeMinusculo.endsWith(".webp")) {
            return MediaType.parseMediaType("image/webp");
        }

        return MediaType.APPLICATION_OCTET_STREAM;
    }

    // Cadastro sem imagem - JSON
    @PreAuthorize("hasRole('Administrador')")
    @PostMapping(
            value = "/servicos",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public Servico criar(@RequestBody Servico servico) {
        return servicoService.criar(servico);
    }

    // Cadastro com imagem - multipart/form-data
    @PreAuthorize("hasRole('Administrador')")
    @PostMapping(
            value = "/servicos",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public Servico criarComImagem(
            @RequestPart("servico") Servico servico,
            @RequestPart(value = "imagem", required = false)
            MultipartFile imagem) {

        return servicoService.criar(servico, imagem);
    }

    // Atualização sem imagem - JSON
    @PreAuthorize("hasRole('Administrador')")
    @PutMapping(
            value = "/servicos/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public Servico atualizar(
            @PathVariable Long id,
            @RequestBody Servico servicoAtualizado) {

        return servicoService.atualizar(id, servicoAtualizado);
    }

    // Atualização com imagem - multipart/form-data
    @PreAuthorize("hasRole('Administrador')")
    @PutMapping(
            value = "/servicos/{id}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public Servico atualizarComImagem(
            @PathVariable Long id,
            @RequestPart("servico") Servico servicoAtualizado,
            @RequestPart(value = "imagem", required = false)
            MultipartFile imagem) {

        return servicoService.atualizar(
                id,
                servicoAtualizado,
                imagem
        );
    }

    @PreAuthorize("hasRole('Administrador')")
    @DeleteMapping("/servicos/{id}")
    public void excluir(@PathVariable Long id) {
        servicoService.excluir(id);
    }
}
