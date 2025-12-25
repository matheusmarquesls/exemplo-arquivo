package school.sptech.exemplo_arquivo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Arquivo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String nomeOriginal;
    private String nomeAlterado;
    private String tipoArquivo;
    private long tamanho;

    @CreationTimestamp
    private LocalDate dataCriacao;

    public String getNomeOriginalComExtensao() {
        return nomeOriginal + "." + tipoArquivo;
    }

    public String getNomeAlteradoComExtensao() {
        return nomeAlterado + "." + tipoArquivo;
    }
}
