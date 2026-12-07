package trabalhojava.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "restaurantes")
public class Restaurante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 3, max = 50)
    @Column(nullable = false, length = 50)
    private String nome;

    @Size(max = 255)
    @Column(length = 255)
    private String descricao;

    @NotBlank
    @Column(nullable = false)
    private String telefone;

    @Valid
    @NotNull
    @Embedded
    private Endereco endereco;

    @NotNull
    @Column(name = "horario_abertura", nullable = false)
    private LocalTime horarioAbertura;

    @NotNull
    @Column(name = "horario_fechamento", nullable = false)
    private LocalTime horarioFechamento;

    @NotNull
    @Column(nullable = false)
    private Boolean ativo = true;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "gerente_id", nullable = false)
    private Usuario gerente;

    @OneToMany(mappedBy = "restaurante")
    private List<Mesa> mesas = new ArrayList<>();
}
