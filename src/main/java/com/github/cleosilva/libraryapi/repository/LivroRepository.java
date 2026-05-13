package com.github.cleosilva.libraryapi.repository;

import com.github.cleosilva.libraryapi.model.Autor;
import com.github.cleosilva.libraryapi.model.GeneroLivro;
import com.github.cleosilva.libraryapi.model.Livro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * @see LivroRepositoryTest // está com erro mas funciona o link
 */
public interface LivroRepository extends JpaRepository<Livro, UUID> {

    // QUERY METHODS
    // O Spring Data JPA é capaz de interpretar o nome do
    // método e gerar a consulta SQL correspondente para buscar
    //  os livros associados a um autor específico.
    // irá gerar uma consulta SQL semelhante a: SELECT * FROM livro WHERE id_autor = id_autor_livro.
    List<Livro> findByAutor(Autor autor);

    List<Livro> findByTitulo(String titulo);

    List<Livro> findByIsbn(String isbn);

    /**
     * Pode realizar busca por 2 parâmetros exemplo:
     * AND || OR
     * @see <a href = "https://docs.spring.io/spring-data/jpa/docs/current-SNAPSHOT/reference/html/#jpa.query-methods">Doc JPA Query Methods</a>
     */
    List<Livro> findByTituloAndPreco(String titulo, BigDecimal preco);

    /**
     * Vamos usar aqui a annotation @Query, aqui não precisamos que o método tenha o mesmo nome do atributo do objeto
     * Podemos colocar qualquer coisa, pois será ignorado
     * JPQL -> referencia as entidades e as propriedades (por exemplo titulo) não é o nome da coluna na tabela
     * @see <a href= "https://docs.spring.io/spring-data/jpa/docs/current-SNAPSHOT/reference/html/#jpa.query-methods.at-query">Link Documentação</a>
     */
    @Query("select l from Livro as l order by l.titulo, l.preco")
    List<Livro> listarTodosPorTituloAndPreco();

    /**
     * Query criado no PGADMIN
     * select a.* from livro l
     * join autor a on a.id = l.id_autor
     */
    @Query("select a from Livro l join l.autor a")
    List<Autor> listarAutoresDosLivros();

    // as três aspas permitem quebrar linha sem precisar concatenar
    // permitido somente para Java 17+
    @Query("""
        select l.genero
            from Livro l
                join l.autor a 
                    where a.nacionalidade = 'Brasileira'
                        order by l.genero
    """)
    List<String> listarGenerosAutoresBrasileiros();

    // Query annotation sobrescreve o query methods
    // named parameters -> parâmetros nomeados
    @Query("select l from Livro l where l.genero = :genero order by :paramOrdenacao") // :genero é o nome do parametro passado abaixo
    List<Livro> findByGenero(
            @Param("genero") GeneroLivro generoLivro,
            @Param("paramOrdenacao") String nomePropriedade
    );

    @Query("select l from Livro l where l.genero = ?1 order by ?2") // alias é colocado quando vai retornar alguma coisa
    List<Livro> findByGeneroPositionParameters(GeneroLivro generoLivro, String nomePropriedade); // ele vai seguir a odem que for nomeado aqui

    @Modifying // quando fizer operação de escrita precisa dessas 2 annotations
    @Transactional // pode ser colocado em uma service, não precisa estar aqui no JPA
    @Query("delete from Livro where genero = ?1")
    void deleteByGenero(GeneroLivro generoLivro);

    @Modifying
    @Transactional
    @Query("update Livro set dataPublicacao = ?1 where id = ?2")
    void updateDataPublicacao(LocalDate novaData, UUID id);

}
