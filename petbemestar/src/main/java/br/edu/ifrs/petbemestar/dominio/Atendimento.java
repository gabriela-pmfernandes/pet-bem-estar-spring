package br.edu.ifrs.petbemestar.dominio;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

@Entity
public class Atendimento {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@NotNull(message = "O animal é obrigatório")
	@ManyToOne
	private Animal animal;
	
	@NotNull
	@Enumerated(EnumType.STRING)
	private TipoServico tipoServico;
	
	@NotNull(message = "A data e hora são obrigatórias")
	@DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
	private LocalDateTime dataHora;
	
	@NotNull(message = "O valor é obrigatório")
	@DecimalMin(value = "0.01", message = "O valor deve ser maior que zero")
	private BigDecimal valor;
	
	@Enumerated(EnumType.STRING)
	private SituacaoAtendimento situacao = SituacaoAtendimento.MARCADO;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Animal getAnimal() {
		return animal;
	}

	public void setAnimal(Animal animal) {
		this.animal = animal;
	}

	public TipoServico getTipoServico() {
		return tipoServico;
	}

	public void setTipoServico(TipoServico tipoServico) {
		this.tipoServico = tipoServico;
	}

	public LocalDateTime getDataHora() {
		return dataHora;
	}

	public void setDataHora(LocalDateTime dataHora) {
		this.dataHora = dataHora;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public void setValor(BigDecimal valor) {
		this.valor = valor;
	}

	public SituacaoAtendimento getSituacao() {
		return situacao;
	}

	public void setSituacao(SituacaoAtendimento situacao) {
		this.situacao = situacao;
	}
	
	
	
	

}
