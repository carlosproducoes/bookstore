package br.com.fatecmogidascruzes.bookstore.core.exceptions;

/**
 * Recurso inexistente (livro, cliente, pedido...). Vira HTTP 404 com a página de erro padrão.
 * Estende IllegalArgumentException para que os blocos catch já existentes nos controllers
 * continuem tratando o caso como antes (mensagem na própria tela).
 */
public class NotFoundException extends IllegalArgumentException {

    public NotFoundException(String message) {
        super(message);
    }
}
