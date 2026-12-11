package com.princepl14.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SystemLimits")
class SystemLimitsTest {
    private SystemLimits limits;
    @BeforeEach
    void setUp(){
        limits = new SystemLimits(12);
    }

    @Test
    @DisplayName("Минимально допустимый размер 10x10 проходит проверку без ошибок")
    void minGridSizeShouldPassValidation() {
        assertDoesNotThrow(() -> limits.validateGrid(10, 10));
    }
    @Test
    @DisplayName("Слишком маленькое поле отклоняется с исключением")
    void tooSmallGridShouldThrowException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> limits.validateGrid(5, 5)
        );
        assertTrue(exception.getMessage().contains("Слишком маленькое поле"));
    }
    @Test
    @DisplayName("Гигантское поле 99999x99999 отклоняется из-за нехватки ОЗУ")
    void hugeGridShouldThrowOutOfMemoryGuardException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> limits.validateGrid(99999, 99999)
        );
        assertTrue(exception.getMessage().contains("Такой мир потребуется слишком много ОЗУ!"));
    }
    @Test
    @DisplayName("Поле, превышающее размер экрана на 1 клетку, отклоняется проверкой монитора")
    void gridExceedingScreenBoundsShouldThrowException() {
        int tooManyRows = limits.getMaxRowsByScreen() + 1;
        int validCols = limits.getMaxColumnsByScreen();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> limits.validateGrid(tooManyRows, validCols)
        );

        assertTrue(exception.getMessage().contains("не поместится на монитор"));
    }
}