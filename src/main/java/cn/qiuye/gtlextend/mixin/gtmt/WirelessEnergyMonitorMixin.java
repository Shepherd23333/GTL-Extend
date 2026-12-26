package cn.qiuye.gtlextend.mixin.gtmt;

import cn.qiuye.gtlextend.utils.NumberUtils;

import org.gtlcore.gtlcore.integration.gtmt.NewGTValues;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;

import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;

import com.hepdd.gtmthings.common.block.machine.electric.WirelessEnergyMonitor;
import com.hepdd.gtmthings.utils.TeamUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

import static com.hepdd.gtmthings.api.misc.WirelessEnergyManager.getUserEU;

@Mixin(value = WirelessEnergyMonitor.class, priority = 9999)
public abstract class WirelessEnergyMonitorMixin extends MetaMachine {

    @Shadow(remap = false)
    private UUID userid;
    @Shadow(remap = false)
    private boolean all;

    @Shadow(remap = false)
    private BigDecimal getAvgUsage(BigInteger now) {
        throw new AssertionError();
    }

    @Shadow(remap = false)
    private static Component getTimeToFillDrainText(BigInteger timeToFillSeconds) {
        throw new AssertionError();
    }

    public WirelessEnergyMonitorMixin(IMachineBlockEntity holder) {
        super(holder);
    }

    /**
     * @author .
     * @reason .
     */
    @Overwrite(remap = false)
    private void addDisplayText(@NotNull List<Component> textList) {
        BigInteger energyTotal = getUserEU(this.userid);
        textList.add(Component.translatable("gtmthings.machine.wireless_energy_monitor.tooltip.0",
                TeamUtil.GetName(this.holder.level(), this.userid)).withStyle(ChatFormatting.AQUA));
        textList.add(Component.translatable("gtmthings.machine.wireless_energy_monitor.tooltip.1",
                Component.literal(NumberUtils.formatBigIntegerNumberOrSic(energyTotal)).withStyle(ChatFormatting.GOLD)).withStyle(ChatFormatting.GRAY));
        BigDecimal avgEnergy = this.getAvgUsage(energyTotal);
        BigDecimal absAvgEnergy = avgEnergy.abs();

        long absAvgLongEut = org.gtlcore.gtlcore.utils.NumberUtils.getLongValue(absAvgEnergy.toBigInteger());
        int avgEnergyTier = absAvgLongEut == Long.MAX_VALUE ? GTValues.MAX_TRUE : org.gtlcore.gtlcore.utils.NumberUtils.getFakeVoltageTier(absAvgLongEut);
        Component voltageName = Component.literal(NewGTValues.VNF[avgEnergyTier]);
        BigDecimal voltageAmperage = absAvgEnergy.divide(BigDecimal.valueOf(GTValues.VEX[avgEnergyTier]), 2, RoundingMode.FLOOR);

        if (avgEnergy.compareTo(BigDecimal.valueOf(0L)) >= 0) {
            textList.add(Component.translatable("gtl_extend.machine.wireless_energy_monitor.tooltip.input",
                    Component.literal(NumberUtils.formatBigDecimalNumberOrSic(absAvgEnergy)).withStyle(ChatFormatting.BLUE),
                    NumberUtils.formatBigDecimalNumberOrSic(voltageAmperage), voltageName).withStyle(ChatFormatting.GRAY));
            textList.add(Component.translatable("gtceu.multiblock.power_substation.time_to_fill",
                    Component.translatable("gtmthings.machine.wireless_energy_monitor.tooltip.time_to_fill")).withStyle(ChatFormatting.GRAY));
        } else {
            textList.add(Component.translatable("gtl_extend.machine.wireless_energy_monitor.tooltip.output",
                    Component.literal(NumberUtils.formatBigDecimalNumberOrSic(absAvgEnergy)).withStyle(ChatFormatting.BLUE),
                    NumberUtils.formatBigDecimalNumberOrSic(voltageAmperage), voltageName).withStyle(ChatFormatting.GRAY));
            textList.add(Component.translatable("gtceu.multiblock.power_substation.time_to_drain",
                    getTimeToFillDrainText(energyTotal.divide(absAvgEnergy.toBigInteger().multiply(BigInteger.valueOf(20))))).withStyle(ChatFormatting.GRAY));
        }

        textList.add(Component.translatable("gtmthings.machine.wireless_energy_monitor.tooltip.statistics")
                .append(ComponentPanelWidget.withButton(all ? Component.translatable("gtmthings.machine.wireless_energy_monitor.tooltip.all") : Component.translatable("gtmthings.machine.wireless_energy_monitor.tooltip.team"), "all")));
    }
}
