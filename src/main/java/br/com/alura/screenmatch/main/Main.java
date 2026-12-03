package br.com.alura.screenmatch.main;

import br.com.alura.screenmatch.model.*;
import br.com.alura.screenmatch.repository.SerieRepository;
import br.com.alura.screenmatch.service.Api;
import br.com.alura.screenmatch.service.ConverterDados;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

public class Main {
    private final String ENDERECO = "https://www.omdbapi.com/?t=";
    private final ConverterDados conversor = new ConverterDados();
    private final Scanner scanner = new Scanner(System.in);
    private final String API_KEY = "&apikey=6585022c";
    private final Api api = new Api();
    private SerieRepository repository;
    private List<Serie> series = new ArrayList<>();
    private Optional<Serie> getSerie;

    public Main(SerieRepository repository) {
        this.repository = repository;
    }

    public void showMenu() {
        var opcao = -1;
        while (opcao != 0) {
            var menu = """
                    1 - Buscar séries
                    2 - Buscar episódios
                    3 - Listar séries buscadas
                    4 - Buscar série por título
                    5 - Buscar série por ator
                    6 - Top 5 séries
                    7 - Buscar séries por categoria
                    8 - Filtrar séries
                    9 - Buscar episódio por trecho
                    10 - Buscar episódios mais bem avaliados
                    11 - Buscar episódios por data de lançamento
                    0 - Sair
                    """;

            System.out.println("\n" + menu);
            opcao = scanner.nextInt();
            scanner.nextLine();

            switch (opcao) {
                case 1:
                    getSerie();
                    break;
                case 2:
                    getEpisodioPorSerie();
                    break;
                case 3:
                    getSeries();
                    break;
                case 4:
                    getSerieByName();
                    break;
                case 5:
                    getSerieByActors();
                    break;
                case 6:
                    getSerieByBestAvaliacao();
                    break;
                case 7:
                    getSerieByCategoria();
                    break;
                case 8:
                    filtrarSeriesPorTemporadaEAvaliacao();
                    break;
                case 9:
                    getEpisodioPorTrecho();
                    break;
                case 10:
                    getTopEpisodiosPorSerie();
                    break;
                case 11:
                    getEpisodiosPorData();
                    break;
                case 0:
                    System.out.println("Saindo...");
                    break;
                default:
                    System.out.println("Opção inválida");
            }
        }
    }

    private void getSerie() {
        Dados dados = getDadosSerie();
        Serie serie = new Serie(dados);
        repository.save(serie);
        System.out.println("\nSérie " + serie.getTitulo() + ": ");
        System.out.println(serie);
    }

    private Dados getDadosSerie() {
        System.out.println("Digite o nome da série para busca");
        String getEncode = scanner.nextLine();
        String encoded = URLEncoder.encode(getEncode, StandardCharsets.UTF_8);
        var json = api.getApi(ENDERECO + encoded + API_KEY);
        return conversor.obterDados(json, Dados.class);
    }

    private void getEpisodioPorSerie() {
        getSeries();
        System.out.println("Escolha uma série pelo nome: ");
        var nomeSerie = scanner.nextLine();

        Optional<Serie> serie =  repository.findByTituloContainingIgnoreCase(nomeSerie);

        if(serie.isPresent()){
            var serieEncontrada = serie.get();
            List<SeasonDetail> temporadas = new ArrayList<>();

            for (int i = 1; i <= serieEncontrada.getTotal_temporadas(); i++) {
                String encoded = URLEncoder.encode(serieEncontrada.getTitulo(), StandardCharsets.UTF_8);
                var json = api.getApi(ENDERECO + encoded + "&season=" + i + API_KEY);
                SeasonDetail dadosTemporada = conversor.obterDados(json, SeasonDetail.class);
                temporadas.add(dadosTemporada);
            }
            temporadas.forEach(System.out::println);

            List<Episode> episodios = temporadas.stream()
                    .flatMap(d -> d.episodios().stream()
                            .map(e -> new Episode(d.temporada(), e)))
                    .collect(Collectors.toList());

            serieEncontrada.setEpisodios(episodios);
            repository.save(serieEncontrada);
        }else{
            System.out.println("Série não encontrada.");
        }
    }

    private void getSeries() {
        System.out.println("\nSéries buscadas nessa sessão: ");
        series = repository.findAll();
        series.stream()
                .sorted(Comparator.comparing(Serie::getCategorias))
                .forEach(System.out::println);
    }

    private void getSerieByName() {
        System.out.println("Escolha uma série pelo nome: ");
        var nomeSerie = scanner.nextLine();
        getSerie = repository.findByTituloContainingIgnoreCase(nomeSerie);

        if(getSerie.isPresent()){
            System.out.println("Dados da série: " + getSerie.get());
        } else {
            System.out.println("Série não encontrada.");
        }
    }

    private void getSerieByActors() {
        System.out.println("Qual o nome para busca?");
        var nomeAtor = scanner.nextLine();
        System.out.println("Avaliações à partir de qual valor?");
        var avaliacao = scanner.nextDouble();
        List<Serie> seriesEncontradas = repository.findByAtoresContainingIgnoreCaseAndAvaliacaoGreaterThanEqual(nomeAtor, avaliacao);
        if(!seriesEncontradas.isEmpty()){
            System.out.println("Séries em que " + nomeAtor + " trabalhou com avaliação maior ou igual à " + avaliacao + ":");
            seriesEncontradas.forEach(s -> System.out.println(s.getTitulo() + ", availiação: " + s.getAvaliacao()));
        } else {
            System.out.println("Nenhuma série encontrada de " + nomeAtor + " com avaliação maior ou igual a " + avaliacao + ".");
        }
    }

    private void getSerieByBestAvaliacao(){
        List<Serie> serieTopFive = repository.findTop5ByOrderByAvaliacaoDesc();
        System.out.println("As 5 melhores séries buscadas por você são: ");
        serieTopFive.forEach(s -> System.out.println(s.getTitulo() + ", availiação: " + s.getAvaliacao()));
    }

    private void getSerieByCategoria(){
        System.out.println("Deseja buscar séries por qual categoria/gênero?");
        var nomeCategoria = scanner.nextLine();
        Categoria categoria = Categoria.fromStringPtBt(nomeCategoria);
        List<Serie> serieByCategoria = repository.findByCategorias(categoria);
        System.out.println("Séries da categoria " + categoria);
        serieByCategoria.forEach(System.out::println);
    }

    private void filtrarSeriesPorTemporadaEAvaliacao(){
        System.out.println("Filtrar séries até quantas temporadas? ");
        var totalTemporadas = scanner.nextInt();
        scanner.nextLine();
        System.out.println("Com avaliação a partir de que valor? ");
        var avaliacao = scanner.nextDouble();
        scanner.nextLine();
        List<Serie> filtroSeries = repository.seriesPorTemporadaEAvaliacao(totalTemporadas, avaliacao);
        System.out.println("*** Séries filtradas ***");
        filtroSeries.forEach(s ->
                System.out.println(s.getTitulo() + "  - avaliação: " + s.getAvaliacao()));
    }

    private void getEpisodioPorTrecho() {
        System.out.println("Qual o nome do episódio para busca?");
        var trechoEp = scanner.nextLine();
        List<Episode> episodiosEncontrados = repository.episodiosPorTrecho(trechoEp);
        episodiosEncontrados.forEach(e -> System.out.printf(
                "Série: %s, Temporada %s, Episódio %s - %s\n",
                e.getSerie().getTitulo(),
                e.getTemporada(),
                e.getNumeroEp(),
                e.getTitulo()));
    }

    private void getTopEpisodiosPorSerie(){
        getSerieByName();
        if(getSerie.isPresent()){
            Serie serie = getSerie.get();
            List<Episode> topEpisodios = repository.topEpisodiosPorSerie(serie);
            topEpisodios.forEach(e -> System.out.printf(
                    "Série: %s, Temporada %s, Episódio %s - %s, Avaliaçao: %s\n",
                    e.getSerie().getTitulo(),
                    e.getTemporada(),
                    e.getNumeroEp(),
                    e.getTitulo(),
                    e.getAvaliacao()));
        }
    }

    private void getEpisodiosPorData(){
        getSerieByName();
        if(getSerie.isPresent()){
            Serie serie = getSerie.get();
            System.out.println("Digite o ano limite da lançamento: ");
            var anoLancamento = scanner.nextInt();
            scanner.nextLine();

            List<Episode> episodiosAno = repository.episodiosPorSerieEAno(serie, anoLancamento);
            episodiosAno.forEach(System.out::println);
        }
    }
};