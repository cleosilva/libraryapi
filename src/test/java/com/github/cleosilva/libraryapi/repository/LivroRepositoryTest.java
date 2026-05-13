package com.github.cleosilva.libraryapi.repository;

import com.github.cleosilva.libraryapi.model.Autor;
import com.github.cleosilva.libraryapi.model.GeneroLivro;
import com.github.cleosilva.libraryapi.model.Livro;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@SpringBootTest
class LivroRepositoryTest {

    @Autowired
    private LivroRepository repository;

    @Autowired
    private AutorRepository autorRepository;

    @Test
    void salvarLivroTest() {
        Livro livro = new Livro();
        livro.setIsbn("978-3-16-9988765-1");
        livro.setTitulo("Crime e Castigo");
        livro.setDataPublicacao(LocalDate.of(1954, 7, 29));
        livro.setGenero(GeneroLivro.ROMANCE);
        livro.setPreco(BigDecimal.valueOf(76.50));

        Autor autor = autorRepository.findById(UUID.fromString("af78ac09-82df-4a03-ad6e-80f83885d31e"))
                .orElseThrow(() -> new RuntimeException("Autor não encontrado"));

        livro.setAutor(autor);
        repository.save(livro);
    }

    @Test
    void salvarLivroCascadeTest() {
        Livro livro = new Livro();
        livro.setIsbn("978-3-16-148410-0");
        livro.setTitulo("O Senhor dos Anéis");
        livro.setDataPublicacao(LocalDate.of(1954, 7, 29));
        livro.setGenero(GeneroLivro.FANTASIA);
        livro.setPreco(BigDecimal.valueOf(49.90));

        Autor autor = new Autor();
        autor.setNome("John Ronald Reuel Tolkien");
        autor.setNacionalidade("Britânica");
        autor.setDataNascimento(LocalDate.of(1936,05,10));

        livro.setAutor(autor);
        repository.save(livro);
    }

    @Test
    void atualizarAutorLivroTest() {
        var id = UUID.fromString("b8977d9e-9e08-4bfb-84a0-dd0f1762118b");
        var livroOptional = repository.findById(id);

        var autorId = UUID.fromString("052385ef-2e4d-49f2-b761-26fc654f4ac9");
        var autorOptional = autorRepository.findById(autorId);

        if(livroOptional.isPresent() && autorOptional.isPresent()) {

            Livro livroEncontrado = livroOptional.get();
            System.out.println("Livro Encontrado: " + livroEncontrado);

            livroEncontrado.setAutor(autorOptional.get());
            repository.save(livroEncontrado);
        }
    }

    @Test
    void delarLivroTest() {
        var id = UUID.fromString("b8977d9e-9e08-4bfb-84a0-dd0f1762118b");
        repository.deleteById(id);
    }

    @Test
    @Transactional // para evitar o erro de LazyInitializationException, pois o autor é carregado de forma preguiçosa (LAZY)
    void buscarLivroTest() {
        var id = UUID.fromString("b8977d9e-9e08-4bfb-84a0-dd0f1762118b");
        var livroOptional = repository.findById(id);

        if(livroOptional.isPresent()) {
            Livro livroEncontrado = livroOptional.get();
            System.out.println("Livro Encontrado: " + livroEncontrado);
        }
    }

    @Test
    void buscarLivroPorTituloTest() {
        List<Livro> lista = repository.findByTitulo("O Senhor dos Anéis");
        lista.forEach(System.out::println);
    }

    @Test
    void buscarLivroPorIsbnTest() {
        List<Livro> lista = repository.findByIsbn("876-2-10-65879-0");
        lista.forEach(System.out::println);
    }

    @Test
    void buscarLivroPorTituloAndPrecoTest() {
        var precoLivro = BigDecimal.valueOf(49.90);

        List<Livro> lista = repository.findByTituloAndPreco("O Senhor dos Anéis", precoLivro);
        lista.forEach(System.out::println);
    }

    @Test
    void listarTodosOsLivrosPorTituloAndPrecoTest() {
        var listaLivros = repository.listarTodosPorTituloAndPreco();
        listaLivros.forEach(System.out::println);
    }

    @Test
    void listarAutoresDosLivrosTest() {
        var resultado = repository.listarAutoresDosLivros();
        resultado.forEach(System.out::println);
    }

    @Test
    void listarGenerosAutoreBrasileirosTest() {
        var resultado = repository.listarGenerosAutoresBrasileiros();
        resultado.forEach(System.out::println);
    }

    @Test
    void buscarPorLivroPorGenero() {
        var byGenero = repository.findByGenero(GeneroLivro.FANTASIA
                , "preco" );
        byGenero.forEach(System.out::println);
    }

    @Test
    void buscarPorLivroPorGeneroPositionParameters() {
        var byGenero = repository.findByGenero(
                GeneroLivro.FANTASIA
                , "preco" );
        byGenero.forEach(System.out::println);
    }

    @Test
    void deletarPorGeneroTest() {
        repository.deleteByGenero(GeneroLivro.ROMANCE);
    }

    @Test
    void updateDataPublicacaoTest() {
        repository.updateDataPublicacao(LocalDate.of(1990, 6, 19), UUID.fromString("b8977d9e-9e08-4bfb-84a0-dd0f1762118b"));
    }
}