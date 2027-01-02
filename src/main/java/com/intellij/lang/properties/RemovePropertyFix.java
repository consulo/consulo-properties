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
package com.intellij.lang.properties;

import com.intellij.lang.properties.psi.Property;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.access.RequiredWriteAction;
import consulo.language.editor.FileModificationService;
import consulo.language.editor.inspection.LocalQuickFix;
import consulo.language.editor.inspection.ProblemDescriptor;
import consulo.language.psi.PsiFile;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import consulo.properties.localize.PropertiesLocalize;

/**
 * @author cdr
 */
class RemovePropertyFix implements LocalQuickFix {
    private final Property myProperty;

    public RemovePropertyFix(final Property origProperty) {
        myProperty = origProperty;
    }

    @Override
    public LocalizeValue getName() {
        return PropertiesLocalize.removePropertyIntentionText();
    }

    @Override
    @RequiredReadAction
    public boolean isAvailable(ProblemDescriptor descriptor) {
        PsiFile file = descriptor.getFile();
        return file.isValid()
            && myProperty.isValid()
            && myProperty.getManager().isInProject(myProperty);
    }

    @Override
    @RequiredWriteAction
    public void applyFix(Project project, ProblemDescriptor descriptor) {
        PsiFile file = descriptor.getFile();
        if (!FileModificationService.getInstance().prepareFileForWrite(file)) {
            return;
        }
        myProperty.delete();
    }

    @Override
    public boolean startInWriteAction() {
        return true;
    }
}
