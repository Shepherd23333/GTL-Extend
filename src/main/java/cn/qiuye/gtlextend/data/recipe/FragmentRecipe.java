package cn.qiuye.gtlextend.data.recipe;

import cn.qiuye.gtlextend.GTL_Extend;

import org.gtlcore.gtlcore.data.recipe.processing.SkyTearsAndGregHeart;
import org.gtlcore.gtlcore.utils.Registries;

import com.gtladd.gtladditions.common.items.GTLAddItems;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import java.util.function.Consumer;

import static cn.qiuye.gtlextend.common.data.GTL_Extend_Item.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static org.gtlcore.gtlcore.common.data.GTLItems.*;
import static org.gtlcore.gtlcore.common.data.GTLRecipeTypes.FRAGMENT_WORLD_COLLECTION;

public class FragmentRecipe {

    public static void init(Consumer<FinishedRecipe> provider) {
        Material[][] skyOres = {};
        int[][] skyOres_n = {};
        Material[] skyFluid = {};
        ItemStack[] frags = {
                WORLD_FRAGMENTS_CREATIVE_1.asStack(),
                WORLD_FRAGMENTS_CREATIVE_2.asStack(),
                WORLD_FRAGMENTS_CREATIVE_3.asStack(),
                WORLD_FRAGMENTS_CREATIVE_4.asStack()
        };

        for (int i = 0; i < 4; i++) {
            FRAGMENT_WORLD_COLLECTION.recipeBuilder(GTL_Extend.id("make_world_fragments_" + (i + 1)))
                    .notConsumable(GTLAddItems.INSTANCE.getCREATE_DATA())
                    .inputItems(WORLD_FRAGMENTS_OVERWORLD)
                    .circuitMeta(i + 1)
                    .inputFluids(UUMatter.getFluid(16000))
                    .chancedOutput(MIRACLE_CRYSTAL.asStack(), 10, 0)
                    .outputItems(frags[i])
                    .duration(200)
                    .EUt(V[LV])
                    .save(provider);
        }

        try {
            SkyTearsAndGregHeart obj = new SkyTearsAndGregHeart();

            Field field = obj.getClass().getDeclaredField("skyOres");
            field.setAccessible(true);
            skyOres = (Material[][]) field.get(obj);

            field = obj.getClass().getDeclaredField("skyOres_n");
            field.setAccessible(true);
            skyOres_n = (int[][]) field.get(obj);

            field = obj.getClass().getDeclaredField("skyFluid");
            field.setAccessible(true);
            var temp = (Material[]) field.get(obj);
            skyFluid = new HashSet<>(Arrays.asList(temp)).toArray(new Material[0]);
        } catch (Exception e) {
            e.printStackTrace();
        }
        int frag, circuit;
        for (int i = 0; i < skyOres.length; i++) {
            frag = i / 33;
            circuit = i % 33;
            var build = FRAGMENT_WORLD_COLLECTION.recipeBuilder("creative_digging_ores_" + (i + 1))
                    .notConsumable(frags[frag])
                    .circuitMeta(circuit)
                    .chancedOutput(MINING_CRYSTAL.asStack(8), 50, 5)
                    .duration(20)
                    .EUt(VA[LV]);
            for (int j = 0; j < skyOres[i].length; j++) {
                build.outputItems(TagPrefix.rawOre, skyOres[i][j], 8 * skyOres_n[i][j]);
            }
            build.save(provider);
        }
        int cnt = skyOres.length + 1;
        for (int i = 0; i < skyFluid.length; i++) {
            frag = (cnt + i) / 33;
            circuit = (cnt + i) % 33;
            FRAGMENT_WORLD_COLLECTION.recipeBuilder("creative_digging_fluids_" + (i + 1))
                    .notConsumable(frags[frag])
                    .chancedInput(Registries.getItemStack("kubejs:machine_casing_grinding_head"), 1, 0)
                    .circuitMeta(circuit)
                    .chancedOutput(MINING_CRYSTAL.asStack(2), 50, 5)
                    .outputFluids(skyFluid[i].getFluid(2L * Integer.MAX_VALUE))
                    .duration(20)
                    .EUt(VA[LV])
                    .save(provider);
        }
    }
}
