package br.com.fatecmogidascruzes.bookstore.order.usecases;

import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import br.com.fatecmogidascruzes.bookstore.order.entities.Order;
import br.com.fatecmogidascruzes.bookstore.order.repositories.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Transações (pedidos) de um cliente, do mais recente para o mais antigo — consulta no cadastro de clientes. */
@Service
public class FindOrdersByCustomer implements UseCase<Long, List<Order>> {
    private final OrderRepository orderRepository;

    public FindOrdersByCustomer(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> execute(Long customerId) {
        return orderRepository.findByCustomerIdOrderByIdDesc(customerId);
    }
}
