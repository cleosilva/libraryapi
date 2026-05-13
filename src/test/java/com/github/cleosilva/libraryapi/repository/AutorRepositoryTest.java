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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@SpringBootTest
public class AutorRepositoryTest {

    @Autowired
    private AutorRepository repository;

    @Autowired
    private LivroRepository livroRepository;

    @Test
    public void salvarAutorTest() {
        Autor autor = new Autor();
        autor.setNome("Maria");
        autor.setNacionalidade("Brasileira");
        autor.setDataNascimento(LocalDate.of(1940,03,25));

        var autorSalvo = repository.save(autor);
        System.out.println("Autor Salvo: " + autorSalvo);
    }

    @Test
    public void atualizarAutorTest() {
        var id = UUID.fromString("64522f30-5a1d-4c46-a8df-79c407713641");

        Optional<Autor> autorOptional = repository.findById(id);

        if(autorOptional.isPresent()) {

            Autor autorEncontrado = autorOptional.get();
            System.out.println("Autor Encontrado: " + autorEncontrado);

            autorEncontrado.setNacionalidade("Italiana");
            repository.save(autorEncontrado);
        }
    }

    @Test
    public void listarAutoresTest() {
        List<Autor> lista = repository.findAll();
        lista.forEach(System.out::println);
    }

    @Test
    public void contarAutoresTest() {
        long total = repository.count();
        System.out.println("Total de Autores: " + total);
    }

    @Test
    public void excluirAutorTest() {
        var id = UUID.fromString("64522f30-5a1d-4c46-a8df-79c407713641");
        repository.deleteById(id);
    }

    @Test
    void salvarAutorComLivrosTest() {
        Autor autor = new Autor();
        autor.setNome("Antonio");
        autor.setNacionalidade("Alemã");
        autor.setDataNascimento(LocalDate.of(1982,8,31));

        Livro livro = new Livro();
        livro.setIsbn("876-2-10-65879-0");
        livro.setTitulo("O Hobbit");
        livro.setDataPublicacao(LocalDate.of(2000, 3, 25));
        livro.setGenero(GeneroLivro.FANTASIA);
        livro.setPreco(BigDecimal.valueOf(54.90));
        livro.setAutor(autor);

        autor.setLivros(new ArrayList<>());
        autor.getLivros().add(livro);

        repository.save(autor);
        //livroRepository.saveAll(autor.getLivros()); usando cascade ALL, não é necessário salvar os livros separadamente, pois quando o autor for salvo, os livros associados a ele também serão salvos automaticamente.

    }

    @Test
    @Transactional
    void listarLivrosDoAutorTest() {
        var id = UUID.fromString("acac561b-c74a-4642-9ede-609087809264");
        var autor = repository.findById(id).get();

        // buscar os livros do autor.
        List<Livro> livrosLista = livroRepository.findByAutor(autor);
        autor.setLivros(livrosLista);
        autor.getLivros().forEach(System.out::println);

    }
}
