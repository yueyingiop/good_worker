package com.yueyingiop.goodworker.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;

@Mixin(Screen.class)
public interface IScreenInvoker {
    @Invoker("addRenderableWidget")
    <T extends GuiEventListener & NarratableEntry> T invokeAddRenderableWidget(T widget);

    @Invoker("removeWidget")
    void invokeRemoveWidget(GuiEventListener widget);
}
