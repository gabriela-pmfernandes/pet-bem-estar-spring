package br.edu.ifrs.petbemestar.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import br.edu.ifrs.petbemestar.dominio.Atendimento;
import br.edu.ifrs.petbemestar.dominio.SituacaoAtendimento;
import br.edu.ifrs.petbemestar.dominio.TipoServico;
import br.edu.ifrs.petbemestar.servico.AnimalService;
import br.edu.ifrs.petbemestar.servico.AtendimentoService;
import br.edu.ifrs.petbemestar.servico.RegraDeNegocioException;
import jakarta.validation.Valid;

@Controller
public class AtendimentoPaginaController {
	private final AtendimentoService service;
	private final AnimalService animalService;
	
	public AtendimentoPaginaController(AtendimentoService service, AnimalService animalService) {
		this.service = service;
		this.animalService = animalService;
	}
	
	@GetMapping("/paginas/atendimentos")
	public String listar(@RequestParam(required = false) Integer mes, @RequestParam(required = false) Integer ano, @RequestParam(defaultValue = "false") boolean hoje, Model model) {
		LocalDate agora = LocalDate.now();
		int mesSelecionado = (mes != null) ? mes : agora.getMonthValue();
		int anoSelecionado = (ano != null) ? ano : agora.getYear();
		
		List<Atendimento> atendimentos = hoje ? service.listarAtendimentosDeHoje() : service.listarTodos();
		
		BigDecimal faturamentoMes = service.calcularFaturamentoDoMes(anoSelecionado, mesSelecionado);
		long totalPendentes = service.contarPendentes(atendimentos);
		
		model.addAttribute("atendimentos", atendimentos);
		model.addAttribute("faturamentoMes", faturamentoMes);
		model.addAttribute("mesSelecionado", mesSelecionado);
		model.addAttribute("anoSelecionado", anoSelecionado);
		model.addAttribute("apenasHoje", hoje);
		model.addAttribute("totalAtendimentos", atendimentos.size());
		model.addAttribute("totalPendentes", totalPendentes);
		
		return "atendimentos/lista";
	}
	
	@GetMapping("/paginas/atendimentos/nova")
	public String formulario(Model model) {
		model.addAttribute("atendimento", new Atendimento());
		model.addAttribute("animais", animalService.listarTodos());
		model.addAttribute("tiposServico", TipoServico.values());
		return "atendimentos/formulario";
	}
	@PostMapping("/paginas/atendimentos/nova")
	public String cadastrar(@Valid @ModelAttribute Atendimento atendimento, BindingResult resultado, Model model) {
		if(resultado.hasErrors()) {
			model.addAttribute("animais", animalService.listarTodos());
			model.addAttribute("tiposServico", TipoServico.values());
			return "atendimentos/formulario";
		}
		try {
			service.agendar(atendimento);
			return "redirect:/paginas/atendimentos";
		}catch(RegraDeNegocioException e){
			model.addAttribute("erro", e.getMessage());
			model.addAttribute("animais", animalService.listarTodos());
			model.addAttribute("tiposServico", TipoServico.values());
			return "atendimentos/formulario";
		}
	}
	
	@PostMapping("/paginas/atendimentos/{id}/situacao")
	public String alterarSituacao(@PathVariable Long id, @RequestParam SituacaoAtendimento situacao) {
		service.alterarSituacao(id, situacao);
		return "redirect:/paginas/atendimentos";
	}
	
	@GetMapping("/paginas/atendimentos/{id}/editar")
	public String edicao(@PathVariable Long id, Model model) {
		model.addAttribute("atendimento", service.buscarPorId(id));
		model.addAttribute("animais", animalService.listarTodos());
		model.addAttribute("tiposServico", TipoServico.values());
		model.addAttribute("situacoes", SituacaoAtendimento.values());
		return "atendimentos/edicao";
	}
	
	@PostMapping("/paginas/atendimentos/editar")
	public String atualizar(@Valid @ModelAttribute Atendimento atendimento, BindingResult resultado, Model model) {
		if(resultado.hasErrors()) {
			model.addAttribute("animais", animalService.listarTodos());
			model.addAttribute("tiposServico", TipoServico.values());
			model.addAttribute("situacoes", SituacaoAtendimento.values());
			return "atendimentos/edicao";
		}
		try {
			service.atualizar(atendimento);
			return "redirect:/paginas/atendimentos";
		}catch(RegraDeNegocioException e) {
			model.addAttribute("erro", e.getMessage());
			model.addAttribute("animais", animalService.listarTodos());
			model.addAttribute("tiposServico", TipoServico.values());
			model.addAttribute("situacoes", SituacaoAtendimento.values());
			return"atendimentos/edicao";
		}
	}
	
}
