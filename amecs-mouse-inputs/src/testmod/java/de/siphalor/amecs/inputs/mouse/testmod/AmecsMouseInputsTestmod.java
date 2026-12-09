/*
 * Copyright 2019 Siphalor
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

package de.siphalor.amecs.inputs.mouse.testmod;

import de.siphalor.amecs.inputs.mouse.api.AmecsMouseInputs;
import de.siphalor.amecs.priority_key_mappings.api.AmecsPriorityKeyMapping;
import net.fabricmc.api.ClientModInitializer;
//- import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

public class AmecsMouseInputsTestmod implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		//# if MC_VERSION_NUMBER >= 260100
		KeyMappingHelper.registerKeyMapping(new DebugKeyBinding("amecs_mouse_inputs_test"));
		//# else
		//- KeyBindingHelper.registerKeyBinding(new DebugKeyBinding("amecs_mouse_inputs_test"));
		//# end
	}

	private static class DebugKeyBinding extends KeyMapping implements AmecsPriorityKeyMapping {
		public DebugKeyBinding(String name) {
			super(
					name,
					InputConstants.Type.MOUSE,
					AmecsMouseInputs.SCROLL_UP,
					//# if MC_VERSION_NUMBER >= 12109
					KeyMapping.Category.MISC
					//# else
					//- "key.categories.misc"
					//# end
			);
		}

		//# if MC_VERSION_NUMBER >= 11500
		@Override
		public void setDown(boolean down) {
			if (down) {
				System.out.println("Debug triggered down");
			}
		}
		//# end

		@Override
		public boolean onPressedPriority() {
			System.out.println("Debug triggered priority");
			return true;
		}
	}
}
