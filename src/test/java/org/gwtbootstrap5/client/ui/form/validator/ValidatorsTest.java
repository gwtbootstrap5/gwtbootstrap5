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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.google.gwt.editor.client.EditorError;
import com.google.gwtmockito.GwtMockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the validators that don't touch the DOM; they run on the plain JVM.
 *
 * @author Steven Jardine
 */
@ExtendWith(GwtMockitoExtension.class)
public class ValidatorsTest {

    /**
     * Test the {@link BlankValidator} class.
     */
    @Test
    public void testBlankValidator() {
        BlankValidator<String> v = new BlankValidator<>();
        List<EditorError> errors = v.validate(null, null);
        assertFalse(errors.isEmpty());
        errors = v.validate(null, "");
        assertFalse(errors.isEmpty());
        errors = v.validate(null, "Test");
        assertTrue(errors.isEmpty());

        BlankValidator<Date> dv = new BlankValidator<>();
        errors = dv.validate(null, null);
        assertFalse(errors.isEmpty());
        errors = dv.validate(null, new Date());
        assertTrue(errors.isEmpty());
    }

    /**
     * Test the {@link DecimalMaxValidator} class.
     */
    @Test
    public void testDecimalMaxValidator() {
        DecimalMaxValidator<Double> v = new DecimalMaxValidator<>(1.25);
        List<EditorError> errors = v.validate(null, null);
        assertTrue(errors.isEmpty());
        errors = v.validate(null, -2.0);
        assertTrue(errors.isEmpty());
        errors = v.validate(null, 0.0);
        assertTrue(errors.isEmpty());
        errors = v.validate(null, 1.25);
        assertTrue(errors.isEmpty());
        errors = v.validate(null, 2.0);
        assertFalse(errors.isEmpty());
    }

    /**
     * Test the {@link DecimalMinValidator} class.
     */
    @Test
    public void testDecimalMinValidator() {
        DecimalMinValidator<Float> v = new DecimalMinValidator<>(1.25f);
        List<EditorError> errors = v.validate(null, null);
        assertTrue(errors.isEmpty());
        errors = v.validate(null, -2.0f);
        assertFalse(errors.isEmpty());
        errors = v.validate(null, 0.0f);
        assertFalse(errors.isEmpty());
        errors = v.validate(null, 1.25f);
        assertTrue(errors.isEmpty());
        errors = v.validate(null, 2.0f);
        assertTrue(errors.isEmpty());
    }

    /**
     * Test the {@link FutureValidator} class.
     */
    @Test
    public void testFutureValidator() {
        FutureValidator v = new FutureValidator();
        List<EditorError> errors = v.validate(null, null);
        assertTrue(errors.isEmpty());

        long now = new Date().getTime();
        // One minute ago.
        errors = v.validate(null, new Date(now - (60 * 1000)));
        assertFalse(errors.isEmpty());
        // One minute from now.
        errors = v.validate(null, new Date(now + (60 * 1000)));
        assertTrue(errors.isEmpty());
    }

    /**
     * Test the {@link PastValidator} class.
     */
    @Test
    public void testPastValidator() {
        PastValidator v = new PastValidator();
        List<EditorError> errors = v.validate(null, null);
        assertTrue(errors.isEmpty());

        long now = new Date().getTime();
        // One minute ago.
        errors = v.validate(null, new Date(now - (60 * 1000)));
        assertTrue(errors.isEmpty());
        // One minute from now.
        errors = v.validate(null, new Date(now + (60 * 1000)));
        assertFalse(errors.isEmpty());
    }

    /**
     * Test the {@link RegExValidator} class.
     */
    @Test
    public void testRegExValidator() {
        String pattern = "^\\d{3}-\\d{3}-\\d{4}(\\sx\\d{1,5})?$";
        RegExValidator v = new RegExValidator(pattern);
        List<EditorError> errors = v.validate(null, null);
        assertTrue(errors.isEmpty());
        errors = v.validate(null, "");
        assertFalse(errors.isEmpty());
        errors = v.validate(null, "123-123-1234");
        assertTrue(errors.isEmpty());
        errors = v.validate(null, "123-123-1234 x111");
        assertTrue(errors.isEmpty());
        errors = v.validate(null, "123-123-1234 x123456");
        assertFalse(errors.isEmpty());
        errors = v.validate(null, "123-123-1a34");
        assertFalse(errors.isEmpty());
    }

    /**
     * Test the {@link SizeValidator} class.
     */
    @Test
    public void testSizeValidator() {
        SizeValidator<String> sv = new SizeValidator<>(5, 10);
        List<EditorError> errors = sv.validate(null, null);
        assertFalse(errors.isEmpty());

        errors = sv.validate(null, "1234");
        assertFalse(errors.isEmpty());
        errors = sv.validate(null, "12345");
        assertTrue(errors.isEmpty());
        errors = sv.validate(null, "123456");
        assertTrue(errors.isEmpty());
        errors = sv.validate(null, "1234567");
        assertTrue(errors.isEmpty());
        errors = sv.validate(null, "12345678");
        assertTrue(errors.isEmpty());
        errors = sv.validate(null, "123456789");
        assertTrue(errors.isEmpty());
        errors = sv.validate(null, "1234567890");
        assertTrue(errors.isEmpty());
        errors = sv.validate(null, "12345678901");
        assertFalse(errors.isEmpty());

        SizeValidator<Collection<String>> cv = new SizeValidator<>(0, 1);
        errors = cv.validate(null, null);
        assertTrue(errors.isEmpty());

        errors = cv.validate(null, new ArrayList<>());
        assertTrue(errors.isEmpty());
        errors = cv.validate(null, List.of("test"));
        assertTrue(errors.isEmpty());
        errors = cv.validate(null, Arrays.asList("1", "2"));
        assertFalse(errors.isEmpty());

        SizeValidator<String[]> av = new SizeValidator<>(2, 4);
        errors = av.validate(null, null);
        assertFalse(errors.isEmpty());
        errors = av.validate(null, new String[0]);
        assertFalse(errors.isEmpty());
        errors = av.validate(null, new String[] { "1" });
        assertFalse(errors.isEmpty());
        errors = av.validate(null, new String[] { "1", "2" });
        assertTrue(errors.isEmpty());
        errors = av.validate(null, new String[] { "1", "2" });
        assertTrue(errors.isEmpty());
        errors = av.validate(null, new String[] { "1", "2", "3" });
        assertTrue(errors.isEmpty());
        errors = av.validate(null, new String[] { "1", "2", "3", "4" });
        assertTrue(errors.isEmpty());
        errors = av.validate(null, new String[] { "1", "2", "3", "4", "5" });
        assertFalse(errors.isEmpty());

        SizeValidator<Map<String, String>> mv = new SizeValidator<>(3, 20);
        errors = mv.validate(null, null);
        assertFalse(errors.isEmpty());

        Map<String, String> map = new HashMap<>();
        for (int count = 1; count <= 25; count++) {
            map.put(Integer.toString(count), Integer.toString(count));
            errors = mv.validate(null, map);
            if (count < 3 || count > 20) {
                assertFalse(errors.isEmpty());
            } else {
                assertTrue(errors.isEmpty());
            }
        }
    }

}
