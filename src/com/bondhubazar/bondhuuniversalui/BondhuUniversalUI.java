
package com.bondhubazar.bondhuuniversalui;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewConfiguration;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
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

    private final Map<String, View> viewMap = new HashMap<>();
    private final Map<String, ViewGroup> containerMap = new HashMap<>();

    // Slider data
    private final Map<String, ArrayList<String>> sliderImages = new HashMap<>();
    private final Map<String, Integer> sliderPositions = new HashMap<>();
    private final Map<String, ImageView> sliderImageViews = new HashMap<>();

    // Indicator data
    private final Map<String, LinearLayout> sliderDots = new HashMap<>();
    private final Map<String, TextView> sliderCounters = new HashMap<>();
    private final Map<String, Integer> sliderActiveColors = new HashMap<>();
    private final Map<String, Integer> sliderInactiveColors = new HashMap<>();
    private final Map<String, View> sliderIndicators = new HashMap<>();

    // Auto slide
    private final Handler sliderHandler = new Handler(Looper.getMainLooper());
    private final Map<String, Runnable> autoSlideTasks = new HashMap<>();

    private final ExecutorService imageExecutor =
            Executors.newFixedThreadPool(3);

    public BondhuUniversalUI(ComponentContainer container) {
        super(container.$form());
        context = container.$context();
        activity = (Activity) container.$context();
    }

    // =====================================
    // CORE HELPERS
    // =====================================

    private boolean validId(String id) {
        return id != null && !id.trim().isEmpty();
    }

    private boolean idExists(String id) {
        return viewMap.containsKey(id);
    }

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

    private int convertSize(int size) {
        if (size == -1 || size == -2) {
            return size;
        }

        return (int) (size *
                context.getResources().getDisplayMetrics().density);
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

            if (child.getParent() instanceof ViewGroup) {
                ((ViewGroup) child.getParent()).removeView(child);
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

            if (child.getParent() instanceof ViewGroup) {
                ((ViewGroup) child.getParent()).removeView(child);
            }

            parent.addView(child);
        });
    }

    // =====================================
    // CREATE CONTAINER
    // =====================================

    @SimpleFunction(description = "Create a vertical or horizontal container")
    public String CreateContainer(
            AndroidViewComponent parent,
            String id,
            String orientation,
            int width,
            int height) {

        if (!validId(id) || idExists(id)) return "";

        LinearLayout layout = new LinearLayout(context);

        layout.setOrientation(
                "horizontal".equalsIgnoreCase(orientation)
                        ? LinearLayout.HORIZONTAL
                        : LinearLayout.VERTICAL
        );

        layout.setGravity(Gravity.TOP);

        viewMap.put(id, layout);
        containerMap.put(id, layout);

        addViewToParent(parent, layout, width, height);

        return id;
    }

    // =====================================
    // CREATE FRAME
    // =====================================

    @SimpleFunction(description = "Create a Frame container")
    public String CreateFrame(
            AndroidViewComponent parent,
            String id,
            int width,
            int height) {

        if (!validId(id) || idExists(id)) return "";

        FrameLayout frame = new FrameLayout(context);

        viewMap.put(id, frame);
        containerMap.put(id, frame);

        addViewToParent(parent, frame, width, height);

        return id;
    }

    // =====================================
    // CREATE CARD
    // =====================================

    @SimpleFunction(description = "Create a customizable card")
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

        if (!validId(id) || idExists(id)) return "";

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(backgroundColor);
        bg.setCornerRadius(convertSize(radius));

        if (borderWidth > 0) {
            bg.setStroke(convertSize(borderWidth), borderColor);
        }

        card.setBackground(bg);
        card.setClipToOutline(true);

        if (Build.VERSION.SDK_INT >= 21) {
            card.setElevation(convertSize((int) elevation));
        }

        viewMap.put(id, card);
        containerMap.put(id, card);

        addViewToParent(parent, card, width, height);

        return id;
    }

    // =====================================
    // CREATE TEXT
    // =====================================

    @SimpleFunction(description = "Create customizable text")
    public String CreateText(
            AndroidViewComponent parent,
            String id,
            String text,
            float textSize,
            int textColor,
            boolean bold,
            int width,
            int height) {

        if (!validId(id) || idExists(id)) return "";

        TextView tv = new TextView(context);

        tv.setText(text);
        tv.setTextSize(textSize);
        tv.setTextColor(textColor);
        tv.setGravity(Gravity.CENTER_VERTICAL);

        if (bold) {
            tv.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }

        viewMap.put(id, tv);

        addViewToParent(parent, tv, width, height);

        return id;
    }

    // =====================================
    // CREATE BUTTON
    // =====================================

    @SimpleFunction(description = "Create a custom button")
    public String CreateButton(
            AndroidViewComponent parent,
            String id,
            String text,
            int width,
            int height,
            int backgroundColor,
            int textColor,
            int radius) {

        if (!validId(id) || idExists(id)) return "";

        Button button = new Button(context);

        button.setText(text);
        button.setTextColor(textColor);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(backgroundColor);
        bg.setCornerRadius(convertSize(radius));

        button.setBackground(bg);

        viewMap.put(id, button);

        addViewToParent(parent, button, width, height);

        return id;
    }

    // =====================================
    // CREATE IMAGE
    // =====================================

    @SimpleFunction(description = "Create an image view")
    public String CreateImage(
            AndroidViewComponent parent,
            String id,
            int width,
            int height,
            String scaleType) {

        if (!validId(id) || idExists(id)) return "";

        ImageView image = new ImageView(context);

        if ("fit".equalsIgnoreCase(scaleType)) {
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        } else if ("center".equalsIgnoreCase(scaleType)) {
            image.setScaleType(ImageView.ScaleType.CENTER);
        } else if ("fitxy".equalsIgnoreCase(scaleType)) {
            image.setScaleType(ImageView.ScaleType.FIT_XY);
        } else {
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        }

        viewMap.put(id, image);

        addViewToParent(parent, image, width, height);

        return id;
    }

    // =====================================
    // CREATE IMAGE SLIDER
    // =====================================

    @SimpleFunction(
            description = "Create a swipeable image slider using URLs separated by new lines"
    )
    public String CreateImageSlider(
            AndroidViewComponent parent,
            String id,
            String imageUrls,
            int width,
            int height) {

        if (!validId(id) || idExists(id)) return "";

        ArrayList<String> urls = new ArrayList<>();

        if (imageUrls != null) {
            String[] parts = imageUrls.split("\\n");

            for (String item : parts) {
                String url = item.trim();

                if (!url.isEmpty()) {
                    urls.add(url);
                }
            }
        }

        if (urls.isEmpty()) return "";

        FrameLayout slider = new FrameLayout(context);

        ImageView image = new ImageView(context);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);

        FrameLayout.LayoutParams imageParams =
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                );

        slider.addView(image, imageParams);

        slider.setClipToOutline(true);
        slider.setClickable(true);

        sliderImages.put(id, urls);
        sliderPositions.put(id, 0);
        sliderImageViews.put(id, image);

        viewMap.put(id, slider);

        loadSliderImage(id, 0);

        final float[] startX = {0};
        final float[] startY = {0};

        final int touchSlop =
                ViewConfiguration.get(context).getScaledTouchSlop();

        slider.setOnTouchListener((v, event) -> {

            switch (event.getAction()) {

                case MotionEvent.ACTION_DOWN:
                    startX[0] = event.getX();
                    startY[0] = event.getY();
                    return true;

                case MotionEvent.ACTION_UP:

                    float dx = event.getX() - startX[0];
                    float dy = event.getY() - startY[0];

                    if (Math.abs(dx) > touchSlop &&
                            Math.abs(dx) > Math.abs(dy)) {

                        if (dx < 0) {
                            NextImage(id);
                        } else {
                            PreviousImage(id);
                        }
                    }

                    v.performClick();
                    return true;

                case MotionEvent.ACTION_CANCEL:
                    return true;
            }

            return true;
        });

        addViewToParent(parent, slider, width, height);

        return id;
    }

    // =====================================
    // LOAD SLIDER IMAGE
    // =====================================

    private void loadSliderImage(String id, int position) {

        ArrayList<String> urls = sliderImages.get(id);
        ImageView image = sliderImageViews.get(id);

        if (urls == null || image == null) return;

        if (position < 0 || position >= urls.size()) return;

        String url = urls.get(position);

        image.setTag(url);

        imageExecutor.execute(() -> {

            HttpURLConnection connection = null;
            Bitmap bitmap = null;

            try {
                URL imageUrl = new URL(url);

                connection = (HttpURLConnection)
                        imageUrl.openConnection();

                connection.setConnectTimeout(10000);
                connection.setReadTimeout(15000);
                connection.setInstanceFollowRedirects(true);

                connection.connect();

                try (InputStream stream = connection.getInputStream()) {
                    bitmap = BitmapFactory.decodeStream(stream);
                }

            } catch (Exception e) {

                android.util.Log.e(
                        "BondhuUniversalUI",
                        "Slider image error: " + e.getMessage()
                );

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }

            final Bitmap result = bitmap;

            activity.runOnUiThread(() -> {

                if (url.equals(image.getTag())) {

                    if (result != null) {
                        image.setImageBitmap(result);
                    } else {
                        image.setImageDrawable(null);
                    }
                }
            });
        });
    }

    // =====================================
    // CREATE SLIDER INDICATOR
    // =====================================

    @SimpleFunction(
            description = "Create clickable slider dots and image counter"
    )
    public void CreateSliderIndicator(
            AndroidViewComponent parent,
            String id,
            int activeColor,
            int inactiveColor) {

        ArrayList<String> urls = sliderImages.get(id);

        if (parent == null || urls == null || urls.isEmpty()) return;

        // আগের Indicator থাকলে সরিয়ে দাও
        View oldIndicator = sliderIndicators.get(id);

        if (oldIndicator != null &&
                oldIndicator.getParent() instanceof ViewGroup) {

            ((ViewGroup) oldIndicator.getParent()).removeView(oldIndicator);
        }

        LinearLayout indicator = new LinearLayout(context);
        indicator.setOrientation(LinearLayout.HORIZONTAL);
        indicator.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout dots = new LinearLayout(context);
        dots.setOrientation(LinearLayout.HORIZONTAL);
        dots.setGravity(Gravity.CENTER);

        for (int i = 0; i < urls.size(); i++) {

            final int index = i;

            View dot = new View(context);

            LinearLayout.LayoutParams dotParams =
                    new LinearLayout.LayoutParams(
                            convertSize(9),
                            convertSize(9)
                    );

            dotParams.setMargins(
                    convertSize(4),
                    0,
                    convertSize(4),
                    0
            );

            dot.setLayoutParams(dotParams);

            dot.setOnClickListener(v -> {
                SetSliderPosition(id, index + 1);
            });

            dots.addView(dot);
        }

        TextView counter = new TextView(context);
        counter.setTextColor(Color.BLACK);
        counter.setTextSize(12);

        counter.setPadding(
                convertSize(8),
                0,
                convertSize(4),
                0
        );

        indicator.addView(dots);
        indicator.addView(counter);

        sliderDots.put(id, dots);
        sliderCounters.put(id, counter);
        sliderActiveColors.put(id, activeColor);
        sliderInactiveColors.put(id, inactiveColor);
        sliderIndicators.put(id, indicator);

        addViewToParent(parent, indicator, -2, -2);

        UpdateSliderIndicator(id);
    }

    // =====================================
    // UPDATE SLIDER INDICATOR
    // =====================================

    private void UpdateSliderIndicator(String id) {

        ArrayList<String> urls = sliderImages.get(id);
        Integer current = sliderPositions.get(id);

        LinearLayout dots = sliderDots.get(id);
        TextView counter = sliderCounters.get(id);

        Integer activeColor = sliderActiveColors.get(id);
        Integer inactiveColor = sliderInactiveColors.get(id);

        if (urls == null || urls.isEmpty() ||
                current == null ||
                activeColor == null ||
                inactiveColor == null) {
            return;
        }

        final int position = current;

        activity.runOnUiThread(() -> {

            if (counter != null) {
                counter.setText(
                        (position + 1) + " / " + urls.size()
                );
            }

            if (dots == null) return;

            for (int i = 0; i < dots.getChildCount(); i++) {

                View dot = dots.getChildAt(i);

                GradientDrawable shape = new GradientDrawable();
                shape.setShape(GradientDrawable.OVAL);

                shape.setColor(
                        i == position ? activeColor : inactiveColor
                );

                dot.setBackground(shape);
            }
        });
    }

    // =====================================
    // NEXT IMAGE
    // =====================================

    @SimpleFunction(description = "Show the next slider image")
    public void NextImage(String id) {

        ArrayList<String> urls = sliderImages.get(id);
        Integer current = sliderPositions.get(id);

        if (urls == null || urls.isEmpty() || current == null) return;

        int position = current + 1;

        if (position >= urls.size()) {
            position = 0;
        }

        sliderPositions.put(id, position);

        loadSliderImage(id, position);
        UpdateSliderIndicator(id);

        ImageChanged(id, position + 1, urls.get(position));
    }

    // =====================================
    // PREVIOUS IMAGE
    // =====================================

    @SimpleFunction(description = "Show the previous slider image")
    public void PreviousImage(String id) {

        ArrayList<String> urls = sliderImages.get(id);
        Integer current = sliderPositions.get(id);

        if (urls == null || urls.isEmpty() || current == null) return;

        int position = current - 1;

        if (position < 0) {
            position = urls.size() - 1;
        }

        sliderPositions.put(id, position);

        loadSliderImage(id, position);
        UpdateSliderIndicator(id);

        ImageChanged(id, position + 1, urls.get(position));
    }

    // =====================================
    // SET SLIDER POSITION
    // =====================================

    @SimpleFunction(description = "Change slider to a specific image position")
    public void SetSliderPosition(String id, int position) {

        ArrayList<String> urls = sliderImages.get(id);

        if (urls == null || urls.isEmpty()) return;

        // ব্লকে 1 দিলে প্রথম ছবি
        int index = position - 1;

        if (index < 0 || index >= urls.size()) return;

        sliderPositions.put(id, index);

        loadSliderImage(id, index);
        UpdateSliderIndicator(id);

        ImageChanged(id, index + 1, urls.get(index));
    }

    // =====================================
    // GET SLIDER POSITION
    // =====================================

    @SimpleFunction(description = "Get current image position")
    public int GetSliderPosition(String id) {

        Integer position = sliderPositions.get(id);

        if (position == null) return 0;

        return position + 1;
    }

    // =====================================
    // GET SLIDER IMAGE COUNT
    // =====================================

    @SimpleFunction(description = "Get total number of slider images")
    public int GetSliderImageCount(String id) {

        ArrayList<String> urls = sliderImages.get(id);

        if (urls == null) return 0;

        return urls.size();
    }

    // =====================================
    // IMAGE CHANGED EVENT
    // =====================================

    @SimpleEvent(description = "Triggered when the slider image changes")
    public void ImageChanged(
            String id,
            int position,
            String imageUrl) {

        EventDispatcher.dispatchEvent(
                this,
                "ImageChanged",
                id,
                position,
                imageUrl
        );
    }

    // =====================================
    // START AUTO SLIDE
    // =====================================

    @SimpleFunction(description = "Start automatic image sliding")
    public void StartAutoSlide(String id, int interval) {

        StopAutoSlide(id);

        ArrayList<String> images = sliderImages.get(id);

        if (images == null || images.size() <= 1) return;

        if (interval < 500) interval = 500;

        final int delay = interval;

        Runnable task = new Runnable() {
            @Override
            public void run() {
                NextImage(id);
                sliderHandler.postDelayed(this, delay);
            }
        };

        autoSlideTasks.put(id, task);
        sliderHandler.postDelayed(task, delay);
    }

    // =====================================
    // STOP AUTO SLIDE
    // =====================================

    @SimpleFunction(description = "Stop automatic image sliding")
    public void StopAutoSlide(String id) {

        Runnable task = autoSlideTasks.remove(id);

        if (task != null) {
            sliderHandler.removeCallbacks(task);
        }
    }

    // =====================================
    // CHECK AUTO SLIDE
    // =====================================

    @SimpleFunction(description = "Check whether auto slide is running")
    public boolean IsAutoSlideRunning(String id) {
        return autoSlideTasks.containsKey(id);
    }

    // =====================================
    // ADD CHILD
    // =====================================

    @SimpleFunction(description = "Add a child UI inside another UI")
    public void AddChild(String parentId, String childId) {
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
    public void SetCorner(String id, int radius, int backgroundColor) {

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
        drawable.setStroke(convertSize(borderWidth), borderColor);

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

        if (view == null || Build.VERSION.SDK_INT < 21) return;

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
    public void SetSize(String id, int width, int height) {

        View view = findView(id);

        if (view == null) return;

        activity.runOnUiThread(() -> {

            ViewGroup.LayoutParams params = view.getLayoutParams();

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
    public void SetVisible(String id, boolean visible) {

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
    public void SetAlpha(String id, float alpha) {

        View view = findView(id);

        if (view == null) return;

        activity.runOnUiThread(() ->
                view.setAlpha(Math.max(0f, Math.min(1f, alpha)))
        );
    }

    // =====================================
    // ROTATION
    // =====================================

    @SimpleFunction
    public void SetRotation(String id, float degrees) {

        View view = findView(id);

        if (view == null) return;

        activity.runOnUiThread(() ->
                view.setRotation(degrees)
        );
    }

    // =====================================
    // CLICK SYSTEM
    // =====================================

    @SimpleFunction(description = "Enable click event for any UI")
    public void EnableClick(String id) {

        View view = findView(id);

        if (view == null) return;

        activity.runOnUiThread(() -> {

            view.setClickable(true);

            view.setOnClickListener(v -> Clicked(id));
        });
    }

    @SimpleEvent(description = "Triggered when a UI is clicked")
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
    public void EnableRipple(String id, int rippleColor) {

        View view = findView(id);

        if (view == null || Build.VERSION.SDK_INT < 21) return;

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

        StopAutoSlide(id);

        activity.runOnUiThread(() -> {

            if (view.getParent() instanceof ViewGroup) {
                ((ViewGroup) view.getParent()).removeView(view);
            }

            viewMap.remove(id);
            containerMap.remove(id);

            sliderImages.remove(id);
            sliderPositions.remove(id);
            sliderImageViews.remove(id);

            sliderDots.remove(id);
            sliderCounters.remove(id);
            sliderActiveColors.remove(id);
            sliderInactiveColors.remove(id);
            sliderIndicators.remove(id);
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

            removeDescendants(group);
        });
    }

    private void removeDescendants(ViewGroup group) {

        for (int i = 0; i < group.getChildCount(); i++) {

            View child = group.getChildAt(i);

            if (child instanceof ViewGroup) {
                removeDescendants((ViewGroup) child);
            }

            String childId = null;

            for (Map.Entry<String, View> entry : viewMap.entrySet()) {

                if (entry.getValue() == child) {
                    childId = entry.getKey();
                    break;
                }
            }

            if (childId != null) {

                StopAutoSlide(childId);

                viewMap.remove(childId);
                containerMap.remove(childId);

                sliderImages.remove(childId);
                sliderPositions.remove(childId);
                sliderImageViews.remove(childId);

                sliderDots.remove(childId);
                sliderCounters.remove(childId);
                sliderActiveColors.remove(childId);
                sliderInactiveColors.remove(childId);
                sliderIndicators.remove(childId);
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
