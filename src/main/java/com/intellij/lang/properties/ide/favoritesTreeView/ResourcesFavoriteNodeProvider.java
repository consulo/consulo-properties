// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.lang.properties.ide.favoritesTreeView;

import com.intellij.lang.properties.ResourceBundle;
import com.intellij.lang.properties.ResourceBundleImpl;
import com.intellij.lang.properties.psi.PropertiesFile;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.bookmark.AbstractUrlFavoriteConverter;
import consulo.project.Project;
import jakarta.inject.Inject;
import org.jspecify.annotations.Nullable;

@ExtensionImpl
public class ResourcesFavoriteNodeProvider implements AbstractUrlFavoriteConverter {
    private final Project myProject;

    @Inject
    public ResourcesFavoriteNodeProvider(Project project) {
        myProject = project;
    }

    @Override
    public String getFavoriteTypeId() {
        return "resource_bundle";
    }

    @Override
    @RequiredReadAction
    public @Nullable Object createBookmarkContext(String url, @Nullable String moduleName) {
        ResourceBundle bundle = ResourceBundleImpl.createByUrl(url);
        // a bundle has no bookmark of its own, the first file stands for it
        PropertiesFile file = bundle == null || bundle.getPropertiesFiles(myProject).isEmpty()
            ? null
            : bundle.getDefaultPropertiesFile(myProject);
        return file == null ? null : file.getVirtualFile();
    }
}
