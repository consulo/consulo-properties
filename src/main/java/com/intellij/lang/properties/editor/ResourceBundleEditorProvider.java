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

import org.jspecify.annotations.Nullable;
import consulo.ui.annotation.RequiredUIAccess;
import consulo.annotation.access.RequiredReadAction;
import consulo.application.concurrent.coroutine.ReadLock;
import consulo.util.concurrent.coroutine.Coroutine;
import consulo.fileEditor.FileEditorRequest;
import com.intellij.lang.properties.PropertiesUtil;
import com.intellij.lang.properties.ResourceBundle;
import com.intellij.lang.properties.psi.PropertiesFile;
import consulo.annotation.component.ExtensionImpl;
import consulo.application.Application;
import consulo.application.ApplicationManager;
import consulo.application.dumb.DumbAware;
import consulo.application.util.function.Computable;
import consulo.disposer.Disposer;
import consulo.fileEditor.FileEditor;
import consulo.fileEditor.FileEditorPolicy;
import consulo.fileEditor.FileEditorProvider;
import consulo.fileEditor.FileEditorState;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiManager;
import consulo.project.Project;
import consulo.util.lang.ref.SimpleReference;
import consulo.virtualFileSystem.VirtualFile;
import jakarta.inject.Inject;
import org.jdom.Element;


@ExtensionImpl
public class ResourceBundleEditorProvider implements FileEditorProvider<ResourceBundleEditorProvider.BundleRequest>, DumbAware {
    /**
     * The bundle to show, found in background.
     */
    public record BundleRequest(Project project, ResourceBundle resourceBundle) {
    }

    public static final ResourceBundleFileType RESOURCE_BUNDLE_FILE_TYPE = new ResourceBundleFileType();

    @Override
    @SuppressWarnings("NullAway")
    public Coroutine<FileEditorRequest<VirtualFile>, @Nullable BundleRequest> acceptAsync() {
        // the cheap check goes first and needs no lock: a binary file does not wait for a write action
        return FileEditorProvider.<FileEditorRequest<VirtualFile>>acceptIf(request -> {
                VirtualFile file = request.file();
                return file instanceof ResourceBundleAsVirtualFile || !file.getFileType().isBinary() ? request : null;
            })
            .then(ReadLock.apply(ResourceBundleEditorProvider::findBundle));
    }

    @RequiredReadAction
    private static @Nullable BundleRequest findBundle(@Nullable FileEditorRequest<VirtualFile> request) {
        if (request == null) {
            return null;
        }
        Project project = request.project();
        VirtualFile file = request.file();
        if (file instanceof ResourceBundleAsVirtualFile bundleFile) {
            return new BundleRequest(project, bundleFile.getResourceBundle());
        }
        if (!file.isValid()) {
            return null;
        }
        PsiFile psiFile = PsiManager.getInstance(project).findFile(file);
        PropertiesFile propertiesFile = psiFile == null ? null : PropertiesUtil.getPropertiesFile(psiFile);
        if (propertiesFile == null) {
            return null;
        }
        ResourceBundle resourceBundle = propertiesFile.getResourceBundle();
        return resourceBundle.getPropertiesFiles(project).size() > 1 ? new BundleRequest(project, resourceBundle) : null;
    }

    @Override
    @RequiredUIAccess
    public FileEditor create(BundleRequest request) {
        return new ResourceBundleEditor(request.project(), request.resourceBundle());
    }

    @Override
    public void disposeEditor(FileEditor editor) {
        Disposer.dispose(editor);
    }

    @Override
    public FileEditorState readState(Element element, Project project, VirtualFile file) {
        return new ResourceBundleEditor.ResourceBundleEditorState(null);
    }

    @Override
    public void writeState(FileEditorState state, Project project, Element element) {
    }

    @Override
    public FileEditorPolicy getPolicy() {
        return FileEditorPolicy.PLACE_AFTER_DEFAULT_EDITOR;
    }

    @Override
    public String getEditorTypeId() {
        return "ResourceBundle";
    }
}
