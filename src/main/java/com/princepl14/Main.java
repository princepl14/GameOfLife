package com.princepl14;

import com.princepl14.ui.GamePanel;
import com.princepl14.util.SystemLimits;

import javax.swing.*;
import java.awt.*;

public class Main {
    static void main(){
        SwingUtilities.invokeLater(() -> {
            SystemLimits limits = new SystemLimits(GamePanel.CELL_SIZE);
            int introRows = Math.min(60, limits.getMaxRowsByScreen());
            int introCols = Math.min(100, limits.getMaxColumnsByScreen());
            JFrame introFrame = new JFrame("Свет и Тьма");
            introFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            introFrame.setResizable(false);
            GamePanel introPanel = new GamePanel(introRows, introCols, () -> startMainGame(limits));
            introFrame.add(introPanel);
            introFrame.pack();
            introFrame.setLocationRelativeTo(null);
            introFrame.setVisible(true);
        });
    }
    private static Dimension askGridSize(SystemLimits limits){
        while(true){
            String input = JOptionPane.showInputDialog(
                    null,
                    String.format("Введите размер поля (Ширина х Высота)." +
                                    "\nМаксимум для вашего экрана: %dx%d",
                            limits.getMaxColumnsByScreen(), limits.getMaxRowsByScreen()),
                    "Настройки мира",
                    JOptionPane.QUESTION_MESSAGE
            );
            if (input == null){
                return new Dimension(50,50);
            }
            try{
                String[] parts = input.trim().toLowerCase().split("[xx\\s*]+");
                if(parts.length != 2){
                    throw new IllegalArgumentException(
                            "Введите два числа через \"x\", например: 60х40");
                }
                int columns = Integer.parseInt(parts[0]);
                int rows = Integer.parseInt(parts[1]);
                limits.validateGrid(rows, columns);
                return new Dimension(columns, rows);
            } catch (NumberFormatException e){
                JOptionPane.showMessageDialog(
                        null,
                        "Введите целые числа, например: 40х70"
                );
            } catch (IllegalArgumentException e){
                JOptionPane.showMessageDialog(
                        null,
                        e.getMessage(), "Ограничение системы", JOptionPane.WARNING_MESSAGE
                );
            }
        }
    }
    private static void startMainGame(SystemLimits limits) {
        Dimension gridSize = askGridSize(limits);
        JFrame frame = new JFrame("Игра \"Жизнь\"");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.add(new GamePanel(gridSize.height, gridSize.width));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}