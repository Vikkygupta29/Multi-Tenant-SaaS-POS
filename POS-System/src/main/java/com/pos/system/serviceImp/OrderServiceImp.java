package com.pos.system.serviceImp;

import com.pos.system.domain.OrderStatus;
import com.pos.system.domain.PaymentType;
import com.pos.system.mapper.OrderMapper;
import com.pos.system.modal.*;
import com.pos.system.payload.dto.OrderDto;
import com.pos.system.repository.CustomerRepository;
import com.pos.system.repository.OrderRepository;
import com.pos.system.repository.ProductRepository;
import com.pos.system.service.OrderService;
import com.pos.system.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class OrderServiceImp implements OrderService {

    private final OrderRepository orderRepository;
    private final UserService userService;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    @Override
    public OrderDto createOrder(OrderDto orderDto) throws Exception {
        User cashier = userService.getCurrentUser();

        Branch branch = cashier.getBranch();
        if(branch == null){
            throw new Exception("Cashier's branch not found");
        }
        Customer customer = customerRepository.findById(
                orderDto.getCustomerId()
        ).orElseThrow(() -> new EntityNotFoundException("Customer not found"));

        Order order = Order.builder()
                .branch(branch)
                .cashier(cashier)
                .customer(customer)
                .paymentType(orderDto.getPaymentType())
                .build();

//        Order order = Order.builder()
//                .branch(branch)
//                .cashier(cashier)
//                .customer(orderDto.getCustomer())
//                .paymentType(orderDto.getPaymentType())
//                .build();

     List<OrderItem> orderItems = orderDto.getItems().stream().map(
             orderItemDto -> {
                 Product product = productRepository.findById(orderItemDto.getProductId()).orElseThrow(
                         ()-> new EntityNotFoundException("product not found")
                 );

                 return OrderItem.builder()
                         .product(product)
                         .quantity(orderItemDto.getQuantity())
                         .price(product.getSellingPrice()* orderItemDto.getQuantity())
                         .order(order).build();
             }
     ).toList();
     double total = orderItems.stream().mapToDouble(
             OrderItem::getPrice
     ).sum();
     order.setTotalAmount(total);
     order.setItems(orderItems);

     Order savedOrder = orderRepository.save(order);
        return OrderMapper.toDTO(savedOrder);
    }

    @Override
    public OrderDto getOrderById(Long id) throws Exception {
        return orderRepository.findById(id)
                .map(OrderMapper::toDTO)
                .orElseThrow(
                        ()-> new Exception("order not found with id "+ id)
        );
    }

    @Override
    public List<OrderDto> getOrdersByBranch(Long branchId, Long customerId, Long cashierId, PaymentType paymentType, OrderStatus status) throws Exception {

        return orderRepository.findByBranchId(branchId)
                .stream().filter(order-> customerId==null ||
                        (order.getCustomer()!=null &&
                                order.getCustomer().getId().equals(customerId)))
                .filter(order -> cashierId==null || order.getCashier()!=null &&
                        order.getCashier().getId().equals(cashierId))
                .filter(order ->  paymentType==null ||
    order.getPaymentType()==paymentType)
                .map(OrderMapper::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<OrderDto> getOrderByCashierId(Long cashierId) {

        return orderRepository.findByCashierId(cashierId).stream()
                .map(OrderMapper::toDTO).collect(Collectors.toList());
    }

    @Override
    public void deleteOrder(Long id) throws Exception {
   Order order = orderRepository.findById(id).orElseThrow(
           ()-> new Exception("order not found with id "+id)
   );

   orderRepository.delete(order);

    }

    @Override
    public List<OrderDto> getTodayOrdersByBranchId(Long branchId) throws Exception {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();


        return orderRepository.findByBranchIdAndCreatedAtBetween(branchId,start,end).stream()
                .map(OrderMapper::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<OrderDto> getOrdersByCustomerId(Long customerId) throws Exception {
        return orderRepository.findByCustomerId(customerId).stream()
                .map(OrderMapper::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<OrderDto> getTop5RecentOrdersByBranchId(Long branchId) throws Exception {
        return orderRepository.findTop5ByBranchIdOrderByCreatedAtDesc(branchId).stream()
                .map(OrderMapper::toDTO).collect(Collectors.toList());
    }
}
