package com.yueyingiop.goodworker.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.fluid.CombinedTankWrapper;
import com.yueyingiop.goodworker.Config;

import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.IFluidHandler;

@Mixin(BasinBlockEntity.class)
public class BasinBlockEntityMixin {
    @Shadow(remap = false)
    protected SmartFluidTankBehaviour outputTank;

    @Shadow(remap = false)
    private boolean contentsChanged;

    @Shadow(remap = false)
    protected LazyOptional<IFluidHandler> fluidCapability;

    @Inject(method = "addBehaviours", at = @At("RETURN"), remap = false)
    public void onAddBehaviours(List<BlockEntityBehaviour> behaviours, CallbackInfo ci) { 
        int count = Config.BASIN_TANK_FLUID_COUNT.get();
        int capacity = Config.BASIN_TANK_CAPACITY.get();

        BasinBlockEntity self = (BasinBlockEntity) (Object) this;

        self.inputTank = (new SmartFluidTankBehaviour(SmartFluidTankBehaviour.INPUT, self, count, capacity, true)).whenFluidUpdates(() -> contentsChanged = true);
        this.outputTank = (new SmartFluidTankBehaviour(SmartFluidTankBehaviour.OUTPUT, self, count, capacity, true)).whenFluidUpdates(() -> contentsChanged = true).forbidInsertion();
        behaviours.add(self.inputTank);
        behaviours.add(this.outputTank);
        this.fluidCapability = LazyOptional.of(() -> {
            LazyOptional<? extends IFluidHandler> inputCap = self.inputTank.getCapability();
            LazyOptional<? extends IFluidHandler> outputCap = this.outputTank.getCapability();
            return new CombinedTankWrapper(new IFluidHandler[]{(IFluidHandler)outputCap.orElse(null), (IFluidHandler)inputCap.orElse(null)});
        });
    }
}
