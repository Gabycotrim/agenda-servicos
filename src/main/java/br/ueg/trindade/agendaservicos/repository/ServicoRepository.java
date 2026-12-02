package br.ueg.trindade.agendaservicos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.ueg.trindade.agendaservicos.model.Servico;

public interface ServicoRepository extends JpaRepository<Servico, Long> {

    @Query("""
            SELECT CASE WHEN COUNT(i) > 0 THEN true ELSE false END
            FROM ItemAgendamento i
            WHERE i.servico.id = :servicoId
            """)
    boolean possuiAgendamentos(@Param("servicoId") Long servicoId);
}