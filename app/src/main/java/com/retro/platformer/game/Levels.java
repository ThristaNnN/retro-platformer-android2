package com.retro.platformer.game;

import java.util.ArrayList;
import java.util.List;

public final class Levels {
    public static final int COUNT = 20;

    private Levels() {
    }

    public static Level create(int index) {
        switch (index) {
            case 0:
                return level01();
            case 1:
                return level02();
            case 2:
                return level03();
            case 3:
                return level04();
            case 4:
                return level05();
            case 5:
                return level06();
            case 6:
                return level07();
            case 7:
                return level08();
            case 8:
                return level09();
            case 9:
                return level10();
            case 10:
                return level11();
            case 11:
                return level12();
            case 12:
                return level13();
            case 13:
                return level14();
            case 14:
                return level15();
            case 15:
                return level16();
            case 16:
                return level17();
            case 17:
                return level18();
            case 18:
                return level19();
            case 19:
                return level20();
            default:
                throw new IndexOutOfBoundsException("Unknown level index: " + index);
        }
    }

    public static List<Level> createAll() {
        List<Level> levels = new ArrayList<>();
        for (int index = 0; index < COUNT; index++) {
            levels.add(create(index));
        }
        return levels;
    }

    private static Level level01() {
        return new Builder(1, "PREMIERS PAS", 60)
                .ground(0, 59)
                .coins(9, 8, 12)
                .bonus(16, 8)
                .bricks(8, 18, 20)
                .coins(7, 18, 20)
                .enemy(30, 9)
                .coins(8, 34, 37)
                .enemy(45, 9)
                .player(2, 9)
                .goal(56, 9)
                .build();
    }

    private static Level level02() {
        return new Builder(2, "PREMIER SAUT", 64)
                .ground(0, 20)
                .ground(24, 43)
                .ground(47, 63)
                .platform(8, 27, 30)
                .coins(7, 27, 30)
                .coins(8, 20, 24)
                .coins(8, 43, 47)
                .enemy(35, 9)
                .player(2, 9)
                .goal(60, 9)
                .build();
    }

    private static Level level03() {
        return new Builder(3, "PIÈCES ET BLOCS", 68)
                .ground(0, 67)
                .bricks(8, 12, 18)
                .bonus(15, 8)
                .coins(7, 12, 18)
                .platform(8, 30, 35)
                .coins(6, 30, 35)
                .enemy(32, 7)
                .enemy(26, 9)
                .spikes(9, 44, 45)
                .coins(8, 43, 46)
                .enemy(54, 9)
                .player(2, 9)
                .goal(64, 9)
                .build();
    }

    private static Level level04() {
        return new Builder(4, "LES PICS", 70)
                .ground(0, 69)
                .spikes(9, 15, 16)
                .coins(8, 14, 17)
                .enemy(25, 9)
                .platform(8, 28, 33)
                .coins(7, 28, 33)
                .spikes(9, 36, 38)
                .coins(8, 35, 39)
                .bonus(42, 8)
                .spiker(50, 9)
                .coins(8, 54, 58)
                .player(2, 9)
                .goal(66, 9)
                .build();
    }

    private static Level level05() {
        return new Builder(5, "EN HAUT", 72)
                .ground(0, 18)
                .ground(22, 40)
                .ground(44, 71)
                .platform(8, 17, 23)
                .coins(7, 18, 22)
                .platform(7, 32, 36)
                .coins(6, 32, 36)
                .platform(8, 39, 45)
                .coins(7, 40, 44)
                .enemy(30, 9)
                .spiker(52, 9)
                .bonus(58, 8)
                .bonus(60, 8)
                .coins(7, 58, 60)
                .player(2, 9)
                .goal(68, 9)
                .build();
    }

    private static Level level06() {
        return new Builder(6, "DOUBLE PÉRIL", 74)
                .ground(0, 15)
                .ground(19, 35)
                .ground(39, 55)
                .ground(59, 73)
                .platform(8, 14, 20)
                .platform(8, 34, 40)
                .platform(8, 54, 60)
                .coins(7, 15, 19)
                .coins(7, 35, 39)
                .coins(7, 55, 59)
                .spikes(9, 26, 27)
                .enemy(24, 9)
                .spiker(45, 9)
                .enemy(65, 9)
                .player(2, 9)
                .goal(70, 9)
                .build();
    }

    private static Level level07() {
        return new Builder(7, "LE CHÂTEAU", 76)
                .ground(0, 75)
                .bricks(8, 10, 16)
                .bonus(13, 8)
                .platform(7, 22, 28)
                .coins(6, 22, 28)
                .enemy(25, 6)
                .spikes(9, 33, 35)
                .platform(8, 32, 37)
                .coins(7, 32, 37)
                .enemy(42, 9)
                .enemy(50, 9)
                .spiker(58, 9)
                .bricks(8, 62, 68)
                .bonus(65, 8)
                .player(2, 9)
                .goal(72, 9)
                .build();
    }

    private static Level level08() {
        return new Builder(8, "LE GRAND VIDE", 78)
                .ground(0, 14)
                .ground(18, 30)
                .ground(34, 46)
                .ground(50, 62)
                .ground(66, 77)
                .platform(8, 13, 19)
                .platform(8, 29, 35)
                .platform(8, 45, 51)
                .platform(8, 61, 67)
                .coins(7, 14, 18)
                .coins(7, 30, 34)
                .coins(7, 46, 50)
                .coins(7, 62, 66)
                .enemy(17, 7)
                .enemy(33, 7)
                .spiker(40, 9)
                .enemy(49, 7)
                .enemy(65, 7)
                .player(2, 9)
                .goal(74, 9)
                .build();
    }

    private static Level level09() {
        return new Builder(9, "PATROUILLE", 80)
                .ground(0, 79)
                .enemy(12, 9)
                .platform(8, 15, 21)
                .coins(7, 15, 21)
                .enemy(18, 7)
                .enemy(28, 9)
                .spikes(9, 34, 36)
                .platform(8, 33, 38)
                .spiker(44, 9)
                .platform(7, 48, 54)
                .coins(6, 48, 54)
                .enemy(51, 6)
                .spikes(9, 60, 62)
                .platform(8, 59, 64)
                .coins(7, 59, 64)
                .enemy(70, 9)
                .player(2, 9)
                .goal(76, 9)
                .build();
    }

    private static Level level10() {
        return new Builder(10, "MI-PARCOURS", 84)
                .ground(0, 17)
                .ground(21, 37)
                .ground(41, 57)
                .ground(61, 83)
                .platform(8, 16, 22)
                .platform(8, 36, 42)
                .platform(8, 56, 62)
                .coins(7, 17, 21)
                .coins(7, 37, 41)
                .coins(7, 57, 61)
                .bonus(31, 8)
                .enemy(28, 9)
                .spiker(47, 9)
                .spikes(9, 50, 52)
                .platform(8, 49, 53)
                .coins(7, 49, 53)
                .enemy(68, 9)
                .spiker(75, 9)
                .player(2, 9)
                .goal(80, 9)
                .build();
    }

    private static Level level11() {
        return new Builder(11, "BLOCS MYSTÈRE", 84)
                .ground(0, 83)
                .bricks(8, 8, 14)
                .bonus(11, 8)
                .coins(7, 8, 14)
                .platform(7, 20, 26)
                .coins(6, 20, 26)
                .enemy(23, 6)
                .spikes(9, 32, 34)
                .platform(8, 31, 36)
                .coins(7, 31, 36)
                .bonus(40, 8)
                .bricks(8, 42, 46)
                .bonus(44, 8)
                .spiker(52, 9)
                .platform(7, 58, 64)
                .coins(6, 58, 64)
                .enemy(61, 6)
                .enemy(70, 9)
                .player(2, 9)
                .goal(80, 9)
                .build();
    }

    private static Level level12() {
        return new Builder(12, "SAUTS PÉRILLEUX", 86)
                .ground(0, 16)
                .ground(20, 34)
                .ground(38, 52)
                .ground(56, 70)
                .ground(74, 85)
                .platform(8, 15, 21)
                .platform(8, 33, 39)
                .platform(8, 51, 57)
                .platform(8, 69, 75)
                .coins(7, 16, 20)
                .coins(7, 34, 38)
                .coins(7, 52, 56)
                .coins(7, 70, 74)
                .enemy(26, 9)
                .spiker(45, 9)
                .spikes(9, 60, 61)
                .enemy(63, 9)
                .spiker(79, 9)
                .player(2, 9)
                .goal(82, 9)
                .build();
    }

    private static Level level13() {
        return new Builder(13, "LA FORTERESSE", 88)
                .ground(0, 87)
                .bricks(8, 10, 18)
                .bonus(13, 8)
                .bonus(16, 8)
                .enemy(24, 9)
                .platform(7, 28, 35)
                .coins(6, 28, 35)
                .spiker(31, 6)
                .spikes(9, 40, 42)
                .platform(8, 39, 44)
                .coins(7, 39, 44)
                .bricks(8, 48, 54)
                .bonus(51, 8)
                .enemy(60, 9)
                .spiker(68, 9)
                .platform(7, 72, 78)
                .coins(6, 72, 78)
                .enemy(75, 6)
                .player(2, 9)
                .goal(84, 9)
                .build();
    }

    private static Level level14() {
        return new Builder(14, "PARCOURS PÉRILLEUX", 90)
                .ground(0, 13)
                .ground(17, 29)
                .ground(33, 45)
                .ground(49, 61)
                .ground(65, 77)
                .ground(81, 89)
                .platform(8, 12, 18)
                .platform(8, 28, 34)
                .platform(8, 44, 50)
                .platform(8, 60, 66)
                .platform(8, 76, 82)
                .coins(7, 13, 17)
                .coins(7, 29, 33)
                .coins(7, 45, 49)
                .coins(7, 61, 65)
                .coins(7, 77, 81)
                .enemy(15, 7)
                .spiker(24, 9)
                .enemy(31, 7)
                .spiker(40, 9)
                .enemy(47, 7)
                .spiker(56, 9)
                .enemy(63, 7)
                .spiker(72, 9)
                .player(2, 9)
                .goal(86, 9)
                .build();
    }

    private static Level level15() {
        return new Builder(15, "QUINZE SANS FAUTE", 92)
                .ground(0, 20)
                .ground(24, 44)
                .ground(48, 68)
                .ground(72, 91)
                .platform(8, 19, 25)
                .platform(8, 43, 49)
                .platform(8, 67, 73)
                .coins(7, 20, 24)
                .coins(7, 44, 48)
                .coins(7, 68, 72)
                .bonus(10, 8)
                .enemy(15, 9)
                .spikes(9, 30, 32)
                .platform(8, 29, 33)
                .coins(7, 29, 33)
                .enemy(38, 9)
                .bonus(40, 8)
                .spikes(9, 54, 56)
                .platform(8, 53, 57)
                .spiker(62, 9)
                .spikes(9, 78, 80)
                .platform(8, 77, 81)
                .coins(7, 77, 81)
                .enemy(85, 9)
                .player(2, 9)
                .goal(88, 9)
                .build();
    }

    private static Level level16() {
        return new Builder(16, "LES JUMEAUX", 94)
                .ground(0, 93)
                .enemy(15, 9)
                .enemy(20, 9)
                .platform(8, 24, 30)
                .coins(7, 24, 30)
                .spiker(35, 9)
                .spiker(40, 9)
                .bricks(8, 44, 50)
                .bonus(47, 8)
                .enemy(55, 9)
                .enemy(60, 9)
                .platform(7, 64, 70)
                .coins(6, 64, 70)
                .spiker(67, 6)
                .spikes(9, 75, 77)
                .platform(8, 74, 79)
                .enemy(85, 9)
                .spiker(88, 9)
                .player(2, 9)
                .goal(90, 9)
                .build();
    }

    private static Level level17() {
        return new Builder(17, "LE LABYRINTHE", 96)
                .ground(0, 95)
                .platform(8, 12, 18)
                .platform(6, 16, 22)
                .coins(5, 16, 22)
                .enemy(19, 5)
                .platform(8, 26, 32)
                .platform(6, 30, 36)
                .coins(5, 30, 36)
                .spikes(9, 40, 43)
                .platform(8, 39, 45)
                .coins(7, 39, 45)
                .bonus(50, 8)
                .bricks(8, 52, 58)
                .platform(6, 54, 60)
                .coins(5, 54, 60)
                .spiker(57, 5)
                .enemy(70, 9)
                .spiker(80, 9)
                .platform(8, 84, 90)
                .coins(7, 84, 90)
                .player(2, 9)
                .goal(92, 9)
                .build();
    }

    private static Level level18() {
        return new Builder(18, "L’ÉPREUVE", 98)
                .ground(0, 15)
                .ground(19, 33)
                .ground(37, 51)
                .ground(55, 69)
                .ground(73, 97)
                .platform(8, 14, 20)
                .platform(8, 32, 38)
                .platform(8, 50, 56)
                .platform(8, 68, 74)
                .coins(7, 15, 19)
                .coins(7, 33, 37)
                .coins(7, 51, 55)
                .coins(7, 69, 73)
                .spikes(9, 25, 27)
                .platform(8, 24, 28)
                .enemy(30, 9)
                .spiker(43, 9)
                .spikes(9, 60, 62)
                .platform(8, 59, 63)
                .enemy(66, 9)
                .spiker(80, 9)
                .enemy(86, 9)
                .spikes(9, 90, 92)
                .platform(8, 89, 93)
                .coins(7, 89, 93)
                .player(2, 9)
                .goal(94, 9)
                .build();
    }

    private static Level level19() {
        return new Builder(19, "DERNIER SOUFFLE", 100)
                .ground(0, 17)
                .ground(21, 39)
                .ground(43, 61)
                .ground(65, 83)
                .ground(87, 99)
                .platform(8, 16, 22)
                .platform(8, 38, 44)
                .platform(8, 60, 66)
                .platform(8, 82, 88)
                .coins(7, 17, 21)
                .coins(7, 39, 43)
                .coins(7, 61, 65)
                .coins(7, 83, 87)
                .bricks(8, 25, 31)
                .bonus(28, 8)
                .enemy(35, 9)
                .spiker(48, 9)
                .spikes(9, 53, 55)
                .platform(8, 52, 56)
                .enemy(75, 9)
                .spiker(79, 9)
                .bricks(8, 90, 95)
                .bonus(92, 8)
                .spiker(97, 9)
                .player(2, 9)
                .goal(96, 9)
                .build();
    }

    private static Level level20() {
        return new Builder(20, "LE DRAPEAU FINAL", 110)
                .ground(0, 16)
                .ground(20, 36)
                .ground(40, 56)
                .ground(60, 76)
                .ground(80, 96)
                .ground(100, 109)
                .platform(8, 15, 21)
                .platform(8, 35, 41)
                .platform(8, 55, 61)
                .platform(8, 75, 81)
                .platform(8, 95, 101)
                .coins(7, 16, 20)
                .coins(7, 36, 40)
                .coins(7, 56, 60)
                .coins(7, 76, 80)
                .coins(7, 96, 100)
                .enemy(12, 9)
                .bricks(8, 24, 30)
                .bonus(27, 8)
                .spiker(33, 9)
                .spikes(9, 45, 47)
                .platform(8, 44, 48)
                .enemy(52, 9)
                .spiker(65, 9)
                .spikes(9, 69, 71)
                .platform(8, 68, 72)
                .coins(7, 68, 72)
                .enemy(85, 9)
                .spiker(89, 9)
                .bricks(8, 102, 105)
                .bonus(104, 8)
                .player(2, 9)
                .goal(106, 9)
                .build();
    }

    private static final class Builder {
        private final int number;
        private final String name;
        private final int width;
        private final char[][] tiles;

        private Builder(int number, String name, int width) {
            this.number = number;
            this.name = name;
            this.width = width;
            this.tiles = new char[Level.ROW_COUNT][width];
            for (int row = 0; row < Level.ROW_COUNT; row++) {
                for (int column = 0; column < width; column++) {
                    tiles[row][column] = Level.EMPTY;
                }
            }
        }

        private Builder ground(int from, int to) {
            fill(10, from, to, Level.SOLID);
            return fill(11, from, to, Level.SOLID);
        }

        private Builder platform(int row, int from, int to) {
            return fill(row, from, to, Level.SOLID);
        }

        private Builder bricks(int row, int from, int to) {
            return fill(row, from, to, Level.BRICK);
        }

        private Builder coins(int row, int from, int to) {
            return fill(row, from, to, Level.COIN);
        }

        private Builder spikes(int row, int from, int to) {
            return fill(row, from, to, Level.SPIKES);
        }

        private Builder bonus(int column, int row) {
            return put(column, row, Level.BONUS);
        }

        private Builder enemy(int column, int row) {
            return put(column, row, Level.ENEMY);
        }

        private Builder spiker(int column, int row) {
            return put(column, row, Level.SPIKER);
        }

        private Builder player(int column, int row) {
            return put(column, row, Level.PLAYER);
        }

        private Builder goal(int column, int row) {
            return put(column, row, Level.GOAL);
        }

        private Builder fill(int row, int from, int to, char tile) {
            for (int column = from; column <= to; column++) {
                put(column, row, tile);
            }
            return this;
        }

        private Builder put(int column, int row, char tile) {
            if (column < 0 || column >= width || row < 0 || row >= Level.ROW_COUNT) {
                throw new IndexOutOfBoundsException("Invalid tile in level " + number);
            }
            tiles[row][column] = tile;
            return this;
        }

        private Level build() {
            String[] rows = new String[Level.ROW_COUNT];
            for (int row = 0; row < Level.ROW_COUNT; row++) {
                rows[row] = new String(tiles[row]);
            }
            return Level.parse(number, name, rows);
        }
    }
}
