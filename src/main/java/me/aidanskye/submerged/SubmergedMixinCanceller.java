package me.aidanskye.submerged;

import com.bawnorton.mixinsquared.api.MixinCanceller;

import java.util.List;

public class SubmergedMixinCanceller implements MixinCanceller {

    @Override
    public boolean shouldCancel(List<String> targetClassNames, String mixinClassName) {
        return mixinClassName.equals("cat.rezelyn.watheextended.mixin.GameFunctionsMixin");
    }
}
