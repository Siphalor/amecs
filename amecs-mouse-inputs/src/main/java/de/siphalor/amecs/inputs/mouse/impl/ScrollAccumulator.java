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

package de.siphalor.amecs.inputs.mouse.impl;

public class ScrollAccumulator {
	private double amount;

	public int accumulate(double delta) {
		if (delta != 0 && (amount == 0D || Math.signum(amount) != Math.signum(delta))) {
			amount = delta;
		} else {
			amount += delta;
		}
		int wholes = (int) amount;
		amount -= wholes;
		return wholes;
	}

	public void clear() {
		amount = 0D;
	}
}
