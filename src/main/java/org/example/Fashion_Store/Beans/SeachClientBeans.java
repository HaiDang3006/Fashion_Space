package org.example.Fashion_Store.Beans;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SeachClientBeans {
    private String name;
    private int categoryId;
    private int colorId;
    private int sizeId;
    @Min(value = 0)
    private int firstPrice;
    @Min(value = 0)
    private int lastPrice;
}
