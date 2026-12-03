package br.com.alura.screenmatch.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Dados(@JsonAlias("Title")String titulo,
                    @JsonAlias("totalSeasons") Integer totalTemporadas,
                    @JsonAlias("Released") String dataLancamento,
                    @JsonAlias("imdbRating") String avaliacao,
                    @JsonAlias("Genre") String categorias,
                    @JsonAlias("Plot") String sinopse,
                    @JsonAlias("Poster") String poster,
                    @JsonAlias("Actors") String atores
) {

    @Override
    public String toString() {
        return  "\n-------------------------------------------" + "\n" +
                "Série: " + titulo + "\n" +
                "Total de temporadas: " + totalTemporadas + "\n" +
                "Data de lançamento: " + dataLancamento + "\n" +
                "Rating: " + avaliacao + "\n" +
                "Categorias: " + categorias + "\n" +
                "Sinopse: " + sinopse + "\n" +
                "Atores: " + atores + "\n" +
                "Pôster: " + poster + "\n" +
                "-------------------------------------------";
    }
}
