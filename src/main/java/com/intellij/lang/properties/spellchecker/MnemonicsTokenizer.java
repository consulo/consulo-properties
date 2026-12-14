// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.lang.properties.spellchecker;

import com.intellij.lang.properties.psi.impl.PropertyValueImpl;
import consulo.annotation.component.ComponentScope;
import consulo.annotation.component.ExtensionAPI;
import consulo.language.spellcheker.tokenizer.TokenConsumer;

import java.util.Set;

@ExtensionAPI(ComponentScope.APPLICATION)
public interface MnemonicsTokenizer {
    boolean hasMnemonics(String propertyValue);

    void tokenize(PropertyValueImpl element, TokenConsumer consumer);

    /**
     * Use {@link #ignoredCharacters(PropertyValueImpl)} instead.
     */
    @Deprecated
    default Set<Character> ignoredCharacters() {
        return Set.of();
    }

    default Set<Character> ignoredCharacters(PropertyValueImpl element) {
        return ignoredCharacters();
    }
}
