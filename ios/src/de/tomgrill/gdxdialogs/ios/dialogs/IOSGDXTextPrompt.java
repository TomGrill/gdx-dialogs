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

import org.robovm.apple.foundation.NSRange;
import org.robovm.apple.uikit.UIAlertAction;
import org.robovm.apple.uikit.UIAlertActionStyle;
import org.robovm.apple.uikit.UIAlertController;
import org.robovm.apple.uikit.UIAlertControllerStyle;
import org.robovm.apple.uikit.UITextField;
import org.robovm.apple.uikit.UITextFieldDelegateAdapter;
import org.robovm.objc.block.VoidBlock1;
import org.robovm.rt.bro.annotation.ByVal;

import com.badlogic.gdx.Gdx;

import de.tomgrill.gdxdialogs.core.GDXDialogsVars;
import de.tomgrill.gdxdialogs.core.dialogs.GDXTextPrompt;
import de.tomgrill.gdxdialogs.core.listener.TextPromptListener;

public class IOSGDXTextPrompt implements GDXTextPrompt {

	private String message = "";
	private String title = "";
	private String value = "";
	private String cancelLabel = "";
	private String confirmLabel = "";

	private TextPromptListener listener;

	private UIAlertController alertController;

	private int maxLength = 16;

	private boolean secureTextEntry = false;

	public IOSGDXTextPrompt() {
	}

	@Override
	public GDXTextPrompt show() {
		if (alertController == null) {
			throw new RuntimeException(GDXTextPrompt.class.getSimpleName() + " has not been build. Use build() before show().");
		}
		Gdx.app.debug(GDXDialogsVars.LOG_TAG, IOSGDXTextPrompt.class.getSimpleName() + " now shown.");
		IOSAlertPresenter.present(alertController);
		return this;
	}

	@Override
	public GDXTextPrompt build() {
		final UIAlertController controller = new UIAlertController(title, message, UIAlertControllerStyle.Alert);

		controller.addTextField(new VoidBlock1<UITextField>() {
			@Override
			public void invoke(UITextField textField) {
				textField.setText(value.length() > maxLength ? value.substring(0, maxLength) : value);
				textField.setSecureTextEntry(secureTextEntry);
				textField.setDelegate(new UITextFieldDelegateAdapter() {
					@Override
					public boolean shouldChangeCharacters(UITextField textField, @ByVal NSRange range, String additionalText) {
						String text = textField.getText();
						int currentLength = text == null ? 0 : text.length();
						return currentLength - (int) range.getLength() + additionalText.length() <= maxLength;
					}
				});
			}
		});

		controller.addAction(new UIAlertAction(cancelLabel, UIAlertActionStyle.Cancel, new VoidBlock1<UIAlertAction>() {
			@Override
			public void invoke(UIAlertAction action) {
				if (listener != null) {
					Gdx.app.postRunnable(new Runnable() {
						@Override
						public void run() {
							listener.cancel();
						}
					});
				}
			}
		}));

		controller.addAction(new UIAlertAction(confirmLabel, UIAlertActionStyle.Default, new VoidBlock1<UIAlertAction>() {
			@Override
			public void invoke(UIAlertAction action) {
				if (listener != null) {
					String text = controller.getTextFields().get(0).getText();
					final String result = text == null ? "" : text;
					Gdx.app.postRunnable(new Runnable() {
						@Override
						public void run() {
							listener.confirm(result);
						}
					});
				}
			}
		}));

		alertController = controller;
		return this;
	}

	@Override
	public GDXTextPrompt setTitle(CharSequence title) {
		this.title = (String) title;
		return this;
	}

	@Override
	public GDXTextPrompt setMaxLength(int maxLength) {
		if (maxLength < 1) {
			throw new RuntimeException("Char limit must be >= 1");
		}
		this.maxLength = maxLength;
		return this;
	}

	@Override
	public GDXTextPrompt setMessage(CharSequence message) {
		this.message = (String) message;
		return this;
	}

	@Override
	public GDXTextPrompt setValue(CharSequence inputTip) {
		this.value = inputTip == null ? "" : inputTip.toString();
		return this;
	}

	@Override
	public GDXTextPrompt setCancelButtonLabel(CharSequence label) {
		this.cancelLabel = (String) label;
		return this;
	}

	@Override
	public GDXTextPrompt setConfirmButtonLabel(CharSequence label) {
		this.confirmLabel = (String) label;
		return this;
	}

	@Override
	public GDXTextPrompt setTextPromptListener(TextPromptListener listener) {
		this.listener = listener;
		return this;
	}

	@Override
	public GDXTextPrompt setInputType(InputType inputType) {
		secureTextEntry = inputType == InputType.PASSWORD;
		return this;
	}

	@Override
	public GDXTextPrompt dismiss() {
		if (alertController == null) {
			throw new RuntimeException(GDXTextPrompt.class.getSimpleName() + " has not been build. Use build() before dismiss().");
		}
		Gdx.app.debug(GDXDialogsVars.LOG_TAG, IOSGDXTextPrompt.class.getSimpleName() + " dismissed.");
		IOSAlertPresenter.dismiss(alertController);
		return this;
	}

}
