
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
import android.view.MotionEvent;
import android.widget.LinearLayout;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Button;

import java.net.URL;
import java.net.HttpURLConnection;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.google.appinventor.components.annotations.*;
import com.google.appinventor.components.common.*;
import com.google.appinventor.components.runtime.*;

@Extension
@SimpleObject(external = true)
public class BondhuUniversalUI extends AndroidNonvisibleComponent {

    private final Activity activity;
    private final Context context;

    private final Map<String, View> views = new HashMap<>();
    private final Map<String, ViewGroup> containers = new HashMap<>();

    private final ExecutorService executor =
            Executors.newFixedThreadPool(3);

    public BondhuUniversalUI(ComponentContainer container) {
        super(container.$form());
        activity = container.$context();
        context = container.$context();
    }

    // =========================
    // ID দিয়ে View খুঁজে বের করা
    // =========================

    private View getView(String id) {
        return views.get(id);
    }

    private ViewGroup getGroup(String id) {
        ViewGroup group = containers.get(id);
        if (group != null) return group;

        View view = views.get(id);
        if (view instanceof ViewGroup) {
            return (ViewGroup) view;
        }
        return null;
    }

    // =========================
    // Root Parent এর ভিতরে View বসানো
    // =========================

    private void addToParent(AndroidViewComponent parent, View child) {

        if (parent == null || child == null) return;

        View parentView = parent.getView();

        if (!(parentView instanceof ViewGroup)) return;

        ViewGroup group = (ViewGroup) parentView;

        activity.runOnUiThread(() -> {
            if (child.getParent() != null) {
                ((ViewGroup) child.getParent()).removeView(child);
            }
            group.addView(child);
        });
    }

    // =========================
    // Create Container
    // =========================

    @SimpleFunction(description = "Create a vertical or horizontal UI container")
    public String CreateContainer(
            AndroidViewComponent parent,
            String id,
            String orientation,
            int width,
            int height) {

        LinearLayout layout = new LinearLayout(context);

        if (orientation.equalsIgnoreCase("horizontal")) {
            layout.setOrientation(LinearLayout.HORIZONTAL);
        } else {
            layout.setOrientation(LinearLayout.VERTICAL);
        }

        layout.setGravity(Gravity.CENTER_VERTICAL);

        layout.setLayoutParams(new ViewGroup.LayoutParams(
                width,
                height
        ));

        views.put(id, layout);
        containers.put(id, layout);

        addToParent(parent, layout);

        return id;
    }

    // =========================
    // Create Card
    // =========================

    @SimpleFunction(description = "Create a card with corner, shadow and border")
    public String CreateCard(
            AndroidViewComponent parent,
            String id,
            int width,
            int height,
            int backgroundColor,
            int cornerRadius,
            int borderWidth,
            int borderColor,
            float elevation) {

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(backgroundColor);
        drawable.setCornerRadius(cornerRadius);

        if (borderWidth > 0) {
            drawable.setStroke(borderWidth, borderColor);
        }

        card.setBackground(drawable);
        card.setClipToOutline(true);

        card.setElevation(elevation);

        card.setLayoutParams(new ViewGroup.LayoutParams(
                width,
                height
        ));

        views.put(id, card);
        containers.put(id, card);

        addToParent(parent, card);

        return id;
    }

    // =========================
    // Create Image
    // =========================

    @SimpleFunction(description = "Create image from URL")
    public String CreateImage(
            AndroidViewComponent parent,
            String id,
            String imageUrl,
            int width,
            int height,
            String scaleType) {

        ImageView image = new ImageView(context);

        image.setLayoutParams(new ViewGroup.LayoutParams(
                width,
                height
        ));

        setScaleType(image, scaleType);

        views.put(id, image);

        addToParent(parent, image);

        loadImage(image, imageUrl);

        return id;
    }

    // =========================
    // Image Slider
    // =========================

    @SimpleFunction(description = "Create a swipeable horizontal image slider")
    public String CreateImageSlider(
            AndroidViewComponent parent,
            String id,
            String imageUrls,
            int width,
            int height) {

        HorizontalScrollView scroll = new HorizontalScrollView(context);

        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setFillViewport(true);

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);

        scroll.addView(row);

        String[] urls = imageUrls.split("\\n");

        for (String url : urls) {

            if (url.trim().isEmpty()) continue;

            ImageView image = new ImageView(context);

            image.setScaleType(ImageView.ScaleType.CENTER_CROP);

            image.setLayoutParams(new LinearLayout.LayoutParams(
                    width,
                    height
            ));

            row.addView(image);

            loadImage(image, url.trim());
        }

        scroll.setLayoutParams(new ViewGroup.LayoutParams(
                width,
                height
        ));

        views.put(id, scroll);
        containers.put(id, row);

        addToParent(parent, scroll);

        return id;
    }

    // =========================
    // Create Text
    // =========================

    @SimpleFunction(description = "Create text view")
    public String CreateText(
            AndroidViewComponent parent,
            String id,
            String text,
            int textSize,
            int textColor,
            boolean bold,
            int width,
            int height) {

        TextView tv = new TextView(context);

        tv.setText(text);
        tv.setTextSize(textSize);
        tv.setTextColor(textColor);

        if (bold) {
            tv.setTypeface(null, Typeface.BOLD);
        }

        tv.setGravity(Gravity.CENTER_VERTICAL);

        tv.setLayoutParams(new ViewGroup.LayoutParams(
                width,
                height
        ));

        views.put(id, tv);

        addToParent(parent, tv);

        return id;
    }

    // =========================
    // Create Button
    // =========================

    @SimpleFunction(description = "Create a styled button")
    public String CreateButton(
            AndroidViewComponent parent,
            String id,
            String text,
            int width,
            int height,
            int backgroundColor,
            int textColor,
            int cornerRadius) {

        Button button = new Button(context);

        button.setText(text);
        button.setTextColor(textColor);

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(backgroundColor);
        drawable.setCornerRadius(cornerRadius);

        button.setBackground(drawable);

        button.setLayoutParams(new ViewGroup.LayoutParams(
                width,
                height
        ));

        views.put(id, button);

        addToParent(parent, button);

        return id;
    }

    // =========================
    // Add Child
    // =========================

    @SimpleFunction(description = "Add a UI element inside another UI")
    public void AddChild(String parentId, String childId) {

        ViewGroup parent = getGroup(parentId);
        View child = getView(childId);

        if (parent == null || child == null) return;

        activity.runOnUiThread(() -> {

            if (child.getParent() != null) {
                ((ViewGroup) child.getParent()).removeView(child);
            }

            parent.addView(child);
        });
    }

    // =========================
    // Set Text
    // =========================

    @SimpleFunction
    public void SetText(String id, String text) {

        View view = getView(id);

        if (view instanceof TextView) {
            activity.runOnUiThread(() ->
                    ((TextView) view).setText(text));
        }
    }

    // =========================
    // Set Background
    // =========================

    @SimpleFunction
    public void SetBackground(String id, int color) {

        View view = getView(id);

        if (view == null) return;

        activity.runOnUiThread(() -> view.setBackgroundColor(color));
    }

    // =========================
    // Set Corner Radius
    // =========================

    @SimpleFunction
    public void SetCorner(String id, int radius, int color) {

        View view = getView(id);

        if (view == null) return;

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);

        activity.runOnUiThread(() -> view.setBackground(drawable));
    }

    // =========================
    // Set Border
    // =========================

    @SimpleFunction
    public void SetBorder(String id, int width, int color, int backgroundColor, int radius) {

        View view = getView(id);

        if (view == null) return;

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(backgroundColor);
        drawable.setCornerRadius(radius);
        drawable.setStroke(width, color);

        activity.runOnUiThread(() -> view.setBackground(drawable));
    }

    // =========================
    // Set Shadow
    // =========================

    @SimpleFunction
    public void SetShadow(String id, float elevation) {

        View view = getView(id);

        if (view == null) return;

        activity.runOnUiThread(() -> view.setElevation(elevation));
    }

    // =========================
    // Set Visibility
    // =========================

    @SimpleFunction
    public void SetVisible(String id, boolean visible) {

        View view = getView(id);

        if (view == null) return;

        activity.runOnUiThread(() ->
                view.setVisibility(visible ? View.VISIBLE : View.GONE));
    }

    // =========================
    // Set Padding
    // =========================

    @SimpleFunction
    public void SetPadding(String id, int left, int top, int right, int bottom) {

        View view = getView(id);

        if (view == null) return;

        activity.runOnUiThread(() ->
                view.setPadding(left, top, right, bottom));
    }

    // =========================
    // Set Rotation
    // =========================

    @SimpleFunction
    public void SetRotation(String id, float degrees) {

        View view = getView(id);

        if (view == null) return;

        activity.runOnUiThread(() -> view.setRotation(degrees));
    }

    // =========================
    // Set Alpha
    // =========================

    @SimpleFunction
    public void SetAlpha(String id, float alpha) {

        View view = getView(id);

        if (view == null) return;

        activity.runOnUiThread(() -> view.setAlpha(alpha));
    }

    // =========================
    // Click Event
    // =========================

    @SimpleFunction(description = "Attach click event to any UI")
    public void EnableClick(String id) {

        View view = getView(id);

        if (view == null) return;

        activity.runOnUiThread(() -> {

            view.setClickable(true);

            view.setOnClickListener(v ->
                    Clicked(id));
        });
    }

    @SimpleEvent(description = "Triggered when a UI is clicked")
    public void Clicked(String id) {
        EventDispatcher.dispatchEvent(this, "Clicked", id);
    }

    // =========================
    // Ripple Effect
    // =========================

    @SimpleFunction(description = "Enable ripple effect on any UI")
    public void EnableRipple(String id, int rippleColor) {

        View view = getView(id);

        if (view == null) return;

        activity.runOnUiThread(() -> {

            android.graphics.drawable.Drawable background = view.getBackground();

            android.graphics.drawable.Drawable mask = null;

            GradientDrawable shape = new GradientDrawable();
            shape.setColor(Color.WHITE);
            shape.setCornerRadius(20);

            mask = shape;

            if (Build.VERSION.SDK_INT >= 21) {

                RippleDrawable ripple = new RippleDrawable(
                        ColorStateList.valueOf(rippleColor),
                        background,
                        mask
                );

                view.setBackground(ripple);
            }
        });
    }

    // =========================
    // Set Image URL
    // =========================

    @SimpleFunction
    public void SetImage(String id, String url) {

        View view = getView(id);

        if (!(view instanceof ImageView)) return;

        loadImage((ImageView) view, url);
    }

    // =========================
    // Image Scale Type
    // =========================

    private void setScaleType(ImageView image, String type) {

        if (type.equalsIgnoreCase("fit")) {
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        } else if (type.equalsIgnoreCase("center")) {
            image.setScaleType(ImageView.ScaleType.CENTER);
        } else if (type.equalsIgnoreCase("fitxy")) {
            image.setScaleType(ImageView.ScaleType.FIT_XY);
        } else {
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        }
    }

    // =========================
    // Image Loading
    // =========================

    private void loadImage(ImageView image, String url) {

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {

                URL link = new URL(url);

                connection = (HttpURLConnection) link.openConnection();

                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setInstanceFollowRedirects(true);

                connection.connect();

                InputStream stream = connection.getInputStream();

                android.graphics.Bitmap bitmap =
                        android.graphics.BitmapFactory.decodeStream(stream);

                stream.close();

                if (bitmap != null) {

                    activity.runOnUiThread(() ->
                            image.setImageBitmap(bitmap));
                }

            } catch (Exception e) {

                android.util.Log.e("BondhuUniversalUI",
                        "Image loading error: " + e.getMessage());

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    // =========================
    // Remove UI
    // =========================

    @SimpleFunction(description = "Remove a UI element by ID")
    public void RemoveUI(String id) {

        View view = getView(id);

        if (view == null) return;

        activity.runOnUiThread(() -> {

            if (view.getParent() != null) {
                ((ViewGroup) view.getParent()).removeView(view);
            }

            views.remove(id);
            containers.remove(id);
        });
    }

    // =========================
    // Clear Container
    // =========================

    @SimpleFunction(description = "Remove all children from a container")
    public void ClearContainer(String id) {

        ViewGroup group = getGroup(id);

        if (group == null) return;

        activity.runOnUiThread(() -> group.removeAllViews());
    }

    // =========================
    // Get UI
    // =========================

    @SimpleFunction(description = "Check if UI ID exists")
    public boolean Exists(String id) {
        return views.containsKey(id);
    }
}
