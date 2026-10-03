package br.com.fatecmogidascruzes.bookstore.core.usecase;

public interface UseCase<I, O> {
    O execute(I input);
}
