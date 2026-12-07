package br.edu.ifrs.petbemestar.servico;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;

import br.edu.ifrs.petbemestar.dao.AnimalDAO;
import br.edu.ifrs.petbemestar.dao.AtendimentoDAO;
import br.edu.ifrs.petbemestar.dominio.Animal;
import br.edu.ifrs.petbemestar.dominio.Atendimento;
import br.edu.ifrs.petbemestar.dominio.SituacaoAtendimento;
import br.edu.ifrs.petbemestar.dominio.TipoServico;

@Service
public class AtendimentoService {
	private final AtendimentoDAO dao;
	private final AnimalDAO animalDao;
	
	public AtendimentoService(AtendimentoDAO dao, AnimalDAO animalDao) {
		this.dao = dao;
		this.animalDao = animalDao;
	}
	
	public void agendar(Atendimento atendimento) {//todo agendamento novo recebe SituacaoAtendimento.MARCADO antes de ir para o banco
		if(atendimento.getAnimal() == null || atendimento.getAnimal().getId()==null) {
			throw new RegraDeNegocioException("Selecione um animal valido");
		}
		
		Animal animal = animalDao.buscarPorId(atendimento.getAnimal().getId());
		
		if(animal == null) {
			throw new RegraDeNegocioException("Animal nao encontrado");
		}
		atendimento.setAnimal(animal);
		
		validarDiasConsulta(atendimento);
		
		if(dao.existeHorarioOcupado(atendimento.getDataHora())) {
			throw new RegraDeNegocioException("Já existe um atendimento marcado para este dia e horario");
		}
		atendimento.setSituacao(SituacaoAtendimento.MARCADO);
		dao.salvar(atendimento);
	}
	
	private void validarDiasConsulta(Atendimento atendimento) {
		if(atendimento.getTipoServico()==TipoServico.CONSULTA) {
			DayOfWeek diaDaSemana = atendimento.getDataHora().getDayOfWeek();
			boolean diaValido = diaDaSemana == DayOfWeek.TUESDAY || diaDaSemana == DayOfWeek.THURSDAY || diaDaSemana == DayOfWeek.SATURDAY;
			
			if(!diaValido) {
				throw new RegraDeNegocioException("Consultas com a Dra.Fernanda só podem ser marcadas às terças, quintas ou sábados");
			}
		}
	}
	
	public void alterarSituacao(Long id, SituacaoAtendimento novaSituacao) {
		Atendimento atendimento = dao.buscarPorId(id);
		if(atendimento == null) {
			throw new RegraDeNegocioException("Atendiemtno nao encontrado");
		}
		atendimento.setSituacao(novaSituacao);
		dao.atualizar(atendimento);
	}
	
	public List<Atendimento> listarTodos(){
		return dao.listarTodos();
	}
	
	public List<Atendimento> listarPorAnimal(Long animalId){
		return dao.listarPorAnimal(animalId);
	}
	public List<Atendimento> listarAtendimentosDeHoje(){
		LocalDate hoje = LocalDate.now();
		LocalDateTime inicioDoDia = hoje.atStartOfDay();
		LocalDateTime fimDoDia = hoje.atTime(LocalTime.MAX);
		return dao.listarPorPeriodo(inicioDoDia, fimDoDia);
	}
	
	public BigDecimal calcularFaturamentoDoMes(int ano, int mes) {
		return dao.calcularFaturamentoPeriodo(ano, mes);
		
	}
	public long contarPendentes(List<Atendimento> atendimentos) {
		return atendimentos.stream().filter(a->a.getSituacao() == SituacaoAtendimento.MARCADO).count();
	}
	
	public Atendimento buscarPorId(Long id) {
		return dao.buscarPorId(id);
	}
	
	public void atualizar(Atendimento atendimento) {
		if(atendimento.getAnimal() == null || atendimento.getAnimal().getId()==null) {
			throw new RegraDeNegocioException("Selecione um animal válido");
			
		}
		Animal animal = animalDao.buscarPorId(atendimento.getAnimal().getId());
		if(animal == null) {
			throw new RegraDeNegocioException("Animal nao encontrado");
		}
		atendimento.setAnimal(animal);
		
		validarDiasConsulta(atendimento);
		
		if(dao.existeHorarioOcupadoParaOutro(atendimento.getDataHora(), atendimento.getId())) {
			throw new RegraDeNegocioException("Já existe outro atendimento marcado para este dia e horário");
		}
		dao.atualizar(atendimento);
	}

}
