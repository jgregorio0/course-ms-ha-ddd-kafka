package dev.jgregorio.course.order.service.domain.core.domain.entity;


import dev.jgregorio.course.common.domain.entity.BaseEntity;
import dev.jgregorio.course.common.domain.valueobject.Money;
import dev.jgregorio.course.common.domain.valueobject.OrderId;
import dev.jgregorio.course.order.service.domain.core.domain.valueobject.OrderItemId;

public class OrderItem extends BaseEntity<OrderItemId> {

    private OrderId orderId;
    private final Product product;
    private final int quantity;
    private final Money price;
    private final Money subtotal;

    public OrderItem(OrderItemId orderItemId, Product product, int quantity, Money price, Money subtotal) {
        // TODO replace with builder
        super.setId(orderItemId);
        this.product = product;
        this.quantity = quantity;
        this.price = price;
        this.subtotal = subtotal;
    }

    public OrderId getOrderId() {
        return orderId;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public Money getPrice() {
        return price;
    }

    public Money getSubtotal() {
        return subtotal;
    }

    void initializaOrderItem(OrderId orderId, OrderItemId orderItemId) {
        this.orderId = orderId;
        super.setId(orderItemId);

    }

    boolean isPriceValid() {
        return price.isGreaterThanZero()
                && price.equals(product.getPrice())
                && price.multiply(quantity).equals(subtotal);
    }
}
