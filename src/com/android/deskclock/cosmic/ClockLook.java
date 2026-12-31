/*
 * Copyright (C) 2026 Cosmic-OS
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

package com.android.deskclock.cosmic;

import android.app.Activity;
import android.app.Application;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.preference.PreferenceFragmentCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.android.deskclock.DeskClock;
import com.android.deskclock.R;
import com.android.deskclock.ScreensaverActivity;
import com.android.deskclock.alarms.AlarmActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import app.cosmic.glass.GlassKind;
import app.cosmic.pages.AppLook;
import app.cosmic.pages.CosmicPages;
import app.cosmic.pages.Dresser;
import app.cosmic.pages.PageBook;

/** The clock in the theme of the phone: the time on the sky, and each alarm and timer on glass. */
public final class ClockLook implements PageBook {

    private static final int[] DIGITS = {R.id.timer_setup_digit_0, R.id.timer_setup_digit_1,
            R.id.timer_setup_digit_2, R.id.timer_setup_digit_3, R.id.timer_setup_digit_4,
            R.id.timer_setup_digit_5, R.id.timer_setup_digit_6, R.id.timer_setup_digit_7,
            R.id.timer_setup_digit_8, R.id.timer_setup_digit_9, R.id.timer_setup_digit_00,
            R.id.timer_setup_delete};

    private ClockLook() {}

    public static void install(Application app) {
        CosmicPages.install(app, new ClockLook());
    }

    @Override
    public boolean isPlain(@NonNull Activity activity) {
        return activity instanceof ScreensaverActivity;
    }

    @Override
    public boolean dress(@NonNull Activity activity, @Nullable Fragment fragment,
            @NonNull View view, @NonNull Dresser dresser) {
        if (fragment instanceof PreferenceFragmentCompat || fragment instanceof DialogFragment) {
            return false;
        }
        if (fragment != null) {
            part(view, dresser);
            return true;
        }
        if (activity instanceof DeskClock) {
            bars(activity, dresser);
            return true;
        }
        if (activity instanceof AlarmActivity) {
            title(activity.findViewById(R.id.digital_clock), dresser);
            onSky(activity.findViewById(R.id.title), dresser);
            onSky(activity.findViewById(R.id.hint), dresser);
            return true;
        }
        // The bar of some pages is beside their content, not in it.
        dresser.head(activity.getWindow().getDecorView());
        final View cities = view.findViewById(R.id.cities_list);
        if (cities != null) {
            AppLook.sheet(dresser, cities);
        } else {
            part(view, dresser);
        }
        return true;
    }

    private static void bars(Activity activity, Dresser dresser) {
        dresser.head(activity.findViewById(android.R.id.content));
        AppLook.title(dresser, activity.findViewById(R.id.title_view), 26);

        final BottomNavigationView bar = activity.findViewById(R.id.bottom_view);
        AppLook.glass(dresser, bar, 32);
        AppLook.wear(dresser, bar, () -> {
            final int ink = AppLook.cardInk(bar);
            bar.setItemActiveIndicatorColor(ColorStateList.valueOf(AppLook.accent(dresser)));
            bar.setItemIconTintList(AppLook.choices(AppLook.onAccent(dresser), ink));
            bar.setItemTextColor(ColorStateList.valueOf(ink));
        });

        final FloatingActionButton button = activity.findViewById(R.id.fab);
        AppLook.wear(dresser, button, () -> {
            button.setBackgroundTintList(ColorStateList.valueOf(AppLook.accent(dresser)));
            button.setImageTintList(ColorStateList.valueOf(AppLook.onAccent(dresser)));
        });
    }

    /** The lists of [view], its keys, and what stands on the sky. */
    private static void part(View view, Dresser dresser) {
        for (int id : DIGITS) {
            final View key = view.findViewById(id);
            if (key != null) {
                key.setBackgroundTintList(null);
                AppLook.glass(dresser, key, 60, GlassKind.CHIP);
            }
        }
        final TextView setup = view.findViewById(R.id.timer_setup_time);
        if (setup != null) {
            title(setup, dresser);
        }
        for (int id : new int[] {R.id.stopwatch_time_text, R.id.stopwatch_hundredths_text}) {
            final TextView time = view.findViewById(id);
            if (time != null) {
                title(time, dresser);
            }
        }
        lists(view, dresser);
    }

    private static void lists(View view, Dresser dresser) {
        if (view instanceof RecyclerView) {
            list((RecyclerView) view, dresser);
        } else if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                lists(((ViewGroup) view).getChildAt(i), dresser);
            }
        }
    }

    private static void list(RecyclerView list, Dresser dresser) {
        list.setVerticalFadingEdgeEnabled(true);
        list.setFadingEdgeLength((int) (22 * list.getResources().getDisplayMetrics().density));
        list.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
            @Override
            public void onChildViewAttachedToWindow(@NonNull View row) {
                // Rows come back again and again, but are dressed only once.
                if (row.getTag(R.id.cosmic_pane) != null) {
                    return;
                }
                row.setTag(R.id.cosmic_pane, true);
                if (row.getBackground() instanceof GradientDrawable
                        || row.getBackground() instanceof LayerDrawable) {
                    AppLook.glass(dresser, row, 28);
                    return;
                }
                final TextView clock = row.findViewById(R.id.digital_clock);
                if (clock != null) {
                    title(clock, dresser);
                }
                AppLook.wear(dresser, row, () -> ink(row, dresser));
            }

            @Override
            public void onChildViewDetachedFromWindow(@NonNull View row) {}
        });
    }

    /** A time in the letters of the theme's own clock. */
    private static void title(TextView time, Dresser dresser) {
        AppLook.wear(dresser, time, () -> {
            time.setTypeface(AppLook.typeface(dresser, time));
            time.setTextColor(AppLook.ink(dresser));
        });
    }

    private static void onSky(TextView text, Dresser dresser) {
        AppLook.wear(dresser, text, () -> text.setTextColor(AppLook.ink(dresser)));
    }

    /** Text of a [row] without a card stands on the sky. */
    private static void ink(View row, Dresser dresser) {
        if (row instanceof Button || row instanceof EditText) {
            return;
        }
        if (row instanceof TextView) {
            ((TextView) row).setTextColor(row.getId() == R.id.digital_clock
                    ? AppLook.ink(dresser) : AppLook.muted(dresser));
        } else if (row instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) row).getChildCount(); i++) {
                ink(((ViewGroup) row).getChildAt(i), dresser);
            }
        }
    }
}
