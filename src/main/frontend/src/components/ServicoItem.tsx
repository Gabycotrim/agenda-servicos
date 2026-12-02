
import { useEffect, useState } from "react";
import api from "../services/api";
import type { Servico } from "../types/Servico";
import Botao from "./Botao";

interface ServicoItemProps {
    servico: Servico;
    onEditar: (servico: Servico) => void;
    onExcluir: (id: number) => void;
}

function ServicoItem({
    servico,
    onEditar,
    onExcluir,
}: ServicoItemProps) {
    const [imagemUrl, setImagemUrl] = useState<string | null>(null);

    useEffect(() => {
        let urlTemporaria: string | null = null;
        let cancelado = false;

        async function carregarImagem() {
            if (!servico.imagem) {
                setImagemUrl(null);
                return;
            }

            try {
                const resposta = await api.get(
                    `/servicos/${servico.id}/imagem`,
                    { responseType: "blob" }
                );

                if (cancelado) return;

                urlTemporaria = URL.createObjectURL(resposta.data);
                setImagemUrl(urlTemporaria);

            } catch (erro) {
                console.error(
                    `Erro ao carregar imagem do serviço ${servico.id}:`,
                    erro
                );
                setImagemUrl(null);
            }
        }

        carregarImagem();

        return () => {
            cancelado = true;

            if (urlTemporaria) {
                URL.revokeObjectURL(urlTemporaria);
            }
        };
    }, [servico.id, servico.imagem]);

    return (
        <li className="flex flex-wrap items-center justify-between gap-4 rounded-lg border border-gray-200 bg-white p-4">

            <div className="flex min-w-0 flex-1 items-center gap-4">

                {imagemUrl ? (
                    <img
                        src={imagemUrl}
                        alt={`Imagem do serviço ${servico.nome}`}
                        className="h-24 w-24 rounded-lg border border-gray-200 object-cover"
                    />
                ) : (
                    <div className="flex h-24 w-24 items-center justify-center rounded-lg bg-gray-100 text-xs text-gray-500">
                        Sem imagem
                    </div>
                )}

                <div className="min-w-0">
                    <strong>{servico.nome}</strong>

                    <p className="text-sm text-gray-600">
                        {servico.descricao}
                    </p>

                    <p className="text-sm text-gray-700">
                        Preço:{" "}
                        {servico.preco.toLocaleString("pt-BR", {
                            style: "currency",
                            currency: "BRL",
                        })}
                    </p>

                    <p className="text-sm text-gray-700">
                        Duração: {servico.duracaoMinutos} minutos
                    </p>
                </div>

            </div>

            <div className="flex gap-2">
                <Botao
                    variante="primario"
                    type="button"
                    onClick={() => onEditar(servico)}
                >
                    Editar
                </Botao>

                <Botao
                    variante="perigo"
                    type="button"
                    onClick={() => onExcluir(servico.id)}
                >
                    Excluir
                </Botao>
            </div>

        </li>
    );
}

export default ServicoItem;
