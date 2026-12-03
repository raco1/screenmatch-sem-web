package br.com.alura.screenmatch.model;

import br.com.alura.screenmatch.service.ConsultaGemini;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

@Entity
@Table(name = "series")
public class Serie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String titulo;

    private Integer totalTemporadas;

    private String dataLancamento;

    private Double avaliacao;

    @Enumerated(EnumType.STRING)
    private Categoria categorias;

    private String sinopse;

    private String poster;

    private String atores;

    @OneToMany(mappedBy = "serie", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Episode> episodios = new ArrayList<>();

    public Serie() {
    }

    public Serie(Dados d) {
        this.titulo = d.titulo();
        this.totalTemporadas = d.totalTemporadas();
        this.dataLancamento = d.dataLancamento();
        this.avaliacao = OptionalDouble.of(Double.valueOf(d.avaliacao())).orElse(0);
        this.categorias = Categoria.fromStringOmdb(d.categorias().split(",")[0].trim());
        this.sinopse = ConsultaGemini.obterTraducao(d.sinopse()).trim();
        this.poster = d.poster();
        this.atores = d.atores();
    }

    public void setEpisodios(List<Episode> episodios) {
        episodios.forEach(e -> e.setSerie(this));
        this.episodios = episodios;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Integer getTotal_temporadas() {
        return totalTemporadas;
    }

    public void setTotal_temporadas(Integer total_temporadas) {
        this.totalTemporadas = total_temporadas;
    }

    public String getDataLancamento() {
        return dataLancamento;
    }

    public void setDataLancamento(String dataLancamento) {
        this.dataLancamento = dataLancamento;
    }

    public Double getAvaliacao() {
        return avaliacao;
    }

    public void setAvaliacao(Double avaliacao) {
        this.avaliacao = avaliacao;
    }

    public Categoria getCategorias() {
        return categorias;
    }

    public void setCategorias(Categoria categorias) {
        this.categorias = categorias;
    }

    public String getSinopse() {
        return sinopse;
    }

    public void setSinopse(String sinopse) {
        this.sinopse = sinopse;
    }

    public String getPoster() {
        return poster;
    }

    public void setPoster(String poster) {
        this.poster = poster;
    }

    public String getAtores() {
        return atores;
    }

    public void setAtores(String atores) {
        this.atores = atores;
    }

    @Override
    public String toString() {
        return "-------------------------------------------" + "\n" +
                "Série: " + titulo + "\n" +
                "Total de temporadas: " + totalTemporadas + "\n" +
                "Data de lançamento: " + dataLancamento + "\n" +
                "Rating: " + avaliacao + "\n" +
                "Categorias: " + categorias + "\n" +
                "Sinopse: " + sinopse + "\n" +
                "Atores: " + atores + "\n" +
                "Pôster: " + poster + "\n" +
                "Episódios: " + episodios + "\n" +
                "-------------------------------------------";
    }
}
