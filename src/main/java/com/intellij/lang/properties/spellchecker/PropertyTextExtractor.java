/*
 * Copyright 2013-2026 consulo.io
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
 */
package com.intellij.lang.properties.spellchecker;

import com.intellij.lang.properties.PropertiesLanguage;
import com.intellij.lang.properties.parsing.PropertiesTokenTypes;
import com.intellij.lang.properties.psi.impl.PropertyValueImpl;
import consulo.annotation.component.ExtensionImpl;
import consulo.application.Application;
import consulo.document.util.TextRange;
import consulo.language.Language;
import consulo.language.psi.PsiComment;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiUtilCore;
import consulo.language.spellcheker.text.TextContent;
import consulo.language.spellcheker.text.TextContent.Exclusion;
import consulo.language.spellcheker.text.TextContent.TextDomain;
import consulo.language.spellcheker.text.TextContentBuilder;
import consulo.language.spellcheker.text.TextExtractor;
import consulo.language.spellcheker.text.util.EscapeUtils;
import consulo.language.spellcheker.text.util.HtmlUtils;
import consulo.language.spellcheker.text.util.PsiUtils;
import consulo.language.spellcheker.text.util.Text;
import consulo.util.collection.ContainerUtil;

import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static consulo.language.spellcheker.text.TextContent.TextDomain.COMMENTS;

@ExtensionImpl
public final class PropertyTextExtractor extends TextExtractor {

    private static final Pattern apostrophes = Pattern.compile("'(?=')");
    private static final Pattern continuationIndent = Pattern.compile("(?<=\n)[ \t]+");
    private static final Pattern trailingSlash = Pattern.compile("\\\\\n");

    @Override
    protected List<TextContent> buildTextContents(PsiElement root, Set<TextDomain> allowedDomains) {
        if (root instanceof PsiComment && allowedDomains.contains(COMMENTS)) {
            List<PsiElement> roots = PsiUtils.getNotSoDistantSimilarSiblings(root, e ->
                PropertiesTokenTypes.COMMENTS.contains(PsiUtilCore.getElementType(e)));
            return ContainerUtil.createMaybeSingletonList(
                TextContent.joinWithWhitespace('\n', ContainerUtil.mapNotNull(roots, c ->
                    TextContentBuilder.FromPsi.removingIndents(" \t#!").build(c, COMMENTS))));
        }
        if (root instanceof PropertyValueImpl propertyValue && allowedDomains.contains(TextDomain.PLAIN_TEXT)) {
            TextContent content = TextContent.builder().build(root, TextDomain.PLAIN_TEXT);
            if (content != null) {
                content = content.excludeRanges(ContainerUtil.map(Text.allOccurrences(apostrophes, content), Exclusion::exclude));
                content = content.excludeRanges(ContainerUtil.map(Text.allOccurrences(continuationIndent, content), Exclusion::exclude));
                content = content.excludeRanges(ContainerUtil.map(Text.allOccurrences(trailingSlash, content), Exclusion::exclude));
                content = EscapeUtils.replaceBackslashEscapedWhitespace(content);
                content = EscapeUtils.replaceBackslashEscapedWhitespace(content, 'r');
                for (MnemonicsTokenizer tokenizer : Application.get().getExtensionList(MnemonicsTokenizer.class)) {
                    if (tokenizer.hasMnemonics(content.toString())) {
                        Set<Character> ignoredChars = tokenizer.ignoredCharacters(propertyValue);
                        if (ignoredChars.isEmpty()) {
                            continue;
                        }
                        Pattern ignoredCharactersPattern = Pattern.compile(
                            "[" +
                                ignoredChars.stream()
                                    .map(String::valueOf)
                                    .collect(Collectors.joining()) +
                                "]"
                        );
                        content = content.excludeRanges(ContainerUtil.map(Text.allOccurrences(ignoredCharactersPattern, content), Exclusion::exclude));
                        break;
                    }
                }
            }

            while (content != null) {
                String str = content.toString();
                int start = str.indexOf("{");
                if (start < 0) {
                    break;
                }

                int nesting = 1;
                int end = start + 1;
                while (end < str.length()) {
                    if (str.charAt(end) == '}' && --nesting == 0) {
                        end++;
                        break;
                    }
                    if (str.charAt(end) == '{') {
                        nesting++;
                    }
                    end++;
                }
                content = content.markUnknown(new TextRange(start, end));
            }
            return HtmlUtils.excludeHtml(content);
        }
        return List.of();
    }

    @Override
    public Language getLanguage() {
        return PropertiesLanguage.INSTANCE;
    }
}
