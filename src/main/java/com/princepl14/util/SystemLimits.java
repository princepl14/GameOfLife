package com.princepl14.util;

import java.awt.*;

public class SystemLimits {

    private static final int MIN_SIZE = 10;

    private final int maxColumnsByScreen;
    private final int maxRowsByScreen;

    public SystemLimits(int size){
        Rectangle usableBounds = GraphicsEnvironment
                .getLocalGraphicsEnvironment().getMaximumWindowBounds();
        this.maxColumnsByScreen = Math.max(MIN_SIZE, (usableBounds.width - 20) / size);
        this.maxRowsByScreen = Math.max(MIN_SIZE, (usableBounds.height - 60) / size);
    }

    public void validateGrid(int rows, int columns){
        if(rows < MIN_SIZE || columns < MIN_SIZE){
            throw new IllegalArgumentException(
                    "Слишком маленькое поле! Минимум: " + MIN_SIZE + "x" + MIN_SIZE);
        }
        long requiredBytes = ((long) rows * columns * 1L + (long) rows *24L) * 2L;
        Runtime runtime = Runtime.getRuntime();
        long usedMemory = runtime.totalMemory() - runtime.freeMemory();
        long availableMemory = runtime.maxMemory() - usedMemory;
        long safeBytes = availableMemory / 4;
        if(requiredBytes > safeBytes){
            throw new IllegalArgumentException(
              "Такой мир потребуется слишком много ОЗУ!"
            );
        }
        if(columns > maxColumnsByScreen || rows > maxRowsByScreen){
            throw new IllegalArgumentException(String.format(
                    "Поле %dx%d не поместится на монитор! Максимум для вашего экрана: %dx%d",
                    columns, rows, maxColumnsByScreen, maxRowsByScreen)
            );
        }
    }
    public int getMaxColumnsByScreen(){return maxColumnsByScreen;}
    public int getMaxRowsByScreen(){return maxRowsByScreen;}
}
