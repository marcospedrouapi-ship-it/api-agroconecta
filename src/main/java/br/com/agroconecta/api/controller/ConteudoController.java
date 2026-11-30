package br.com.agroconecta.api.controller;

import br.com.agroconecta.api.model.Categoria;
import br.com.agroconecta.api.model.Conteudo;
import br.com.agroconecta.api.repository.CategoriaRepository;
import br.com.agroconecta.api.repository.ConteudoRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/conteudos")
public class ConteudoController {
    private final ConteudoRepository conteudoRepository;
    private final CategoriaRepository categoriaRepository;
    
    public ConteudoController(ConteudoRepository conteudoRepository, CategoriaRepository categoriaRepository) {
        this.conteudoRepository = conteudoRepository;
        this.categoriaRepository = categoriaRepository;
    }
    
    @GetMapping
    public List<Conteudo> listar() {
        return conteudoRepository.findAll();
    }
    
    @GetMapping("/{id}")
    public Conteudo buscarPorId(@PathVariable Long id) {
        return buscarConteudo(id);
    }
    
    @PostMapping
    public Conteudo criar(@RequestBody Conteudo conteudo) {
        validarConteudo(conteudo);
        conteudo.setCategoria(buscarCategoria(conteudo));
        return conteudoRepository.save(conteudo);
    }
    
    @PutMapping("/{id}")
    public Conteudo atualizar(@PathVariable Long id, @RequestBody Conteudo conteudoAtualizado) {
        validarConteudo(conteudoAtualizado);
        Conteudo conteudo = buscarConteudo(id);
        conteudo.setTitulo(conteudoAtualizado.getTitulo().trim());
        conteudo.setDescricao(conteudoAtualizado.getDescricao().trim());
        conteudo.setCategoria(buscarCategoria(conteudoAtualizado));
        return conteudoRepository.save(conteudo);
    }
    
    @DeleteMapping("/{id}")
    public void deletar(@PathVariable Long id) {
        conteudoRepository.delete(buscarConteudo(id));
    }

    private Conteudo buscarConteudo(Long id) {
        return conteudoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Publicação não encontrada."));
    }

    private Categoria buscarCategoria(Conteudo conteudo) {
        if (conteudo.getCategoria() == null || conteudo.getCategoria().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione uma categoria para a publicação.");
        }
        return categoriaRepository.findById(conteudo.getCategoria().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "A categoria selecionada não existe."));
    }

    private void validarConteudo(Conteudo conteudo) {
        if (conteudo == null || conteudo.getTitulo() == null || conteudo.getTitulo().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O título da publicação é obrigatório.");
        }
        if (conteudo.getDescricao() == null || conteudo.getDescricao().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A descrição da publicação é obrigatória.");
        }
    }
}
