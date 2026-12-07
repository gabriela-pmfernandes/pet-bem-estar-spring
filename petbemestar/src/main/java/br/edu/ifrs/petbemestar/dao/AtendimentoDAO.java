package br.edu.ifrs.petbemestar.dao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import br.edu.ifrs.petbemestar.dominio.Atendimento;

public interface AtendimentoDAO {
	void salvar(Atendimento atendimento);
	void atualizar(Atendimento atendimento);
	Atendimento buscarPorId(Long id);
	List<Atendimento> listarTodos();
	List<Atendimento> listarPorAnimal(Long animalId);
	boolean existeHorarioOcupado(LocalDateTime dataHora);
	BigDecimal calcularFaturamentoPeriodo(int ano, int mes);
	List<Atendimento> listarPorPeriodo(LocalDateTime inicio, LocalDateTime fim);
	boolean existeHorarioOcupadoParaOutro(LocalDateTime dataHora, Long idIgnorado);

}
