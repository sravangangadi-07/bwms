package com.bwms.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
public class ProductDtos {
  public record ProductReq(@NotBlank String name, @NotNull Long categoryId, @NotBlank String unit, Boolean active) {}
  public record ProductRes(Long id, String name, Long categoryId, String categoryName, String unit, boolean active) {}
}
