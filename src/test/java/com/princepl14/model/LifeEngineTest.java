package com.princepl14.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("LifeEngine")
class LifeEngineTest {
    @Test
    @DisplayName("Стабильный блок 2x2 достигает MAX_AGE (4) и вызывает автостоп")
    void blockShouldReachMaxAgeAndTriggerAutoStop(){
        LifeEngine engine = new LifeEngine(10, 10);
        //Квадратик
        engine.setCell(2, 2, LifeEngine.NEWBORN_AGE);
        engine.setCell(2, 3, LifeEngine.NEWBORN_AGE);
        engine.setCell(3, 2, LifeEngine.NEWBORN_AGE);
        engine.setCell(3, 3, LifeEngine.NEWBORN_AGE);
        boolean stabilized = false;
        for(int i = 0; i < 5; i++){
            stabilized = engine.step();
        }
        assertEquals(LifeEngine.OLD_AGE, engine.getCellAge(2, 2));
        assertTrue(stabilized);
    }
    @Test
    @DisplayName("Мигалка-осциллятор отлавливается историей на 5-м шаге")
    void blinkerShouldTriggerCycleDetectionOnSecondStep(){
        LifeEngine engine = new LifeEngine(10, 10);
        engine.setCell(5, 4, LifeEngine.NEWBORN_AGE);
        engine.setCell(5, 5, LifeEngine.NEWBORN_AGE);
        engine.setCell(5, 6, LifeEngine.NEWBORN_AGE);
        assertFalse(engine.step());
        assertFalse(engine.step());
        assertFalse(engine.step());
        assertFalse(engine.step());
        assertTrue(engine.step());
    }
    @Test
    @DisplayName("Тороидальная топология: противоположные углы поля связаны")
    void toroidalCornersShouldBeConnected(){
        LifeEngine engine = new LifeEngine(10, 10);
        engine.setCell(0, 0, LifeEngine.NEWBORN_AGE);
        engine.setCell(0, 9, LifeEngine.NEWBORN_AGE);
        engine.setCell(9, 0, LifeEngine.NEWBORN_AGE);
        engine.step();
        assertEquals(LifeEngine.NEWBORN_AGE, engine.getCellAge(9,9));
    }
}