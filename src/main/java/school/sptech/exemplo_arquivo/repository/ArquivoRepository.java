package school.sptech.exemplo_arquivo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import school.sptech.exemplo_arquivo.entity.Arquivo;

public interface ArquivoRepository extends JpaRepository<Arquivo, Integer> {
}
