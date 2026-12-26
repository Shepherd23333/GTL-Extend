package cn.qiuye.gtlextend.data.recipe;

import cn.qiuye.gtlextend.GTL_Extend;

import org.gtlcore.gtlcore.api.data.tag.GTLTagPrefix;
import org.gtlcore.gtlcore.common.data.machines.AdvancedMultiBlockMachineB;
import org.gtlcore.gtlcore.utils.Registries;

import com.gtladd.gtladditions.common.items.GTLAddItems;

import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.world.level.block.Blocks;

import java.util.function.Consumer;

import static cn.qiuye.gtlextend.common.data.GTL_Extend_Item.ADVANCED_DATA_MODULE;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.LARGE_CHEMICAL_RECIPES;
import static org.gtlcore.gtlcore.common.data.GTLMaterials.*;
import static org.gtlcore.gtlcore.common.data.GTLRecipeTypes.*;

public class MiscRecipe {

    public static void init(Consumer<FinishedRecipe> provider) {
        LARGE_CHEMICAL_RECIPES.recipeBuilder(GTL_Extend.id("platinum_group_sludge_dust_1"))
                .inputItems(dust, Cooperite)
                .inputFluids(NitricAcid.getFluid(100))
                .outputItems(dust, PlatinumGroupSludge, 16)
                .duration(20)
                .EUt(V[HV])
                .save(provider);

        LARGE_CHEMICAL_RECIPES.recipeBuilder(GTL_Extend.id("platinum_group_sludge_dust_2"))
                .inputItems(dust, Tetrahedrite)
                .inputFluids(NitricAcid.getFluid(100))
                .outputItems(dust, PlatinumGroupSludge, 8)
                .duration(20)
                .EUt(V[HV])
                .save(provider);

        LARGE_CHEMICAL_RECIPES.recipeBuilder(GTL_Extend.id("platinum_group_sludge_dust_3"))
                .inputItems(dust, Bornite)
                .inputFluids(NitricAcid.getFluid(100))
                .outputItems(dust, PlatinumGroupSludge, 8)
                .duration(20)
                .EUt(V[HV])
                .save(provider);

        LARGE_CHEMICAL_RECIPES.recipeBuilder(GTL_Extend.id("platinum_group_sludge_dust_4"))
                .inputItems(dust, Chalcocite)
                .inputFluids(NitricAcid.getFluid(100))
                .outputItems(dust, PlatinumGroupSludge, 8)
                .duration(20)
                .EUt(V[HV])
                .save(provider);

        DISTORT_RECIPES.recipeBuilder(GTL_Extend.id("H2O2"))
                .notConsumableFluid(Anthracene.getFluid(1000))
                .notConsumableFluid(Ethylanthraquinone.getFluid(1000))
                .inputFluids(Hydrogen.getFluid(2000))
                .inputFluids(Oxygen.getFluid(2000))
                .outputFluids(HydrogenPeroxide.getFluid(1000))
                .duration(800)
                .EUt(V[EV])
                .blastFurnaceTemp(800)
                .save(provider);

        QFT_RECIPES.recipeBuilder(GTL_Extend.id("derecursion_hypercube"))
                .notConsumable(GTLTagPrefix.nanoswarm, Eternity)
                .inputItems(Registries.getItemStack("kubejs:quantum_anomaly"))
                .inputItems(Registries.getItemStack("kubejs:quantum_chromodynamic_charge", 8))
                .inputFluids(ExcitedDtec.getFluid(1000))
                .inputFluids(SpaceTime.getFluid(2800))
                .inputFluids(Tennessine.getFluid(1152))
                .outputItems(Registries.getItemStack("kubejs:hypercube", 54))
                .outputFluids(DimensionallyTranscendentResidue.getFluid(700))
                .duration(1200)
                .EUt(V[MAX] * 32L)
                .save(provider);

        DISTORT_RECIPES.recipeBuilder(GTL_Extend.id("HSbF6"))
                .inputItems(dust, Antimony)
                .inputFluids(Hydrogen.getFluid(1000))
                .inputFluids(Fluorine.getFluid(6000))
                .outputFluids(FluoroantimonicAcid.getFluid(1000))
                .duration(800)
                .EUt(V[EV])
                .blastFurnaceTemp(800)
                .save(provider);

        SUPRACHRONAL_ASSEMBLY_LINE_RECIPES.recipeBuilder(GTL_Extend.id("creative_data"))
                .inputItems(ADVANCED_DATA_MODULE.asStack())
                .inputItems(Blocks.BEDROCK.asItem(), 64)
                .inputItems(AdvancedMultiBlockMachineB.SPACE_ELEVATOR, 1)
                .inputItems(Registries.getItem("avaritia:infinity"), 4)
                .inputItems(Registries.getItem("kubejs:proto_matter"), 4)
                .inputItems(CustomTags.UIV_CIRCUITS, 4)
                .inputItems(Registries.getItem("kubejs:pm_wafer"), 32)
                .inputItems(GTItems.ROBOT_ARM_UIV, 4)
                .inputItems(GTItems.EMITTER_UIV, 4)
                .inputItems(GTItems.SENSOR_UIV, 4)
                .inputItems(GTItems.FIELD_GENERATOR_UIV, 4)
                .inputFluids(Oganesson.getFluid(57600))
                .inputFluids(Infinity.getFluid(73728))
                .inputFluids(Milk.getFluid(232000))
                .outputItems(GTLAddItems.INSTANCE.getCREATE_DATA())
                .duration(20 * 180)
                .EUt(V[UXV])
                .save(provider);
    }
}
