package br.edu.ifrs.petbemestar.dao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifrs.petbemestar.dominio.Atendimento;
import br.edu.ifrs.petbemestar.dominio.SituacaoAtendimento;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
@Transactional
public class AtendimentoDAOJPA implements AtendimentoDAO{
	@PersistenceContext
	private EntityManager em;

	@Override
	public void salvar(Atendimento atendimento) {
		em.persist(atendimento);
	}

	@Override
	public void atualizar(Atendimento atendimento) {
		em.merge(atendimento);
		
	}

	@Override
	public Atendimento buscarPorId(Long id) {
		return em.find(Atendimento.class, id);
	}

	@Override
	public List<Atendimento> listarTodos() {
		return em.createQuery("SELECT a FROM Atendimento a ORDER BY a.dataHora DESC", Atendimento.class).getResultList();
	}

	@Override
	public List<Atendimento> listarPorAnimal(Long animalId) {
		return em.createQuery("SELECT a  FROM Atendimento a WHERE a.animal.id = :animalId ORDER BY a.dataHora DESC", Atendimento.class).setParameter("animalId", animalId).getResultList();
	}

	@Override
	public boolean existeHorarioOcupado(LocalDateTime dataHora) {//verifica se já existe algum atendimento naquela exata dataHora, que nao seja DESMARCADO
		Long quantidade = em.createQuery("SELECT  COUNT(a) FROM Atendimento a WHERE a.dataHora = :dataHora AND a.situacao <> :desmarcado", Long.class).setParameter("dataHora", dataHora).setParameter("desmarcado", SituacaoAtendimento.DESMARCADO).getSingleResult();
		return quantidade > 0;
	}

	@Override
	public BigDecimal calcularFaturamentoPeriodo(int ano, int mes) {//soma os valore apenas dos atendiemtnos com situacao REALIZADO dentro do mes e ano escolhidos
		BigDecimal total = em.createQuery("SELECT SUM(a.valor) FROM Atendimento a WHERE YEAR(a.dataHora) = :ano AND MONTH(a.dataHora) = :mes AND a.situacao = :realizado", BigDecimal.class).setParameter("ano", ano).setParameter("mes", mes).setParameter("realizado", SituacaoAtendimento.REALIZADO).getSingleResult();
		return total != null ? total : BigDecimal.ZERO;
	}

	@Override
	public List<Atendimento> listarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
		return em.createQuery("SELECT a FROM Atendimento a WHERE a.dataHora >= :inicio AND a.dataHora <= :fim ORDER BY a.dataHora ASC", Atendimento.class).setParameter("inicio", inicio).setParameter("fim", fim).getResultList();
	}
	
	@Override
	public boolean existeHorarioOcupadoParaOutro(LocalDateTime dataHora, Long idIgnorado) {
		Long quantidade = em.createQuery("SELECT COUNT(a) FROM Atendimento a WHERE a.dataHora = :dataHora AND  a.situacao <> :desmarcado AND a.id <> :idIgnorado", Long.class).setParameter("dataHora", dataHora).setParameter("desmarcado", SituacaoAtendimento.DESMARCADO).setParameter("idIgnorado", idIgnorado).getSingleResult();
		return quantidade > 0;
	}
	
	

}
