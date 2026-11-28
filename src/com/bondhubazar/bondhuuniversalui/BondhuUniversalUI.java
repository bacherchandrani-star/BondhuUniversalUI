
package com.bondhubazar.bondhuuniversalui;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Button;
import android.widget.ImageView;

import java.util.HashMap;
import java.util.Map;

import com.google.appinventor.components.annotations.*;
import com.google.appinventor.components.common.*;
import com.google.appinventor.components.runtime.*;

@Extension
@SimpleObject(external = true)
public class BondhuUniversalUI extends AndroidNonvisibleComponent {

    private final Activity activity;
    private final Context context;

    // সব View ID অনুযায়ী রাখা হবে
    private final Map<String, View> viewMap = new HashMap<>();

    // Container ID অনুযায়ী রাখা হবে
    private final Map<String, ViewGroup> containerMap = new HashMap<>();

    public BondhuUniversalUI(ComponentContainer container) {
        super(container.$form());

        context = container.$context();
        activity = (Activity) container.$context();
    }

    // =====================================
    // CORE SYSTEM
    // =====================================

    private View findView(String id) {
        return viewMap.get(id);
    }

    private ViewGroup findContainer(String id) {
        ViewGroup group = containerMap.get(id);

        if (group != null) {
            return group;
        }

        View view = viewMap.get(id);

        if (view instanceof ViewGroup) {
            return (ViewGroup) view;
        }

        return null;
    }

    private boolean validId(String id) {
        return id != null && !id.trim().isEmpty();
    }

    private boolean idExists(String id) {
        return viewMap.containsKey(id);
    }

    private int convertSize(int size) {
        if (size == -1 || size == -2) {
            return size;
        }

        return (int) (size * context.getResources()
                .getDisplayMetrics().density);
    }

    private void addViewToParent(
            AndroidViewComponent parent,
            View child,
            int width,
            int height) {

        if (parent == null || child == null) return;

        View parentView = parent.getView();

        if (!(parentView instanceof ViewGroup)) return;

        ViewGroup parentGroup = (ViewGroup) parentView;

        activity.runOnUiThread(() -> {

            if (child.getParent() != null) {
                ((ViewGroup) child.getParent())
                        .removeView(child);
            }

            ViewGroup.LayoutParams params =
                    new ViewGroup.LayoutParams(
                            convertSize(width),
                            convertSize(height)
                    );

            parentGroup.addView(child, params);
        });
    }

    private void addViewToContainer(
            String parentId,
            String childId) {

        ViewGroup parent = findContainer(parentId);
        View child = findView(childId);

        if (parent == null || child == null) return;

        activity.runOnUiThread(() -> {

            if (child.getParent() != null) {
                ((ViewGroup) child.getParent())
                        .removeView(child);
            }

            parent.addView(child);
        });
    }

    // =====================================
    // CREATE CONTAINER
    // =====================================

    @SimpleFunction(
        description = "Create a vertical or horizontal container"
    )
    public String CreateContainer(
            AndroidViewComponent parent,
            String id,
            String orientation,
            int width,
            int height) {

        if (!validId(id) || idExists(id)) {
            return "";
        }

        LinearLayout layout = new LinearLayout(context);

        if ("horizontal".equalsIgnoreCase(orientation)) {
            layout.setOrientation(LinearLayout.HORIZONTAL);
        } else {
            layout.setOrientation(LinearLayout.VERTICAL);
        }

        layout.setGravity(Gravity.TOP);

        layout.setLayoutParams(
                new ViewGroup.LayoutParams(
                        convertSize(width),
                        convertSize(height)
                )
        );

        viewMap.put(id, layout);
        containerMap.put(id, layout);

        addViewToParent(parent, layout, width, height);

        return id;
    }

    // =====================================
    // CREATE FRAME
    // =====================================

    @SimpleFunction(
        description = "Create a Frame container"
    )
    public String CreateFrame(
            AndroidViewComponent parent,
            String id,
            int width,
            int height) {

        if (!validId(id) || idExists(id)) {
            return "";
        }

        FrameLayout frame = new FrameLayout(context);

        frame.setLayoutParams(
                new ViewGroup.LayoutParams(
                        convertSize(width),
                        convertSize(height)
                )
        );

        viewMap.put(id, frame);
        containerMap.put(id, frame);

        addViewToParent(parent, frame, width, height);

        return id;
    }

    // =====================================
    // CREATE CARD
    // =====================================

    @SimpleFunction(
        description = "Create a customizable card"
    )
    public String CreateCard(
            AndroidViewComponent parent,
            String id,
            int width,
            int height,
            int backgroundColor,
            int radius,
            int borderWidth,
            int borderColor,
            float elevation) {

        if (!validId(id) || idExists(id)) {
            return "";
        }

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);

        GradientDrawable background = new GradientDrawable();
        background.setColor(backgroundColor);
        background.setCornerRadius(convertSize(radius));

        if (borderWidth > 0) {
            background.setStroke(
                    convertSize(borderWidth),
                    borderColor
            );
        }

        card.setBackground(background);
        card.setClipToOutline(true);

        if (Build.VERSION.SDK_INT >= 21) {
            card.setElevation(
                    convertSize((int) elevation)
            );
        }

        viewMap.put(id, card);
        containerMap.put(id, card);

        addViewToParent(parent, card, width, height);

        return id;
    }

    // =====================================
    // CREATE TEXT
    // =====================================

    @SimpleFunction(
        description = "Create customizable text"
    )
    public String CreateText(
            AndroidViewComponent parent,
            String id,
            String text,
            float textSize,
            int textColor,
            boolean bold,
            int width,
            int height) {

        if (!validId(id) || idExists(id)) {
            return "";
        }

        TextView textView = new TextView(context);

        textView.setText(text);
        textView.setTextSize(textSize);
        textView.setTextColor(textColor);

        if (bold) {
            textView.setTypeface(
                    Typeface.DEFAULT,
                    Typeface.BOLD
            );
        }

        textView.setGravity(Gravity.CENTER_VERTICAL);

        viewMap.put(id, textView);

        addViewToParent(parent, textView, width, height);

        return id;
    }

    // =====================================
    // CREATE BUTTON
    // =====================================

    @SimpleFunction(
        description = "Create a custom button"
    )
    public String CreateButton(
            AndroidViewComponent parent,
            String id,
            String text,
            int width,
            int height,
            int backgroundColor,
            int textColor,
            int radius) {

        if (!validId(id) || idExists(id)) {
            return "";
        }

        Button button = new Button(context);

        button.setText(text);
        button.setTextColor(textColor);

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(backgroundColor);
        drawable.setCornerRadius(convertSize(radius));

        button.setBackground(drawable);

        viewMap.put(id, button);

        addViewToParent(parent, button, width, height);

        return id;
    }

    // =====================================
    // CREATE IMAGE VIEW
    // =====================================

    @SimpleFunction(
        description = "Create an image view"
    )
    public String CreateImage(
            AndroidViewComponent parent,
            String id,
            int width,
            int height,
            String scaleType) {

        if (!validId(id) || idExists(id)) {
            return "";
        }

        ImageView image = new ImageView(context);

        if ("fit".equalsIgnoreCase(scaleType)) {
            image.setScaleType(
                    ImageView.ScaleType.FIT_CENTER
            );
        } else if ("center".equalsIgnoreCase(scaleType)) {
            image.setScaleType(
                    ImageView.ScaleType.CENTER
            );
        } else if ("fitxy".equalsIgnoreCase(scaleType)) {
            image.setScaleType(
                    ImageView.ScaleType.FIT_XY
            );
        } else {
            image.setScaleType(
                    ImageView.ScaleType.CENTER_CROP
            );
        }

        viewMap.put(id, image);

        addViewToParent(parent, image, width, height);

        return id;
    }

    // =====================================
    // ADD CHILD
    // =====================================

    @SimpleFunction(
        description = "Add a child UI inside another UI"
    )
    public void AddChild(
            String parentId,
            String childId) {

        addViewToContainer(parentId, childId);
    }

    // =====================================
    // SET TEXT
    // =====================================

    @SimpleFunction
    public void SetText(String id, String text) {

        View view = findView(id);

        if (!(view instanceof TextView)) return;

        activity.runOnUiThread(() ->
                ((TextView) view).setText(text)
        );
    }

    // =====================================
    // SET BACKGROUND
    // =====================================

    @SimpleFunction
    public void SetBackground(String id, int color) {

        View view = findView(id);

        if (view == null) return;

        activity.runOnUiThread(() ->
                view.setBackgroundColor(color)
        );
    }

    // =====================================
    // SET CORNER
    // =====================================

    @SimpleFunction
    public void SetCorner(
            String id,
            int radius,
            int backgroundColor) {

        View view = findView(id);

        if (view == null) return;

        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(backgroundColor);
        drawable.setCornerRadius(convertSize(radius));

        activity.runOnUiThread(() ->
                view.setBackground(drawable)
        );
    }

    // =====================================
    // SET BORDER
    // =====================================

    @SimpleFunction
    public void SetBorder(
            String id,
            int borderWidth,
            int borderColor,
            int backgroundColor,
            int radius) {

        View view = findView(id);

        if (view == null) return;

        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(backgroundColor);
        drawable.setCornerRadius(convertSize(radius));

        drawable.setStroke(
                convertSize(borderWidth),
                borderColor
        );

        activity.runOnUiThread(() ->
                view.setBackground(drawable)
        );
    }

    // =====================================
    // SET SHADOW
    // =====================================

    @SimpleFunction
    public void SetShadow(String id, float elevation) {

        View view = findView(id);

        if (view == null || Build.VERSION.SDK_INT < 21) {
            return;
        }

        activity.runOnUiThread(() ->
                view.setElevation(convertSize((int) elevation))
        );
    }

    // =====================================
    // SET PADDING
    // =====================================

    @SimpleFunction
    public void SetPadding(
            String id,
            int left,
            int top,
            int right,
            int bottom) {

        View view = findView(id);

        if (view == null) return;

        activity.runOnUiThread(() -> {

            view.setPadding(
                    convertSize(left),
                    convertSize(top),
                    convertSize(right),
                    convertSize(bottom)
            );
        });
    }

    // =====================================
    // SET SIZE
    // =====================================

    @SimpleFunction
    public void SetSize(
            String id,
            int width,
            int height) {

        View view = findView(id);

        if (view == null) return;

        activity.runOnUiThread(() -> {

            ViewGroup.LayoutParams params =
                    view.getLayoutParams();

            if (params == null) {
                params = new ViewGroup.LayoutParams(
                        convertSize(width),
                        convertSize(height)
                );
            } else {
                params.width = convertSize(width);
                params.height = convertSize(height);
            }

            view.setLayoutParams(params);
        });
    }

    // =====================================
    // VISIBILITY
    // =====================================

    @SimpleFunction
    public void SetVisible(
            String id,
            boolean visible) {

        View view = findView(id);

        if (view == null) return;

        activity.runOnUiThread(() ->
                view.setVisibility(
                        visible ? View.VISIBLE : View.GONE
                )
        );
    }

    // =====================================
    // ALPHA
    // =====================================

    @SimpleFunction
    public void SetAlpha(
            String id,
            float alpha) {

        View view = findView(id);

        if (view == null) return;

        activity.runOnUiThread(() ->
                view.setAlpha(
                        Math.max(0f, Math.min(1f, alpha))
                )
        );
    }

    // =====================================
    // ROTATION
    // =====================================

    @SimpleFunction
    public void SetRotation(
            String id,
            float degrees) {

        View view = findView(id);

        if (view == null) return;

        activity.runOnUiThread(() ->
                view.setRotation(degrees)
        );
    }

    // =====================================
    // CLICK SYSTEM
    // =====================================

    @SimpleFunction(
        description = "Enable click event for any UI"
    )
    public void EnableClick(String id) {

        View view = findView(id);

        if (view == null) return;

        activity.runOnUiThread(() -> {

            view.setClickable(true);

            view.setOnClickListener(v ->
                    Clicked(id)
            );
        });
    }

    @SimpleEvent(
        description = "Triggered when a UI is clicked"
    )
    public void Clicked(String id) {

        EventDispatcher.dispatchEvent(
                this,
                "Clicked",
                id
        );
    }

    // =====================================
    // LONG CLICK
    // =====================================

    @SimpleFunction
    public void EnableLongClick(String id) {

        View view = findView(id);

        if (view == null) return;

        activity.runOnUiThread(() -> {

            view.setOnLongClickListener(v -> {

                LongClicked(id);

                return true;
            });
        });
    }

    @SimpleEvent
    public void LongClicked(String id) {

        EventDispatcher.dispatchEvent(
                this,
                "LongClicked",
                id
        );
    }

    // =====================================
    // RIPPLE
    // =====================================

    @SimpleFunction
    public void EnableRipple(
            String id,
            int rippleColor) {

        View view = findView(id);

        if (view == null || Build.VERSION.SDK_INT < 21) {
            return;
        }

        activity.runOnUiThread(() -> {

            android.graphics.drawable.Drawable original =
                    view.getBackground();

            RippleDrawable ripple = new RippleDrawable(
                    ColorStateList.valueOf(rippleColor),
                    original,
                    null
            );

            view.setBackground(ripple);
            view.setClickable(true);
        });
    }

    // =====================================
    // REMOVE UI
    // =====================================

    @SimpleFunction
    public void RemoveUI(String id) {

        View view = findView(id);

        if (view == null) return;

        activity.runOnUiThread(() -> {

            if (view.getParent() instanceof ViewGroup) {
                ((ViewGroup) view.getParent())
                        .removeView(view);
            }

            viewMap.remove(id);
            containerMap.remove(id);
        });
    }

    // =====================================
    // CLEAR CONTAINER
    // =====================================

    @SimpleFunction
    public void ClearContainer(String id) {

        ViewGroup group = findContainer(id);

        if (group == null) return;

        activity.runOnUiThread(() -> {

            group.removeAllViews();

            // Child ID-গুলো Registry থেকে সরানো
            removeDescendants(group);
        });
    }

    private void removeDescendants(ViewGroup group) {

        for (int i = 0; i < group.getChildCount(); i++) {

            View child = group.getChildAt(i);

            String childId = null;

            for (Map.Entry<String, View> entry :
                    viewMap.entrySet()) {

                if (entry.getValue() == child) {
                    childId = entry.getKey();
                    break;
                }
            }

            if (childId != null) {
                containerMap.remove(childId);
                viewMap.remove(childId);
            }

            if (child instanceof ViewGroup) {
                removeDescendants((ViewGroup) child);
            }
        }
    }

    // =====================================
    // EXISTS
    // =====================================

    @SimpleFunction
    public boolean Exists(String id) {

        return viewMap.containsKey(id);
    }

    // =====================================
    // GET EXTENSION NAME
    // =====================================

    @SimpleFunction
    public String GetExtensionName() {

        return "BondhuUniversalUI V2";
    }

    // =====================================
    // GET UI COUNT
    // =====================================

    @SimpleFunction
    public int GetUICount() {

        return viewMap.size();
    }
}
