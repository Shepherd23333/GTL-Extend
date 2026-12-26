package cn.qiuye.gtlextend.mixin.gtl;

import cn.qiuye.gtlextend.config.GTLExtendConfigHolder;

import org.gtlcore.gtlcore.api.machine.multiblock.ParallelMachine;
import org.gtlcore.gtlcore.api.machine.trait.IRecipeStatus;
import org.gtlcore.gtlcore.api.recipe.RecipeResult;
import org.gtlcore.gtlcore.common.machine.trait.MultipleRecipesLogic;

import com.gtladd.gtladditions.api.machine.IThreadModifierMachine;
import com.gtladd.gtladditions.api.machine.IWirelessElectricMultiblockMachine;
import com.gtladd.gtladditions.api.machine.logic.IWirelessRecipeLogic;
import com.gtladd.gtladditions.api.recipe.IWirelessGTRecipe;

import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;

import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = MultipleRecipesLogic.class, priority = 1001)
public abstract class MultipleRecipesLogicMixin extends RecipeLogic implements IWirelessRecipeLogic, IRecipeStatus {

    @Shadow(remap = false)
    @Final
    private ParallelMachine parallel;

    @Unique
    public long gtl_extend$MaxThreads(IRecipeLogicMachine iMachine) {
        long var = 0;
        if (GTLExtendConfigHolder.INSTANCE.ThreadsSET()) {
            var = GTLExtendConfigHolder.INSTANCE.max_threads;
        } else if (GTLExtendConfigHolder.INSTANCE.ThreadsADD()) {
            var = GTLExtendConfigHolder.INSTANCE.addmax_threads;
            if (iMachine instanceof IThreadModifierMachine itm)
                var += itm.getAdditionalThread();
        } else if (GTLExtendConfigHolder.INSTANCE.ThreadsSetAUTO()) {
            var = Integer.MAX_VALUE * 2L;
        }
        return var;
    }

    public MultipleRecipesLogicMixin(IRecipeLogicMachine machine) {
        super(machine);
    }

    @Shadow(remap = false)
    public WorkableElectricMultiblockMachine getMachine() {
        throw new AssertionError();
    }

    @ModifyVariable(
                    method = "getRecipe",
                    at = @At("STORE"),
                    ordinal = 1,
                    remap = false)
    private long gtlextend$threadCount(long baseThreads) {
        return (long) parallel.getMaxParallel() * gtl_extend$MaxThreads(machine);
    }

    @ModifyVariable(
                    method = "gtladditions$getWirelessRecipe",
                    at = @At("STORE"),
                    ordinal = 0,
                    remap = false)
    private long gtlextend$modifyWirelessThreadCount(long original) {
        return gtl_extend$MaxThreads(machine);
    }

    @Override
    @NotNull
    public IWirelessElectricMultiblockMachine getWirelessMachine() {
        return (IWirelessElectricMultiblockMachine) machine;
    }

    @Override
    public void handleRecipeWorking() {
        assert this.lastRecipe != null;

        boolean success = this.lastRecipe instanceof IWirelessGTRecipe wirelessGTRecipe ? handleWirelessTickInput(wirelessGTRecipe) : this.handleTickRecipe(this.lastRecipe).isSuccess();

        if (success) {
            this.setStatus(RecipeLogic.Status.WORKING);
            if (!this.machine.onWorking()) {
                this.interruptRecipe();
                return;
            }
            ++this.progress;
            ++this.totalContinuousRunningTime;
        } else {
            this.setWaiting(RecipeResult.FAIL_NO_ENOUGH_EU_IN.reason());
        }

        if (this.getStatus() == RecipeLogic.Status.WAITING) {
            this.doDamping();
        }
    }
}
