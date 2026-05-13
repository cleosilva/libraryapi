package com.github.cleosilva.libraryapi.service;

import com.github.cleosilva.libraryapi.model.Autor;
import com.github.cleosilva.libraryapi.model.GeneroLivro;
import com.github.cleosilva.libraryapi.model.Livro;
import com.github.cleosilva.libraryapi.repository.AutorRepository;
import com.github.cleosilva.libraryapi.repository.LivroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class TransacoesService {

    @Autowired
    private AutorRepository autorRepository;

    @Autowired
    private LivroRepository livroRepository;

    @Transactional
    public void atualizarSemAtualizar() {
        // quando você está em uma transactional e chama o find ele retorna para o estado
        // managed, neste estado qualquer alteração que for realizada no final ao ter o commit
        // irá alterar no banco de dados. Dessa forma, não precisa chamar o metodo save no final

        var livro = livroRepository.findById(UUID.fromString("361ba285-061a-43f1-a513-57c9ec930303"))
                .orElse(null);

        livro.setDataPublicacao(LocalDate.of(1988, 10, 21));

        // não precisa chamar o save no final para atualizar, ele vai salvar com o commit do transactional
    }

    @Transactional // o metodo tem que ser public para funcionar
    public void executar() {
        // salva o autor
        Autor autor = new Autor();
        autor.setNome("Maria Candida");
        autor.setNacionalidade("Brasileira");
        autor.setDataNascimento(LocalDate.of(1932,03,25));

        //var autorSalvo = autorRepository.save(autor); // não faz a operação no banco
        var autorSalvo = autorRepository.saveAndFlush(autor); // não faz a operação no banco
        System.out.println("Autor Salvo: " + autorSalvo);

        // salva o livro
        Livro livro = new Livro();
        livro.setIsbn("978-3-16-5436789-0");
        livro.setTitulo("Noite claras");
        livro.setDataPublicacao(LocalDate.of(1965, 7, 29));
        livro.setGenero(GeneroLivro.ROMANCE);
        livro.setPreco(BigDecimal.valueOf(45.78));

        livro.setAutor(autor);
        livroRepository.saveAndFlush(livro); // faz a operação no BD e depois dá o rollback

        if(autor.getNome().equals("Maria Candida")) {
            throw new RuntimeException("Rollback");
        }
    }
}
