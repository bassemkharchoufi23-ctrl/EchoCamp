package com.example.ecocamp;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;

public class NavigationHelper {


    public static void setupNavigation(Activity activity, int activeTabId) {
        View imgHome = activity.findViewById(R.id.imgHome);
        View imgMap = activity.findViewById(R.id.imgMap);
        View imgAI = activity.findViewById(R.id.imgAI);
        View imgBooking = activity.findViewById(R.id.imgBooking);
        View imgProfile = activity.findViewById(R.id.imgProfile);

        if (imgHome != null) {
            imgHome.setOnClickListener(v -> {
                if (activeTabId != R.id.imgHome) {
                    activity.startActivity(new Intent(activity, DashboardActivity.class));
                    activity.overridePendingTransition(0,0);
                    activity.finish();
                }
            });
            updateTabStyle(imgHome, activeTabId == R.id.imgHome);
        }

        if (imgMap != null) {
            imgMap.setOnClickListener(v -> {
                if (activeTabId != R.id.imgMap) {
                    activity.startActivity(new Intent(activity, MapActivity.class));
                    activity.overridePendingTransition(0,0);
                    activity.finish();
                }
            });
            updateTabStyle(imgMap, activeTabId == R.id.imgMap);
        }

        if (imgAI != null) {
            imgAI.setOnClickListener(v -> {
                if (activeTabId != R.id.imgAI) {
                    activity.startActivity(new Intent(activity, AssistantActivity.class));
                    activity.overridePendingTransition(0,0);
                    activity.finish();
                }
            });
            updateTabStyle(imgAI, activeTabId == R.id.imgAI);
        }

        if (imgBooking != null) {
            imgBooking.setOnClickListener(v -> {
                if (activeTabId != R.id.imgBooking) {
                    activity.startActivity(new Intent(activity, BookingActivity.class));
                    activity.overridePendingTransition(0,0);
                    activity.finish();
                }
            });
            updateTabStyle(imgBooking, activeTabId == R.id.imgBooking);
        }

        if (imgProfile != null) {
            imgProfile.setOnClickListener(v -> {
                if (activeTabId != R.id.imgProfile) {
                    activity.startActivity(new Intent(activity, ProfileActivity.class));
                    activity.overridePendingTransition(0,0);
                    activity.finish();
                }
            });
            updateTabStyle(imgProfile, activeTabId == R.id.imgProfile);
        }
    }

    private static void updateTabStyle(View view, boolean isActive) {
        View parent = (View) view.getParent();
        if (parent instanceof android.widget.LinearLayout) {
            android.widget.LinearLayout layout = (android.widget.LinearLayout) parent;
            for (int i = 0; i < layout.getChildCount(); i++) {
                View child = layout.getChildAt(i);
                if (child instanceof TextView) {
                    TextView text = (TextView) child;
                    if (isActive) {
                        text.setTextColor(0xFF2E7D32);
                        text.setTypeface(null, android.graphics.Typeface.BOLD);
                    } else {
                        text.setTextColor(0xFF666666);
                        text.setTypeface(null, android.graphics.Typeface.NORMAL);
                    }
                }
            }
        }
    }



}
