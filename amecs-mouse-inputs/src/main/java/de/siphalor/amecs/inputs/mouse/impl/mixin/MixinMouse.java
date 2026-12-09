/*
 * Copyright 2020 Siphalor
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package de.siphalor.amecs.inputs.mouse.impl.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import de.siphalor.amecs.inputs.mouse.impl.AmecsMouseInputsModule;
import de.siphalor.amecs.inputs.mouse.impl.AmecsMouseInputsToPriorityProxy;
import de.siphalor.amecs.inputs.mouse.impl.IMouse;
import de.siphalor.amecs.inputs.mouse.impl.ScrollAccumulator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.Screen;
//# if MC_VERSION_NUMBER >= 12100
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
//# else
//- import net.minecraft.client.gui.screens.controls.ControlsScreen;
//- import net.minecraft.client.gui.screens.controls.KeyBindsScreen;
//# end
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;

// TODO: Fix the priority when Mixin 0.8 is a thing and try again (-> MaLiLib causes incompatibilities)
@Environment(EnvType.CLIENT)
@Mixin(value = MouseHandler.class, priority = -2000)
public class MixinMouse implements IMouse {
	@Shadow
	@Final
	private Minecraft minecraft;

	//# if MC_VERSION_NUMBER >= 12002
	@Unique
	private final ScrollAccumulator scrollAccumulatorX = new ScrollAccumulator();
	//# end

	@Unique
	private final ScrollAccumulator scrollAccumulatorY = new ScrollAccumulator();

	@Unique
	private boolean mouseScrolled_eventUsed;

	@Override
	public boolean amecs$getMouseScrolledEventUsed() {
		return mouseScrolled_eventUsed;
	}

	@Inject(method = "onScroll", at = @At(
			//# if MC_VERSION_NUMBER >= 260200
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/Gui;overlay()Lnet/minecraft/client/gui/screens/Overlay;",
			//# else
			//- value = "FIELD",
			//- target = "Lnet/minecraft/client/Minecraft;screen:Lnet/minecraft/client/gui/screens/Screen;",
			//# end
			ordinal = 0
	), locals = LocalCapture.CAPTURE_FAILHARD, cancellable = true)
	//# if MC_VERSION_NUMBER >= 12002
	private void onMouseScroll(
			long window,
			double rawX,
			double rawY,
			CallbackInfo callbackInfo,
			boolean discreteScroll,
			double sensitivity,
			double scrollDeltaX,
			double scrollDeltaY,
			@Share("scrollAmountX") LocalIntRef scrollAmountX,
			@Share("scrollAmountY") LocalIntRef scrollAmountY
	) {
		scrollAmountX.set(scrollAccumulatorX.accumulate(scrollDeltaX));
	//# else
	//- private void onMouseScroll(
	//- 		long window,
	//- 		double rawX,
	//- 		double rawY,
	//- 		CallbackInfo callbackInfo,
	//- 		double scrollDeltaY,
	//- 		@Share("scrollAmountY") LocalIntRef scrollAmountY
	//- ) {
	//# end
		scrollAmountY.set(scrollAccumulatorY.accumulate(scrollDeltaY));

		InputConstants.Key keyCodeY = AmecsMouseInputsModule.getKeyFromVerticalScroll(scrollAmountY.get());
		//# if MC_VERSION_NUMBER >= 12002
		InputConstants.Key keyCodeX = AmecsMouseInputsModule.getKeyFromHorizontalScroll(scrollAmountX.get());
		InputConstants.Key primaryKeyCode = keyCodeY != null ? keyCodeY : keyCodeX;
		//# else
		//- InputConstants.Key primaryKeyCode = keyCodeY;
		//# end

		// check if we have scroll input for the options screen
		//# if MC_VERSION_NUMBER >= 260200
		if (primaryKeyCode != null && minecraft.gui.screen() instanceof KeyBindsScreen) {
			//# elif MC_VERSION_NUMBER >= 11800
			//- if (minecraft.screen instanceof KeyBindsScreen) {
			//# else
			//- if (minecraft.screen instanceof ControlsScreen) {
			//# end
			if (handleScrollInKeybindsScreen(callbackInfo, primaryKeyCode)) return;
		}

		if (AmecsMouseInputsModule.PRIORITY_MODULE_PRESENT) {
			if (keyCodeY != null && handlePriorityScrollKey(keyCodeY, scrollAmountY.get())) {
				callbackInfo.cancel();
			}
			//# if MC_VERSION_NUMBER >= 12002
			if (keyCodeX != null && handlePriorityScrollKey(keyCodeX, scrollAmountX.get())) {
				callbackInfo.cancel();
			}
			//# end
		}
	}

	@Unique
	private boolean handlePriorityScrollKey(@NotNull InputConstants.Key key, int amount) {
		boolean handled = false;
		amount = Math.abs(amount);
		while (amount > 0) {
			if (AmecsMouseInputsToPriorityProxy.onPressedPriority(key)) {
				handled = true;
			}
			AmecsMouseInputsToPriorityProxy.onReleasedPriority(key);
			amount--;
		}
		return handled;
	}

	@Unique
	private boolean handleScrollInKeybindsScreen(CallbackInfo callbackInfo, InputConstants.Key primaryKeyCode) {
		//# if MC_VERSION_NUMBER >= 260200
		Screen screen = minecraft.gui.screen();
		//# else
		//- Screen screen = minecraft.screen;
		//# end
		assert screen != null;
		//# if MC_VERSION_NUMBER >= 11800
		KeyMapping focusedBinding = ((KeyBindsScreen) screen).selectedKey;
		//# else
		//- KeyMapping focusedBinding = ((ControlsScreen) minecraft.screen).selectedKey;
		//# end
		if (focusedBinding != null) {
			// This is a bit hacky, but the easiest way out
			// If the selected binding != null, the mouse x and y will always be ignored - so we can just pass anything
			//# if MC_VERSION_NUMBER >= 12109
			screen.mouseClicked(
					new MouseButtonEvent(0D, 0D, new MouseButtonInfo(primaryKeyCode.getValue(), 0)),
					true
			);
			//# else
			//- screen.mouseClicked(-1, -1, primaryKeyCode.getValue());
			//# end
			//# if MC_VERSION_NUMBER >= 12002
			scrollAccumulatorX.clear();
			//# end
			scrollAccumulatorY.clear();
			callbackInfo.cancel();
			return true;
		}
		return false;
	}

	@Inject(
			method = "onScroll",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSpectator()Z", ordinal = 0)
	)
	//# if MC_VERSION_NUMBER >= 12002
	private void isSpectator_onMouseScroll(
			long window,
			double rawX,
			double rawY,
			CallbackInfo callbackInfo,
			@Local(ordinal = 3) double scrollDeltaX,
			@Local(ordinal = 4) double scrollDeltaY,
			@Share("scrollAmountX") LocalIntRef scrollAmountX,
			@Share("scrollAmountY") LocalIntRef scrollAmountY
	) {
	//# else
	//- private void isSpectator_onMouseScroll(
	//- 		long window,
	//- 		double rawX,
	//- 		double rawY,
	//- 		CallbackInfo callbackInfo,
	//- 		@Local(index = 7) double scrollDeltaY,
	//- 		@Share("scrollAmountY") LocalIntRef scrollAmountY
	//- ) {
	//# end
		//# if MC_VERSION_NUMBER >= 12002
		this.onScrollReceived(scrollAmountX.get(), scrollAmountY.get());
		//# else
		//- this.onScrollReceived(scrollAmountY.get());
		//# end
	}

	//# if MC_VERSION_NUMBER >= 12002
	@WrapOperation(method = "onScroll", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseScrolled(DDDD)Z"))
	private boolean onMouseScrolledScreen(
			Screen screen,
			double mouseX,
			double mouseY,
			double scrollDeltaX,
			double scrollDeltaY,
			Operation<Boolean> original,
			@Share("scrollAmountX") LocalIntRef scrollAmountX,
			@Share("scrollAmountY") LocalIntRef scrollAmountY
	) {
		Boolean handled = original.call(screen, mouseX, mouseY, scrollDeltaX, scrollDeltaY);
		return onMouseScrolledScreen(handled, scrollAmountX.get(), scrollAmountY.get());
	}
	//# else
	//- @WrapOperation(method = "onScroll", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseScrolled(DDD)Z"))
	//- private boolean onMouseScrolledScreen(
	//- 		Screen screen,
	//- 		double mouseX,
	//- 		double mouseY,
	//- 		double scrollDeltaY,
	//- 		Operation<Boolean> original,
	//- 		@Share("scrollAmountY") LocalIntRef scrollAmountY
	//- ) {
	//- 	Boolean handled = original.call(screen, mouseX, mouseY, scrollDeltaY);
	//- 	return onMouseScrolledScreen(handled, scrollAmountY.get());
	//- }
	//# end

	@Unique
	private boolean onMouseScrolledScreen(
			boolean handled,
			//# if MC_VERSION_NUMBER >= 12002
			int scrollAmountX,
			//# end
			int scrollAmountY
	) {
		this.mouseScrolled_eventUsed = handled;
		if (handled) {
			//# if MC_VERSION_NUMBER >= 12002
			scrollAccumulatorX.clear();
			//# end
			scrollAccumulatorY.clear();
			return true;
		}

		//# if MC_VERSION_NUMBER >= 12002
		this.onScrollReceived(scrollAmountX, scrollAmountY);
		//# else
		//- this.onScrollReceived(scrollAmountY);
		//# end
		return false;
	}

	@Unique
	//# if MC_VERSION_NUMBER >= 12002
	private void onScrollReceived(int scrollAmountX, int scrollAmountY) {
		InputConstants.Key keyCodeX = AmecsMouseInputsModule.getKeyFromHorizontalScroll(scrollAmountX);
		if (keyCodeX != null) {
			handleScrollKey(keyCodeX, scrollAmountX);
		}
	//# else
	//- private void onScrollReceived(int scrollAmountY) {
	//# end
		InputConstants.Key keyCodeY = AmecsMouseInputsModule.getKeyFromVerticalScroll(scrollAmountY);
		if (keyCodeY != null) {
			handleScrollKey(keyCodeY, scrollAmountY);
		}
	}

	@Unique
	private void handleScrollKey(@NotNull InputConstants.Key key, int amount) {
		KeyMapping.set(key, true);

		amount = Math.abs(amount);
		while (amount > 0) {
			KeyMapping.click(key);
			amount--;
		}

		KeyMapping.set(key, false);
	}
}
