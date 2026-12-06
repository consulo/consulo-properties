/*
 * Copyright 2000-2009 JetBrains s.r.o.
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

/*
 * @author max
 */
package com.intellij.lang.properties.structureView;

import com.intellij.lang.properties.PropertiesLanguage;
import com.intellij.lang.properties.editor.ChangeGroupSeparatorActionGroup;
import com.intellij.lang.properties.psi.impl.PropertiesFileImpl;
import consulo.annotation.component.ExtensionImpl;
import consulo.codeEditor.Editor;
import consulo.fileEditor.structureView.StructureViewBuilder;
import consulo.fileEditor.structureView.StructureViewFactory;
import consulo.fileEditor.structureView.StructureViewModel;
import consulo.fileEditor.structureView.TreeBasedStructureViewBuilder;
import consulo.language.Language;
import consulo.language.editor.structureView.PsiStructureViewFactory;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.virtualFileSystem.VirtualFile;
import org.jspecify.annotations.Nullable;

@ExtensionImpl
public class PropertiesStructureViewBuilderFactory implements PsiStructureViewFactory {
    @Override
    public StructureViewBuilder getStructureViewBuilder(PsiFile psiFile) {
        return new TreeBasedStructureViewBuilder() {
            @Override
            public StructureViewModel createStructureViewModel(@Nullable Editor editor) {
                return new PropertiesFileStructureViewModel((PropertiesFileImpl) psiFile);
            }

            @Override
            protected void customizeStructureView(StructureViewFactory.Builder builder, StructureViewModel model) {
                ChangeGroupSeparatorActionGroup.addTo(builder, (PropertiesFileStructureViewModel) model);
                builder.addDataProvider(sink -> {
                    sink.set(VirtualFile.KEY, psiFile.getVirtualFile());
                    sink.set(PsiElement.KEY, psiFile);
                });
            }
        };
    }

    @Override
    public Language getLanguage() {
        return PropertiesLanguage.INSTANCE;
    }
}
