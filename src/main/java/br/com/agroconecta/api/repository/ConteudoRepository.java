package br.com.agroconecta.api.repository;
import br.com.agroconecta.api.model.Conteudo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConteudoRepository extends JpaRepository<Conteudo, Long> {
    boolean existsByCategoria_Id(Long categoriaId);
}
