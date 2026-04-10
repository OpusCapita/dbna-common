package com.opuscapita.dbna.common.container;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class DynamicFieldsTest {

    @Test
    void shouldReturnFirstMatchingTagValueWhenDuplicatesExist() {
        DynamicFields dynamicFields = new DynamicFields();
        dynamicFields.add(new TagValue("docType", "invoice"));
        dynamicFields.add(new TagValue("docType", "credit-note"));

        assertEquals("invoice", dynamicFields.getValue("docType"));
    }

    @Test
    void shouldReturnNullWhenTagDoesNotExist() {
        DynamicFields dynamicFields = new DynamicFields();
        dynamicFields.add(new TagValue("a", "b"));

        assertNull(dynamicFields.getValue("missing"));
    }

    @Test
    void shouldReplaceBackingListUsingSetter() {
        DynamicFields dynamicFields = new DynamicFields();
        ArrayList<TagValue> replacement = new ArrayList<>();
        replacement.add(new TagValue("k1", "v1"));

        dynamicFields.setList(replacement);

        assertSame(replacement, dynamicFields.getList());
        assertEquals("v1", dynamicFields.getValue("k1"));
    }

    @Test
    void shouldSupportTagValueMutations() {
        TagValue tagValue = new TagValue("k", "v");

        tagValue.setTag("k2");
        tagValue.setValue("v2");

        assertEquals("k2", tagValue.getTag());
        assertEquals("v2", tagValue.getValue());
    }
}

