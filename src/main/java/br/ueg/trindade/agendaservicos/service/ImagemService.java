
package br.ueg.trindade.agendaservicos.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

@Service
public class ImagemService {

    private final Path diretorio = Paths.get("uploads/servicos")
            .toAbsolutePath()
            .normalize();

    public String salvarImagem(MultipartFile arquivo) {

        validarImagem(arquivo);

        try {
            byte[] dados = arquivo.getBytes();

            String tipo = arquivo.getContentType();

            if (!verificarAssinatura(dados, tipo)) {
                throw new IllegalArgumentException(
                        "O conteúdo do arquivo não corresponde ao formato informado."
                );
            }

            Files.createDirectories(diretorio);

            String extensao = obterExtensao(tipo);

            String nomeArquivo = UUID.randomUUID().toString()
                    + extensao;

            Path destino = diretorio.resolve(nomeArquivo)
                    .normalize();

            if (!destino.startsWith(diretorio)) {
                throw new IllegalArgumentException(
                        "Caminho de arquivo inválido."
                );
            }

            Files.write(destino, dados);

            return nomeArquivo;

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Erro ao salvar a imagem do serviço.", e
            );
        }
    }

    private void validarImagem(MultipartFile arquivo) {

        if (arquivo == null || arquivo.isEmpty()) {
            throw new IllegalArgumentException(
                    "Selecione uma imagem."
            );
        }

        String tipo = arquivo.getContentType();

        if (tipo == null ||
                !(tipo.equals("image/jpeg")
                || tipo.equals("image/png")
                || tipo.equals("image/webp"))) {

            throw new IllegalArgumentException(
                    "Formato inválido. Envie JPG, PNG ou WEBP."
            );
        }

        if (arquivo.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "A imagem deve ter no máximo 5 MB."
            );
        }
    }

    private boolean verificarAssinatura(byte[] dados, String tipo) {

        // JPEG
        if ("image/jpeg".equals(tipo)) {
            return dados.length >= 3
                    && (dados[0] & 0xFF) == 0xFF
                    && (dados[1] & 0xFF) == 0xD8
                    && (dados[2] & 0xFF) == 0xFF;
        }

        // PNG
        if ("image/png".equals(tipo)) {
            return dados.length >= 8
                    && (dados[0] & 0xFF) == 0x89
                    && (dados[1] & 0xFF) == 0x50
                    && (dados[2] & 0xFF) == 0x4E
                    && (dados[3] & 0xFF) == 0x47
                    && (dados[4] & 0xFF) == 0x0D
                    && (dados[5] & 0xFF) == 0x0A
                    && (dados[6] & 0xFF) == 0x1A
                    && (dados[7] & 0xFF) == 0x0A;
        }

        // WEBP
        if ("image/webp".equals(tipo)) {
            return dados.length >= 12
                    && dados[0] == 'R'
                    && dados[1] == 'I'
                    && dados[2] == 'F'
                    && dados[3] == 'F'
                    && dados[8] == 'W'
                    && dados[9] == 'E'
                    && dados[10] == 'B'
                    && dados[11] == 'P';
        }

        return false;
    }

    private String obterExtensao(String tipo) {

        switch (tipo) {
            case "image/jpeg":
                return ".jpg";

            case "image/png":
                return ".png";

            case "image/webp":
                return ".webp";

            default:
                throw new IllegalArgumentException(
                        "Formato de imagem não suportado."
                );
        }
    }

    public void excluirImagem(String nomeArquivo) {

        if (nomeArquivo == null || nomeArquivo.isBlank()) {
            return;
        }

        try {
            Path arquivo = diretorio.resolve(nomeArquivo)
                    .normalize();

            if (!arquivo.startsWith(diretorio)
                    || arquivo.equals(diretorio)) {
                throw new IllegalArgumentException(
                        "Caminho de imagem inválido."
                );
            }

            Files.deleteIfExists(arquivo);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Erro ao excluir a imagem.", e
            );
        }
    }

    public Resource carregarImagem(String nomeArquivo) {

        if (nomeArquivo == null || nomeArquivo.isBlank()) {
            throw new IllegalArgumentException(
                "Nome da imagem não informado."
            );
        }

        Path arquivo = diretorio.resolve(nomeArquivo)
            .normalize();

        if (!arquivo.startsWith(diretorio)
                || arquivo.equals(diretorio)) {
            throw new IllegalArgumentException(
                "Caminho de imagem inválido."
            );
        }

        if (!Files.isRegularFile(arquivo)) {
            throw new IllegalArgumentException(
                "Imagem não encontrada."
            );
        }

        return new FileSystemResource(arquivo);
    }
}
