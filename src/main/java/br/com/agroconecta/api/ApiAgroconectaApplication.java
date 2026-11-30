package br.com.agroconecta.api;
import br.com.agroconecta.api.model.Categoria;
import br.com.agroconecta.api.repository.CategoriaRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ApiAgroconectaApplication {
	public static void main(String[] args) {
		SpringApplication.run(ApiAgroconectaApplication.class, args);
	}

	@Bean
	CommandLineRunner inicializarCategorias(CategoriaRepository categoriaRepository) {
		return args -> {
			if (categoriaRepository.count() == 0) {
				List<Categoria> categorias = List.of(
						"Plantio e cultivo",
						"Pecuária",
						"Irrigação",
						"Solo e fertilização",
						"Sustentabilidade"
				).stream().map(nome -> {
					Categoria categoria = new Categoria();
					categoria.setNome(nome);
					return categoria;
				}).toList();
				categoriaRepository.saveAll(categorias);
			}
		};
	}
}
