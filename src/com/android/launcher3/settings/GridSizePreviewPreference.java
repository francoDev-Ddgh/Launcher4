/*
 * Copyright (C) 2026 The Android Open Source Project
 *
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
 */

package com.android.launcher3.settings;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

import com.android.launcher3.R;

import java.util.Locale;

/** Preview-only preference shown at the top of the custom grid submenu. */
public class GridSizePreviewPreference extends Preference {

    private GridPreviewView mPreviewView;
    @Nullable private TextView mLabelView;

    private int mRows = 5;
    private int mColumns = 5;

    public GridSizePreviewPreference(Context context) {
        super(context);
    }

    public GridSizePreviewPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public GridSizePreviewPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        mPreviewView = (GridPreviewView) holder.findViewById(R.id.grid_preview_view);
        mLabelView = (TextView) holder.findViewById(R.id.grid_preview_label);
        applyGridSize();
    }

    /** Updates the preview (and its "rows × columns" caption) to the given size. */
    public void setGridSize(int rows, int columns) {
        mRows = Math.max(1, rows);
        mColumns = Math.max(1, columns);
        applyGridSize();
    }

    private void applyGridSize() {
        if (mPreviewView != null) {
            mPreviewView.setGridSize(mRows, mColumns);
        }
        if (mLabelView != null) {
            mLabelView.setText(String.format(Locale.US, "%d × %d", mColumns, mRows));
        }
    }
}
