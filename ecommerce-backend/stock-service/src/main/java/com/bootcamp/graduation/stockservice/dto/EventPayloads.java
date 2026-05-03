package com.bootcamp.graduation.stockservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

public class EventPayloads {

    // Order -> Stock
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class StockReserveRequestedEvent implements Serializable {
        private Long orderId;
        private String username;
        private List<Item> items;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Item implements Serializable {
            private Long productId;
            private Integer quantity;
        }
    }

    // Stock -> Order (success)
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class StockReservedEvent implements Serializable {
        private Long orderId;
        private String username;
        private String message;
    }

    // Stock -> Order (failure)
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class StockRejectedEvent implements Serializable {
        private Long orderId;
        private String username;
        private String message;
    }
}
