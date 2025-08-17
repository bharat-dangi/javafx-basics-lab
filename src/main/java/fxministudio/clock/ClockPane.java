package fxministudio.clock;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.*;
import javafx.geometry.Insets;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.util.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ClockPane extends Pane { // reusable analog clock component
    private final IntegerProperty hour = new SimpleIntegerProperty(); // public bindable hour
    private final IntegerProperty minute = new SimpleIntegerProperty(); // public bindable minute
    private final IntegerProperty second = new SimpleIntegerProperty(); // public bindable second
    private final BooleanProperty running = new SimpleBooleanProperty(true); // property to control ticking
    private final BooleanProperty dark = new SimpleBooleanProperty(false); // property to control palette
    private final Timeline timer; // timeline that advances the clock
    private final Circle dial = new Circle(); // outer dial circle
    private final Line hourHand = new Line(); // hour hand line
    private final Line minuteHand = new Line(); // minute hand line
    private final Line secondHand = new Line(); // second hand line
    private final List<Line> ticks = new ArrayList<>(); // collection of tick marks

    public ClockPane() { // constructor initializes drawing and behavior
        setPadding(new Insets(10)); // add small padding around dial
        getChildren().addAll(dial, hourHand, minuteHand, secondHand); // add base nodes to scene graph
        for (int i = 0; i < 60; i++) { // pre-create 60 tick marks
            Line t = new Line(); // create tick line
            ticks.add(t); // store tick
            getChildren().add(t); // add tick to pane
        }

        // 1) Initialize timer BEFORE any listener that references it (fixes the compile
        // error).
        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> tick())); // fire once per second
        timer.setCycleCount(Timeline.INDEFINITE); // run forever while running
        timer.play(); // start ticking by default

        // 2) Now it’s safe to add listeners that use timer.
        widthProperty().addListener((o, a, b) -> layoutClock()); // recompute layout on width change
        heightProperty().addListener((o, a, b) -> layoutClock()); // recompute layout on height change
        dark.addListener((o, a, b) -> applyStyle()); // switch palette when dark property toggles
        running.addListener((o, a, b) -> {
            if (b)
                timer.play();
            else
                timer.pause();
        }); // control timeline when running changes

        layoutClock(); // compute initial dial/ticks so hands have valid geometry
        tick(); // initialize hands to current time
        applyStyle(); // set default colors based on theme
    }

    private void tick() { // update time properties and rotate hands
        LocalTime now = LocalTime.now(); // read system time
        setHour(now.getHour()); // update hour value
        setMinute(now.getMinute()); // update minute value
        setSecond(now.getSecond()); // update second value
        layoutHands(); // position hands based on new time
    }

    private void layoutClock() { // compute dial and tick mark geometry
        double w = getWidth() - getPadding().getLeft() - getPadding().getRight(); // compute drawable width
        double h = getHeight() - getPadding().getTop() - getPadding().getBottom(); // compute drawable height
        double size = Math.max(100, Math.min(w, h)); // keep a sensible minimum size
        double cx = getPadding().getLeft() + size / 2; // compute center x
        double cy = getPadding().getTop() + size / 2; // compute center y
        double r = size / 2 - 6; // compute dial radius with margin

        dial.setCenterX(cx); // set dial center x
        dial.setCenterY(cy); // set dial center y
        dial.setRadius(r); // set dial radius

        for (int i = 0; i < 60; i++) { // position each tick
            double angle = Math.toRadians(i * 6); // compute angle in radians
            double inner = r - (i % 5 == 0 ? 12 : 6); // longer for hour ticks
            double x1 = cx + inner * Math.sin(angle); // compute inner x
            double y1 = cy - inner * Math.cos(angle); // compute inner y
            double x2 = cx + r * Math.sin(angle); // compute outer x
            double y2 = cy - r * Math.cos(angle); // compute outer y
            Line t = ticks.get(i); // get tick line
            t.setStartX(x1);
            t.setStartY(y1);
            t.setEndX(x2);
            t.setEndY(y2); // set tick coordinates
            t.setStrokeWidth(i % 5 == 0 ? 2 : 1); // make hour ticks thicker
        }

        layoutHands(); // refresh hands after resizing
    }

    private void layoutHands() { // compute hand endpoints using current time
        double cx = dial.getCenterX(); // read center x
        double cy = dial.getCenterY(); // read center y
        double r = dial.getRadius(); // read radius

        double secAngle = Math.toRadians(getSecond() * 6); // seconds to angle
        double minAngle = Math.toRadians((getMinute() + getSecond() / 60.0) * 6); // minutes with seconds offset
        double hourAngle = Math.toRadians(((getHour() % 12) + getMinute() / 60.0) * 30); // hours with minute offset

        setHand(secondHand, cx, cy, r * 0.9, secAngle); // set long thin second hand
        setHand(minuteHand, cx, cy, r * 0.75, minAngle); // set medium minute hand
        setHand(hourHand, cx, cy, r * 0.55, hourAngle); // set short thick hour hand

        secondHand.setStrokeWidth(1); // thin second hand stroke
        minuteHand.setStrokeWidth(3); // medium minute hand stroke
        hourHand.setStrokeWidth(5); // thick hour hand stroke
    }

    private void setHand(Line hand, double cx, double cy, double length, double angle) { // set one hand geometry
        double x2 = cx + length * Math.sin(angle); // compute end x
        double y2 = cy - length * Math.cos(angle); // compute end y
        hand.setStartX(cx);
        hand.setStartY(cy);
        hand.setEndX(x2);
        hand.setEndY(y2); // update line endpoints
    }

    private void applyStyle() { // apply colors based on dark flag
        Color bg = dark.get() ? Color.web("#1e1e1e") : Color.WHITE; // choose dial background
        Color fg = dark.get() ? Color.web("#e6e6e6") : Color.web("#333333"); // choose tick and hand color
        Color sec = dark.get() ? Color.ORANGERED : Color.RED; // choose second hand color
        dial.setFill(bg); // paint dial background
        dial.setStroke(fg); // outline the dial
        ticks.forEach(t -> t.setStroke(fg)); // recolor all ticks
        hourHand.setStroke(fg); // recolor hour hand
        minuteHand.setStroke(fg); // recolor minute hand
        secondHand.setStroke(sec); // recolor second hand
    }

    public int getHour() {
        return hour.get();
    } // public getter for hour

    public void setHour(int value) {
        hour.set(value);
    } // public setter for hour

    public IntegerProperty hourProperty() {
        return hour;
    } // expose hour property

    public int getMinute() {
        return minute.get();
    } // public getter for minute

    public void setMinute(int value) {
        minute.set(value);
    } // public setter for minute

    public IntegerProperty minuteProperty() {
        return minute;
    } // expose minute property

    public int getSecond() {
        return second.get();
    } // public getter for second

    public void setSecond(int value) {
        second.set(value);
    } // public setter for second

    public IntegerProperty secondProperty() {
        return second;
    } // expose second property

    public boolean isRunning() {
        return running.get();
    } // getter for running flag

    public void setRunning(boolean value) {
        running.set(value);
    } // setter for running flag

    public BooleanProperty runningProperty() {
        return running;
    } // expose running property

    public boolean isDark() {
        return dark.get();
    } // getter for dark theme flag

    public void setDark(boolean value) {
        dark.set(value);
        applyStyle();
    } // setter for dark theme flag

    public BooleanProperty darkProperty() {
        return dark;
    } // expose dark property
}
