package Project.Dalmoa.presentation.dto.subscribe.response;

import Project.Dalmoa.domain.subscribe.Currency;
import Project.Dalmoa.domain.subscribe.SubCategory;
import Project.Dalmoa.domain.subscribe.SubscribePreset;
import Project.Dalmoa.domain.subscribe.Term;

public record SubscribePresetResponse(
        String code,
        String name,
        Double price,
        Currency currency,
        Term term,
        SubCategory subCategory,
        String customCategoryTag
) {
    public static SubscribePresetResponse from(SubscribePreset p) {
        return new SubscribePresetResponse(
                p.name(), p.getDisplayName(), p.getPrice(), p.getCurrency(),
                p.getTerm(), p.getSubCategory(), p.getCustomCategoryTag()
        );
    }
}
