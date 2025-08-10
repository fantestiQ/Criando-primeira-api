package br.com.alura.screenmatch.principal;

import br.com.alura.screenmatch.model.*;
import br.com.alura.screenmatch.repository.SerieRepository;
import br.com.alura.screenmatch.service.ConsumoApi;
import br.com.alura.screenmatch.service.ConverteDados;

import java.util.*;
import java.util.stream.Collectors;

public class Principal {

    private Scanner leitura = new Scanner(System.in);
    private ConsumoApi consumo = new ConsumoApi();
    private ConverteDados conversor = new ConverteDados();
    private final String ENDERECO = "https://www.omdbapi.com/?t=";
    private final String API_KEY = "&apikey=6585022c";
    private  List<DadosSerie> dadosSeries = new ArrayList<>();
    private  List<Serie> series = new ArrayList<>();

    private SerieRepository repositorio;

    private Optional<Serie> serieBusca;

    public Principal(SerieRepository repositorio) {
        this.repositorio = repositorio;
    }

    public void exibeMenu() {
        var opcao = -1;
        while (opcao!= 0 ){
        var menu = """
                1 - Buscar séries
                2 - Buscar episódios
                3- Listar séries buscadas
                4- Listar Série por Titulo
                5- Buscar Séries por ator
                6- Top 5 Séries
                7- Buscar séries por categoria
                8- Buscar série por numero
                9- Buscar Episódio por trecho
                10- top 5 Episódios por série
                11- Buscar Episódios por data
                
                0 - Sair
                """;

        System.out.println(menu);
         opcao = leitura.nextInt();
        leitura.nextLine();

        switch (opcao) {
            case 1:
                buscarSerieWeb();
                break;
            case 2:
                buscarEpisodioPorSerie();
                break;
            case 3:
                listarSeriesBuscadas();
                break;
            case  4:
                buscarSeriePorNome();
                break;
            case  5:
                buscarSeriePorAtor();
                break;
            case 6:
                buscarTop5Series();
                break;
            case  7:
                buscarSeriesPorCategoria();
                break;
            case 8:
                buscarSeriePorTemporada();
                break;
            case 9:
                buscarEpisodioPorTrecho();
                break;
            case 10:
                topEpisodioPorSerie();
                break;
            case  11:
                buscarEpisodioPorData();
                break;

            case 0:
                System.out.println("Saindo...");
                break;
            default:
                System.out.println("Opção inválida");
        }
        }
    }



    private void buscarSeriePorTemporada() {
        System.out.println("Qual número de temporadas para busca? ");
        var numTemporadas = leitura.nextInt();

        System.out.println("Avaliações a partir de que valor? ");
        var avaliacao = leitura.nextDouble();
        List<Serie> seriesEncontradas = repositorio.seriePorTemporadaEAvaliacao(numTemporadas, avaliacao);

        System.out.println("Número de temporadas: "+ numTemporadas+" avaliação: "+ avaliacao);
        seriesEncontradas.forEach(s-> System.out.println(s.getTitulo() + " Avaliação: " + s.getAvaliacao()));
    }

    private void buscarSeriesPorCategoria() {
        System.out.println("Deseja buscar séries de qual categoria/gênero? ");
        var nomeCategoria = leitura.nextLine();
        Categoria categoria = Categoria.fromPortugues(nomeCategoria);
        List <Serie> seriesPorCategoria = repositorio.findByGenero(categoria);
        System.out.println("Séries da categoria "+ nomeCategoria);
        seriesPorCategoria.forEach(System.out::println);
    }


    private void buscarSerieWeb() {
        DadosSerie dados = getDadosSerie();
        //dadosSeries.add(dados);
        Serie serie = new Serie(dados);
        repositorio.save(serie);
        System.out.println(dados);
    }

    private DadosSerie getDadosSerie() {
        System.out.println("Digite o nome da série para busca");
        var nomeSerie = leitura.nextLine();
        var json = consumo.obterDados(ENDERECO + nomeSerie.replace(" ", "+") + API_KEY);
        DadosSerie dados = conversor.obterDados(json, DadosSerie.class);
        return dados;
    }

    private void buscarEpisodioPorSerie(){
        listarSeriesBuscadas();
        System.out.println("Escolha uma série pelo nome: ");
        var nomeSerie = leitura.nextLine();


        Optional<Serie> serie = repositorio.findByTituloContainingIgnoreCase(nomeSerie);


        if (serie.isPresent()){

            var serieEncontrada = serie.get();
            List<DadosTemporada> temporadas = new ArrayList<>();
            for (int i = 1; i <= serieEncontrada.getTotalTemporadas(); i++) {
                var json = consumo.obterDados(ENDERECO + serieEncontrada.getTitulo().replace(" ", "+") + "&season=" + i + API_KEY);
                DadosTemporada dadosTemporada = conversor.obterDados(json, DadosTemporada.class);
                temporadas.add(dadosTemporada);
            }
            temporadas.forEach(System.out::println);

           List<Episodio> episodios = temporadas.stream()
                    .flatMap(d -> d.episodios().stream()
                            .map(e-> new Episodio(d.numero(), e)))
                    .collect(Collectors.toList());

            serieEncontrada.setEpisodios(episodios);
            repositorio.save(serieEncontrada);
        }else System.out.println("Série não encontrada");
    }

    private void listarSeriesBuscadas(){
        series = repositorio.findAll();
        series.stream()
                .sorted(Comparator.comparing(Serie::getGenero))
                .forEach(System.out::println);
    }
    private void buscarSeriePorNome() {
        System.out.println("Escolha uma série pelo nome: ");
        var nomeSerie = leitura.nextLine();
         serieBusca = repositorio.findByTituloContainingIgnoreCase(nomeSerie);

        if (serieBusca.isPresent()){
            System.out.println("Dados da série: "  + serieBusca.get());
        }else System.out.println("Série não encontrada");
    }

    private void buscarSeriePorAtor(){
        System.out.println("Qual nome para busca? ");
        var nomeAtor = leitura.nextLine();

        System.out.println("Avaliações a partir de que valor? ");
        var avaliacao = leitura.nextDouble();
        List<Serie> seriesEncontradas = repositorio.findByAtoresContainingIgnoreCaseAndAvaliacaoGreaterThanEqual(nomeAtor, avaliacao);

        System.out.println("Série em que "+ nomeAtor+" trabalhou: ");
        seriesEncontradas.forEach(s-> System.out.println(s.getTitulo() + " Avaliação: " + s.getAvaliacao()));
    }

    private void buscarTop5Series(){
        List<Serie> seriesTop = repositorio.findTop5ByOrderByAvaliacaoDesc();

        seriesTop.forEach(s -> System.out.println(s.getTitulo() + " Avaliação: " + s.getAvaliacao()) );

    }
    private void buscarEpisodioPorTrecho() {
        System.out.println("Qual nome do episodio para busca? ");
        var trechoEpisodio = leitura.nextLine();
        List<Episodio> episodiosEncontrados = repositorio.episodiosPorTrecho(trechoEpisodio);
        episodiosEncontrados.forEach(e ->
                System.out.printf("Série: %s Temporada %s - Episódio %s - %s\n",
                        e.getSerie().getTitulo(), e.getTemporada(),
                        e.getNumeroEpisodio(), e.getTitulo()));
    }
    private void topEpisodioPorSerie() {
        buscarSeriePorNome();
        if (serieBusca.isPresent()){
            Serie serie = serieBusca.get();
            List<Episodio> topEpisodio = repositorio.topEpisodiosPorSerie(serie);
            topEpisodio.forEach(e ->
                    System.out.printf("Série: %s Temporada %s - Episódio %s - %s\n",
                            e.getSerie().getTitulo(), e.getTemporada(),
                            e.getNumeroEpisodio(), e.getTitulo(), e.getAvaliacao()));

        }
    }
    private void buscarEpisodioPorData() {
    buscarSeriePorNome();
    if (serieBusca.isPresent()){
        Serie serie = serieBusca.get();
        System.out.println("Digite o ano limite de lançamento: ");
        var anoLancamento = leitura.nextInt();
        leitura.nextLine();

        List<Episodio> episodiosAno  = repositorio.episodiosPorSerieEAno(serie, anoLancamento);
        episodiosAno.forEach(System.out::println);
    }
    }


}