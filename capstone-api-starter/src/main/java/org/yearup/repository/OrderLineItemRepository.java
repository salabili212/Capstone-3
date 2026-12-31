package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.yearup.models.OrderLineItems;
import org.yearup.service.OrderService;

public interface OrderLineItemRepository extends JpaRepository<OrderLineItems,Integer>
{
}
