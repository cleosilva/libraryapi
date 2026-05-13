package com.github.cleosilva.libraryapi.repository;

import com.github.cleosilva.libraryapi.service.TransacoesService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
public class TransacoesTest {

    @Autowired
    private TransacoesService transacoesService;

    /**
     * Em uma operação que tem várias etapas no final se tudo deu certo faz o commit,
     * se teve alguma exception faz o rollback
     * Commit -> confirmar as alterações
     * Rollback -> desfazer as alterações
     */
    @Test
    void transacaoSimples() {
        // salvar um livro
        // salvar um autor
        // alugar o livro
        // enviar email para o locatário
        // notificar que o livro saiu da livraria
        transacoesService.executar();
    }

    //@Test
    void atualizacaoSemAtualizarTest() {
        transacoesService.atualizarSemAtualizar();
    }
}