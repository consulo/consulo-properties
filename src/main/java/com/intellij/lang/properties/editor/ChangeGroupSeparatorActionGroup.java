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
package com.intellij.lang.properties.editor;

import com.intellij.lang.properties.structureView.GroupByWordPrefixes;
import consulo.fileEditor.structureView.StructureView;
import consulo.fileEditor.structureView.StructureViewFactory;
import consulo.localize.LocalizeValue;
import consulo.properties.localize.PropertiesLocalize;
import consulo.ui.InputBoxBuilder;
import consulo.ui.UIAccess;
import consulo.ui.annotation.RequiredUIAccess;
import consulo.ui.ex.action.ActionGroup;
import consulo.ui.ex.action.AnAction;
import consulo.ui.ex.action.AnActionEvent;
import consulo.ui.ex.action.AnActionWithSyncUpdate;
import consulo.ui.ex.action.DumbAwareAction;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Chooses the separator the keys of the properties are grouped by.
 *
 * @author cdr
 */
public class ChangeGroupSeparatorActionGroup extends ActionGroup implements AnActionWithSyncUpdate {
    private final PropertiesGroupingStructureViewModel myModel;
    private final Set<String> mySeparators = new LinkedHashSet<>(List.of(".", "_", "/"));

    private ChangeGroupSeparatorActionGroup(PropertiesGroupingStructureViewModel model) {
        super(LocalizeValue.empty(), true);
        myModel = model;
        mySeparators.add(model.getSeparator());
    }

    public static void addTo(StructureViewFactory.Builder builder, PropertiesGroupingStructureViewModel model) {
        builder.addGroupByAction(new ChangeGroupSeparatorActionGroup(model)).helpId("editing.propertyFile.bundleEditor");
    }

    @Override
    public void update(AnActionEvent e) {
        e.getPresentation().setText(PropertiesLocalize.changeGroupSeparatorActionName(getText(myModel.getSeparator())));
    }

    @Override
    public boolean displayTextInToolbar() {
        return true;
    }

    @Override
    public AnAction[] getChildren(@Nullable AnActionEvent e) {
        List<AnAction> actions = new ArrayList<>();
        for (String separator : mySeparators) {
            if (!separator.equals(myModel.getSeparator())) {
                actions.add(new SetSeparatorAction(separator));
            }
        }
        actions.add(new SelectSeparatorAction());
        return actions.toArray(AnAction.EMPTY_ARRAY);
    }

    // a single underscore is a mnemonic
    private static String getText(String separator) {
        return separator.replace("_", "__");
    }

    @RequiredUIAccess
    private void setSeparator(StructureView view, String separator) {
        mySeparators.add(separator);
        myModel.setSeparator(separator);
        view.setActionActive(GroupByWordPrefixes.ID, true);
    }

    private class SetSeparatorAction extends DumbAwareAction {
        private final String mySeparator;

        private SetSeparatorAction(String separator) {
            super(LocalizeValue.of(getText(separator)));
            mySeparator = separator;
        }

        @Override
        @RequiredUIAccess
        public void actionPerformed(AnActionEvent e) {
            setSeparator(e.getRequiredData(StructureView.KEY), mySeparator);
        }
    }

    private class SelectSeparatorAction extends DumbAwareAction {
        private SelectSeparatorAction() {
            super(PropertiesLocalize.selectSeparatorActionWithEmptySeparatorName());
        }

        @Override
        @RequiredUIAccess
        public void actionPerformed(AnActionEvent e) {
            StructureView view = e.getRequiredData(StructureView.KEY);
            InputBoxBuilder.text()
                .title(PropertiesLocalize.selectPropertySeparatorDialogTitle())
                .text(PropertiesLocalize.selectPropertySeparatorDialogText())
                .value(myModel.getSeparator())
                .asQuestion()
                .showAsync(view.getUIComponent())
                .whenCompleteAsync((separator, error) -> {
                    if (error == null && !separator.isEmpty()) {
                        setSeparator(view, separator);
                    }
                }, UIAccess.current());
        }
    }
}
