package com.github.cleosilva.libraryapi.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "autor")
@Getter
@Setter
@ToString(exclude = "livros") // para evitar o loop infinito na hora de imprimir o autor, pois o autor tem uma lista de livros e cada livro tem um autor, e assim por diante...
@EntityListeners(AuditingEntityListener.class)
public class Autor {

    @Id
    @Column(name = "id") // nome na tabela
    @GeneratedValue(strategy = GenerationType.UUID) // auto incremento
    private UUID id;

    @Column(name = "nome", length = 100, nullable = false)
    private String nome;

    @Column(name = "data_nascimento", nullable = false)
    private LocalDate dataNascimento; // localDate = popula somente a data

    @Column(name = "nacionalidade", length = 50, nullable = false)
    private String nacionalidade;

    // Aqui o cascade ALL significa que quando um autor for salvo, atualizado ou deletado, os livros associados a ele também serão salvos, atualizados ou deletados automaticamente.
    // O fetch LAZY é padrão para OneToMany, ou seja, os livros associados a um autor só serão carregados quando forem acessados, evitando carregar todos os livros junto com o autor, o que pode ser pesado em termos de desempenho.
    @OneToMany(mappedBy = "autor", cascade = CascadeType.ALL, fetch = FetchType.LAZY) // One (refere a entidade que estamos (Autor)) / Many (refere a entidade mapeada (Livros))
    private List<Livro> livros;

    @CreatedDate
    @Column(name = "data_cadastro")
    private LocalDateTime dataCadastro; // LocalDateTime = popula data e hora (timestamp)

    @LastModifiedDate
    @Column(name = "data_atualizacao")
    private LocalDateTime dataAtualizacao;

    @Column(name = "id_usuario")
    private UUID idUsuario;

}
