package cn.qiuye.gtlextend.utils

import cn.qiuye.gtlextend.common.record.ParallelData

import org.gtlcore.gtlcore.api.recipe.RecipeExtensionCopier

import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability
import com.gregtechceu.gtceu.api.recipe.GTRecipe
import com.gregtechceu.gtceu.api.recipe.content.Content
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier

import it.unimi.dsi.fastutil.ints.IntList
import it.unimi.dsi.fastutil.longs.LongList
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import it.unimi.dsi.fastutil.objects.ObjectList
import it.unimi.dsi.fastutil.objects.Reference2ReferenceArrayMap

import kotlin.math.min

object CommonUtils {

    // ===================================================
    // Recipe Calculation
    // ===================================================

    fun copyFixRecipe(origin: GTRecipe, modifier: ContentModifier, fixMultiplier: Int) = RecipeExtensionCopier.copy(
        origin,
        GTRecipe(
            origin.recipeType,
            origin.id,
            copyFixContents(origin.inputs, modifier, fixMultiplier),
            copyFixContents(origin.outputs, modifier, fixMultiplier),
            copyFixContents(origin.tickInputs, modifier, fixMultiplier),
            copyFixContents(origin.tickOutputs, modifier, fixMultiplier),
            Reference2ReferenceArrayMap(origin.inputChanceLogics),
            Reference2ReferenceArrayMap(origin.outputChanceLogics),
            Reference2ReferenceArrayMap(origin.tickInputChanceLogics),
            Reference2ReferenceArrayMap(origin.tickOutputChanceLogics),
            ObjectArrayList(origin.conditions),
            ObjectArrayList(origin.ingredientActions),
            origin.data,
            origin.duration,
            origin.isFuel,
        ),
    )

    private fun copyFixContents(
        contents: Map<RecipeCapability<*>, List<Content>>,
        modifier: ContentModifier,
        fixMultiplier: Int,
    ): Map<RecipeCapability<*>, List<Content>> =
        Reference2ReferenceArrayMap<RecipeCapability<*>, List<Content>>().apply {
            contents.forEach { (cap, contentList) ->
                if (contentList.isNotEmpty()) {
                    put(
                        cap,
                        ObjectArrayList(
                            contentList.map { content ->
                                copyFixBoost(content, cap, modifier, fixMultiplier)
                            },
                        ),
                    )
                }
            }
        }

    private fun copyFixBoost(
        content: Content,
        capability: RecipeCapability<*>,
        modifier: ContentModifier,
        fixMultiplier: Int,
    ): Content {
        val newContent = if (content.chance != 0) {
            capability.copyContent(content.content, modifier)
        } else {
            capability.copyContent(content.content)
        }

        return Content(
            newContent,
            content.chance,
            content.maxChance,
            content.tierChanceBoost / fixMultiplier,
            content.slotName,
            content.uiName,
        )
    }

    @JvmStatic
    fun getParallelData(
        remaining: Long,
        parallels: LongArray,
        remainingWants: LongList,
        remainingIndices: IntList,
        recipeList: ObjectList<GTRecipe>,
    ): ParallelData? {
        if (recipeList.isEmpty()) return null
        if (remaining <= 0 || remainingWants.isEmpty()) return ParallelData(recipeList, parallels)

        return if (remainingWants.size <= 64) {
            getParallelDataBitmap(remaining, parallels, remainingWants, remainingIndices, recipeList)
        } else {
            getParallelDataIndexArray(remaining, parallels, remainingWants, remainingIndices, recipeList)
        }
    }

    private fun getParallelDataBitmap(
        remaining: Long,
        parallels: LongArray,
        remainingWants: LongList,
        remainingIndices: IntList,
        recipeList: ObjectList<GTRecipe>,
    ): ParallelData {
        val count = remainingWants.size
        var activeBits = (1L shl count) - 1
        var activeCount = count

        var remaining = remaining
        while (remaining > 0 && activeCount > 0) {
            val perRecipe = remaining / activeCount
            if (perRecipe <= 0L) break

            var distributed = 0L
            var newActiveBits = 0L
            var newActiveCount = 0

            var bits = activeBits
            while (bits != 0L) {
                val i = bits.countTrailingZeroBits()
                bits = bits and (bits - 1)

                val idx = remainingIndices.getInt(i)
                val want = remainingWants.getLong(i)
                val give = min(want, perRecipe)
                parallels[idx] += give
                distributed += give
                remainingWants.set(i, want - give)

                if (want - give > 0) {
                    newActiveBits = newActiveBits or (1L shl i)
                    newActiveCount++
                }
            }

            activeBits = newActiveBits
            activeCount = newActiveCount
            remaining -= distributed
        }

        return ParallelData(recipeList, parallels)
    }

    private fun getParallelDataIndexArray(
        remaining: Long,
        parallels: LongArray,
        remainingWants: LongList,
        remainingIndices: IntList,
        recipeList: ObjectList<GTRecipe>,
    ): ParallelData {
        var activeCount = remainingWants.size
        var remaining = remaining

        while (remaining > 0 && activeCount > 0) {
            val perRecipe = remaining / activeCount
            if (perRecipe <= 0L) break

            var distributed = 0L
            var writePos = 0

            for (readPos in 0 until activeCount) {
                val idx = remainingIndices.getInt(readPos)
                val want = remainingWants.getLong(readPos)
                val give = min(want, perRecipe)
                parallels[idx] += give
                distributed += give

                val newWant = want - give
                if (newWant > 0) {
                    remainingWants.set(writePos, newWant)
                    remainingIndices.set(writePos, idx)
                    writePos++
                }
            }

            activeCount = writePos
            remaining -= distributed
        }

        return ParallelData(recipeList, parallels)
    }
}
