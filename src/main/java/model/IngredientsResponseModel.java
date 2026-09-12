package model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
@AllArgsConstructor
public class IngredientsResponseModel {
    private boolean success;
    private List<IngredientModel> data;
}
