package br.com.alura.screenmatch.repository;

import br.com.alura.screenmatch.model.Categoria;
import br.com.alura.screenmatch.model.Episodio;
import br.com.alura.screenmatch.model.Serie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SerieRepository extends JpaRepository<Serie, Long> {

   Optional<Serie> findByTituloContainingIgnoreCase(String nomeSerie);

    List<Serie> findByAtoresContainingIgnoreCaseAndAvaliacaoGreaterThanEqual(String nomeAtor, Double avaliacao);

    List <Serie> findTop5ByOrderByAvaliacaoDesc();

    List <Serie> findByGenero(Categoria categoria);

    @Query("Select s from Serie s WHERE s.totalTemporadas <= :numTemporadas AND s.avaliacao >= :avaliacao ")
    List<Serie> seriePorTemporadaEAvaliacao(int numTemporadas, double avaliacao);

    List<Serie> findByTotalTemporadasLessThanEqualAndAvaliacaoGreaterThanEqual(int numTemporadas, double avaliacao);

    @Query("SELECT e FROM Serie s JOIN s.episodios e WHERE e.titulo ILIKE  %:trechoEpisodio ")
    List<Episodio> episodiosPorTrecho(String trechoEpisodio);

    @Query("SELECT e FROM Serie s JOIN s.episodios e WHERE s = :serie ORDER BY e.avaliacao DESC LIMIT 5")
    List<Episodio> topEpisodiosPorSerie(Serie serie);

    @Query("SELECT e FROM Serie s JOIN s.episodios e WHERE s = :serie AND YEAR(e.dataLancamento) >= :anoLancamento  ")
    List<Episodio> episodiosPorSerieEAno(Serie serie, int anoLancamento);


    List<Serie> findTop5ByOrderByEpisodiosDataLancamentoDesc();


 @Query("SELECT e FROM Serie s JOIN s.episodios e WHERE s.id = :id AND e.temporada = :numero")
    List<Episodio> obterEpisiodioPorTemporada(Long id , Long numero);

// Exemplo de buscando o top 5 lancamento usando querie
// @Query("SELECT s FROM Serie s " +
//         "JOIN s.episodios e " +
//         "GROUP BY s " +
//         "ORDER BY MAX(e.dataLancamento) DESC LIMIT 5")
// List<Serie> encontrarEpisodiosMaisRecentes();

}
