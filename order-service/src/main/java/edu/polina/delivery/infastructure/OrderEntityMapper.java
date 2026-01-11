package edu.polina.delivery.infastructure;

import edu.polina.delivery.http.order.CreateOrderRequestDto;
import edu.polina.delivery.http.order.OrderDto;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;


@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface OrderEntityMapper {

    OrderEntity toEntity(CreateOrderRequestDto requestDto);

    @AfterMapping
    default void linkOrderItemEntities(@MappingTarget OrderEntity orderEntity) {
        if (orderEntity.getItems() == null) return;

        orderEntity.getItems()
                .forEach(item -> item.setOrder(orderEntity));
    }
    OrderDto toOrderDto(OrderEntity orderEntity);
}
