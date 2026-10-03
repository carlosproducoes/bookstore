package br.com.fatecmogidascruzes.bookstore.client.usecases;

import br.com.fatecmogidascruzes.bookstore.client.entities.CardBrand;
import br.com.fatecmogidascruzes.bookstore.client.repositories.CardBrandRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FindCardBrands implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<Void, List<CardBrand>> {
    private final CardBrandRepository brandRepository;

    public FindCardBrands(CardBrandRepository brandRepository) {
        this.brandRepository = brandRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CardBrand> execute(Void input) {
        return brandRepository.findAllByOrderByName();
    }
}
