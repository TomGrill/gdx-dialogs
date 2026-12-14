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

import org.robovm.apple.uikit.UIAlertAction;
import org.robovm.apple.uikit.UIAlertActionStyle;
import org.robovm.apple.uikit.UIAlertController;
import org.robovm.apple.uikit.UIAlertControllerStyle;
import org.robovm.objc.block.VoidBlock1;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Array;

import de.tomgrill.gdxdialogs.core.GDXDialogsVars;
import de.tomgrill.gdxdialogs.core.dialogs.GDXButtonDialog;
import de.tomgrill.gdxdialogs.core.listener.ButtonClickListener;

public class IOSGDXButtonDialog implements GDXButtonDialog {

	private UIAlertController alertController;

	private String title = "";
	private String message = "";

	private ButtonClickListener listener;

	private Array<CharSequence> labels = new Array<CharSequence>();

	public IOSGDXButtonDialog() {
	}

	@Override
	public GDXButtonDialog setCancelable(boolean cancelable) {
		return this;
	}

	@Override
	public GDXButtonDialog show() {
		if (alertController == null) {
			throw new RuntimeException(GDXButtonDialog.class.getSimpleName() + " has not been build. Use build() before show().");
		}
		Gdx.app.debug(GDXDialogsVars.LOG_TAG, IOSGDXButtonDialog.class.getSimpleName() + " now shown.");
		IOSAlertPresenter.present(alertController);
		return this;
	}

	@Override
	public GDXButtonDialog dismiss() {
		if (alertController == null) {
			throw new RuntimeException(GDXButtonDialog.class.getSimpleName() + " has not been build. Use build() before show().");
		}
		Gdx.app.debug(GDXDialogsVars.LOG_TAG, IOSGDXButtonDialog.class.getSimpleName() + " dismissed.");
		IOSAlertPresenter.dismiss(alertController);
		return this;
	}

	@Override
	public GDXButtonDialog setClickListener(ButtonClickListener listener) {
		this.listener = listener;
		return this;
	}

	@Override
	public GDXButtonDialog addButton(CharSequence label) {
		if (labels.size >= 3) {
			throw new RuntimeException("You can only have up to three buttons added.");
		}
		labels.add(label);
		return this;
	}

	private void performClickOnButton(final int buttonNr) {
		if (listener != null) {
			Gdx.app.postRunnable(new Runnable() {
				@Override
				public void run() {
					listener.click(buttonNr);
				}
			});
		}
	}

	@Override
	public GDXButtonDialog build() {
		alertController = new UIAlertController(title, message, UIAlertControllerStyle.Alert);

		// The buttons in the order they were added: the button number given to the listener is that order
		for (int i = 0; i < labels.size; i++) {
			final int buttonNr = i;
			alertController.addAction(new UIAlertAction(labels.get(i).toString(), UIAlertActionStyle.Default,
					new VoidBlock1<UIAlertAction>() {
						@Override
						public void invoke(UIAlertAction action) {
							performClickOnButton(buttonNr);
						}
					}));
		}

		return this;
	}

	@Override
	public GDXButtonDialog setMessage(CharSequence message) {
		this.message = (String) message;
		return this;
	}

	@Override
	public GDXButtonDialog setTitle(CharSequence title) {
		this.title = (String) title;
		return this;
	}

}
