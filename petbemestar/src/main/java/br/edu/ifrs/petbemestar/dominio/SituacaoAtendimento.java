package br.edu.ifrs.petbemestar.dominio;

public enum SituacaoAtendimento {
	MARCADO("Marcado"),
	REALIZADO("Realizado"),
	DESMARCADO("Desmarcado"),
	FALTOU("Faltou");
	
	private final String nome;
	
	SituacaoAtendimento(String nome){
		this.nome = nome;
	}
	
	public String getNome() {
		return nome;
	}

}
