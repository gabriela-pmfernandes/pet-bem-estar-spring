package br.edu.ifrs.petbemestar.dominio;

public enum TipoServico {
	BANHO("Banho"),
	TOSA("Tosa"),
	BANHO_TOSA("Banho e Tosa"),
	CONSULTA("Consulta");
	
	private final String nome;
	
	TipoServico(String nome){
		this.nome = nome;
	}
	
	public String getNome() {
		return nome;
	}

}
