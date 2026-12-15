package org.gwtbootstrap5.client.ui.form.validator;

/*-
 * ==========================LICENSE_START===============================
 * GwtBootstrap5
 * ======================================================================
 * Copyright (C) 2023 - 2026 GwtBootstrap5
 * ======================================================================
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *      http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * ==========================LICENSE_END=================================
 */

import org.gwtbootstrap5.client.ui.BaseGwt;
import org.gwtbootstrap5.client.ui.TextBox;

import com.google.gwt.core.client.Scheduler;
import com.google.gwt.user.client.Command;

/**
 * Tests for the validators that need real widgets or the GWT scheduler.
 *
 * @author Steven Jardine
 */
public class ValidatorsGwt extends BaseGwt {

    /**
     * Test the {@link FieldMatchValidator} class.
     */
    public void testFieldMatchValidator() {
        TextBox field1 = new TextBox();
        TextBox field2 = new TextBox();

        field1.setValue("1234");
        field2.setValue(field1.getValue());
        field2.addValidator(new FieldMatchValidator<>(field1));
        assertTrue(field2.validate());

        field2.setValue("12345");
        assertFalse(field2.validate());
    }

    public void testGroupValidators() {
        final TextBox box1 = new TextBox();
        box1.setAllowBlank(false);
        final TextBox box2 = new TextBox();
        box2.setAllowBlank(false);
        final TextBox box3 = new TextBox();
        box3.setAllowBlank(false);

        assertFalse(box1.validate(false));
        assertFalse(box2.validate(false));
        assertFalse(box3.validate(false));

        GroupValidator validatorGroup = new GroupValidator();
        validatorGroup.add(box1);
        validatorGroup.add(box2);
        validatorGroup.add(box3);

        box1.setValue("box1");
        assertFalse(validatorGroup.validate(false));
        box2.setValue("box2");
        assertFalse(validatorGroup.validate(false));
        box3.setValue("box3");
        assertTrue(validatorGroup.validate(false));

        validatorGroup.addValidationChangedHandler(event -> {
            assertFalse(event.isValid());
            finishTest();
        });

        delayTestFinish(500);
        Scheduler.get().scheduleDeferred((Command) () -> box1.setValue("", true));

    }

}
