/*******************************************************************************
 * Copyright 2015 See AUTHORS file.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 ******************************************************************************/

package de.tomgrill.gdxdialogs.ios.dialogs;

import org.robovm.apple.uikit.UIAlertController;
import org.robovm.apple.uikit.UIViewController;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.iosrobovm.IOSApplication;

/**
 * Presents and dismisses a {@link UIAlertController} from the view controller of the libGDX application.
 * <p>
 * The dialogs used UIAlertView before. iOS refuses UIAlertView in apps that use UIScene: it throws
 * NSObjectNotAvailableException ("UIAlertView is deprecated and unavailable for UIScene based applications").
 * UIAlertController works with and without scenes (iOS 8 and later).
 */
final class IOSAlertPresenter {

	private IOSAlertPresenter() {
	}

	static void present(UIAlertController alertController) {
		UIViewController viewController = ((IOSApplication) Gdx.app).getUIViewController();
		// Present from the top: another dialog may be open
		while (viewController.getPresentedViewController() != null) {
			viewController = viewController.getPresentedViewController();
		}
		viewController.presentViewController(alertController, true, null);
	}

	static void dismiss(UIAlertController alertController) {
		if (alertController.getPresentingViewController() != null) {
			alertController.dismissViewController(true, null);
		}
	}
}
