package br.com.alura.screenmatch.service;

import br.com.alura.screenmatch.dto.SerieDTO;
import br.com.alura.screenmatch.model.Serie;
import br.com.alura.screenmatch.repository.SerieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SerieService {

    @Autowired
    private SerieRepository repository;

    private List<SerieDTO> converterDados(List<Serie> series){
        return series.stream()
                .map(s -> new SerieDTO(s.getId(),
                        s.getTitulo(),
                        s.getTotal_temporadas(),
                        s.getDataLancamento(),
                        s.getAvaliacao(),
                        s.getCategorias(),
                        s.getSinopse(),
                        s.getPoster(),
                        s.getAtores()))
                .collect(Collectors.toList());
    }

    public List<SerieDTO> getAllSeries(){
        return converterDados(repository.findAll());
    }

    public List<SerieDTO> getTop5Series() {
        return converterDados(repository.findTop5ByOrderByAvaliacaoDesc());
    }

    public List<SerieDTO> getTop5Realeses(){
        return converterDados(repository.findTop5ByOrderByDataLancamentoDesc());
    }

    public SerieDTO getById(Long id) {
        Optional<Serie> serie = repository.findById(id);
        if(serie.isPresent()){
            Serie s = serie.get();
            return new SerieDTO(s.getId(),
                    s.getTitulo(),
                    s.getTotal_temporadas(),
                    s.getDataLancamento(),
                    s.getAvaliacao(),
                    s.getCategorias(),
                    s.getSinopse(),
                    s.getPoster(),
                    s.getAtores());
        }
        return null;
    }
}
