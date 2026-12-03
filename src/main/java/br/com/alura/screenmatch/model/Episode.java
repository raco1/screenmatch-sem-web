package br.com.alura.screenmatch.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Entity
@Table(name = "episodios")
public class Episode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String titulo;
    private String numeroEp;
    private String temporada;
    private Double avaliacao;
    private LocalDate dataLancamento;

    @ManyToOne
    private Serie serie;

    public Episode(){}

    public Episode(String temporada, EpisodeDetail d) {
        this.titulo = d.titulo();
        this.numeroEp = d.episodio();
        this.temporada = temporada;

        try {
            this.avaliacao = Double.valueOf(d.avaliacao());
        } catch (NumberFormatException ex) {
            this.avaliacao = 0.0;
        }
        try {
            this.dataLancamento = LocalDate.parse(d.dataLancamento());
        } catch (DateTimeParseException ex) {
            this.dataLancamento = null;
        }
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setNumeroEp(String numeroEp) {
        this.numeroEp = numeroEp;
    }

    public void setTemporada(String temporada) {
        this.temporada = temporada;
    }

    public void setAvaliacao(Double avaliacao) {
        this.avaliacao = avaliacao;
    }

    public void setDataLancamento(LocalDate dataLancamento) {
        this.dataLancamento = dataLancamento;
    }

    public Double getAvaliacao() {
        return avaliacao;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getNumeroEp() {
        return numeroEp;
    }

    public String getTemporada() {
        return temporada;
    }

    public LocalDate getDataLancamento() {
        return dataLancamento;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Serie getSerie() {
        return serie;
    }

    public void setSerie(Serie serie) {
        this.serie = serie;
    }

    @Override
    public String toString() {
        return "\n-------------------------------------------" + "\n" +
                "Nome do Episódio: " + titulo + "\n" +
                "Data de lançamento: " + dataLancamento + "\n" +
                "Episódio: " + numeroEp + "\n" +
                "Temporada: " + temporada + "\n" +
                "Rating: " + avaliacao + "\n" +
                "-------------------------------------------" + "\n";
    }
}
