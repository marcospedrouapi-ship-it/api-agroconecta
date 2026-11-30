package br.com.agroconecta.api.controller;

import br.com.agroconecta.api.model.Categoria;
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
@RequestMapping("/api/categorias")
public class CategoriaController {
    private final CategoriaRepository categoriaRepository;
    private final ConteudoRepository conteudoRepository;
    
    public CategoriaController(CategoriaRepository categoriaRepository, ConteudoRepository conteudoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.conteudoRepository = conteudoRepository;
    }
    
    @GetMapping
    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }
    
    @PostMapping
    public Categoria criar(@RequestBody Categoria categoria) {
        String nome = validarNome(categoria);
        validarNomeUnico(nome, null);
        categoria.setNome(nome);
        categoria.setId(null);
        return categoriaRepository.save(categoria);
    }

    @PutMapping("/{id}")
    public Categoria atualizar(@PathVariable Long id, @RequestBody Categoria categoriaAtualizada) {
        Categoria categoria = buscarPorId(id);
        String nome = validarNome(categoriaAtualizada);
        validarNomeUnico(nome, id);
        categoria.setNome(nome);
        return categoriaRepository.save(categoria);
    }

    @DeleteMapping("/{id}")
    public void deletar(@PathVariable Long id) {
        Categoria categoria = buscarPorId(id);
        if (conteudoRepository.existsByCategoria_Id(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Não é possível excluir uma categoria que está vinculada a publicações."
            );
        }
        categoriaRepository.delete(categoria);
    }

    private Categoria buscarPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada."));
    }

    private String validarNome(Categoria categoria) {
        if (categoria == null || categoria.getNome() == null || categoria.getNome().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O nome da categoria é obrigatório.");
        }
        return categoria.getNome().trim();
    }

    private void validarNomeUnico(String nome, Long idAtual) {
        boolean nomeEmUso = idAtual == null
                ? categoriaRepository.existsByNomeIgnoreCase(nome)
                : categoriaRepository.existsByNomeIgnoreCaseAndIdNot(nome, idAtual);
        if (nomeEmUso) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma categoria com esse nome.");
        }
    }
}
