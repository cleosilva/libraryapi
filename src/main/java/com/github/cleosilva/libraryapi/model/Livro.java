package com.github.cleosilva.libraryapi.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "livro")
@Data
@ToString(exclude = "autor") // para evitar o loop infinito na hora de imprimir o livro, pois o autor tem uma lista de livros e cada livro tem um autor, e assim por diante...
public class Livro {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "isbn", length = 20, nullable = false)
    private String isbn;

    @Column(name = "titulo", length = 150, nullable = false)
    private String titulo;

    @Column(name = "data_publicacao", nullable = false)
    private LocalDate dataPublicacao;

    @Enumerated(EnumType.STRING)
    @Column(name = "genero", length = 50, nullable = false)
    private GeneroLivro genero;

    @Column(name = "preco", precision = 18, scale = 2)
    private BigDecimal preco;

    @ManyToOne(
            // cascade = CascadeType.ALL
            fetch = FetchType.LAZY // para evitar carregar o autor junto com o livro, só quando for necessário -- padrão EAGER, ou seja, sempre carrega o autor junto com o livro
              ) // muitos livros para um autor
    @JoinColumn(name = "id_autor")
    private Autor autor;
}
