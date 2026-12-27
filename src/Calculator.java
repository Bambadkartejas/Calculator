import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Simple desktop calculator built with Java Swing.
 * Supports addition, subtraction, multiplication, division, decimals,
 * sign toggle, backspace, chained operations, and keyboard shortcuts.
 */
public class Calculator extends JFrame {

    private static final Color BODY_COLOR = new Color(24, 48, 98);
    private static final Color DISPLAY_BG = new Color(206, 222, 200);
    private static final Color DISPLAY_BORDER = new Color(13, 28, 60);
    private static final Color DISPLAY_TEXT = new Color(22, 34, 26);
    private static final Color EXPRESSION_TEXT = new Color(64, 82, 66);

    private static final Color DIGIT_BG = new Color(248, 250, 252);
    private static final Color DIGIT_HOVER = new Color(226, 232, 240);
    private static final Color DIGIT_PRESS = new Color(203, 213, 225);
    private static final Color DIGIT_FG = new Color(20, 33, 61);

    private static final Color OPERATOR_BG = new Color(245, 146, 32);
    private static final Color OPERATOR_HOVER = new Color(252, 165, 62);
    private static final Color OPERATOR_PRESS = new Color(214, 118, 16);
    private static final Color OPERATOR_FG = Color.WHITE;

    private static final Color UTILITY_BG = new Color(56, 84, 142);
    private static final Color UTILITY_HOVER = new Color(72, 104, 168);
    private static final Color UTILITY_PRESS = new Color(41, 65, 114);
    private static final Color UTILITY_FG = Color.WHITE;

    private static final Color CLEAR_BG = new Color(214, 72, 66);
    private static final Color CLEAR_HOVER = new Color(230, 92, 86);
    private static final Color CLEAR_PRESS = new Color(180, 52, 48);
    private static final Color CLEAR_FG = Color.WHITE;

    private static final int MAX_INPUT_DIGITS = 14;
    private static final MathContext CALC_CONTEXT = new MathContext(16, RoundingMode.HALF_UP);

    private final CalculatorEngine engine = new CalculatorEngine();
    private final JLabel expressionLabel = new JLabel(" ", SwingConstants.RIGHT);
    private final JLabel displayLabel = new JLabel("0", SwingConstants.RIGHT);

    public Calculator() {
        super("Simple Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(BODY_COLOR);
        root.setBorder(BorderFactory.createEmptyBorder(20, 18, 20, 18));

        JPanel displayWrapper = new JPanel(new BorderLayout());
        displayWrapper.setOpaque(false);
        displayWrapper.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));
        displayWrapper.add(createDisplayPanel(), BorderLayout.CENTER);

        root.add(displayWrapper, BorderLayout.NORTH);
        root.add(createButtonGrid(), BorderLayout.CENTER);

        setContentPane(root);
        registerKeyboardShortcuts(root);

        pack();
        setLocationRelativeTo(null);
        refreshDisplay();
    }

    private JPanel createDisplayPanel() {
        JPanel lcd = new JPanel(new BorderLayout(0, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(DISPLAY_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(DISPLAY_BORDER);
                g2.setStroke(new BasicStroke(3f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 16, 16);
                g2.dispose();
            }
        };
        lcd.setOpaque(false);
        lcd.setPreferredSize(new Dimension(310, 92));
        lcd.setBorder(BorderFactory.createEmptyBorder(10, 18, 12, 18));

        expressionLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        expressionLabel.setForeground(EXPRESSION_TEXT);
        expressionLabel.setVerticalAlignment(SwingConstants.TOP);

        displayLabel.setFont(new Font("Monospaced", Font.BOLD, 38));
        displayLabel.setForeground(DISPLAY_TEXT);
        displayLabel.setVerticalAlignment(SwingConstants.BOTTOM);

        lcd.add(expressionLabel, BorderLayout.NORTH);
        lcd.add(displayLabel, BorderLayout.CENTER);
        return lcd;
    }

    private JPanel createButtonGrid() {
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);

        String[][] rows = {
                {"C", "⌫", "±", "÷"},
                {"7", "8", "9", "×"},
                {"4", "5", "6", "−"},
                {"1", "2", "3", "+"}
        };

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(5, 5, 5, 5);

        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < rows[r].length; c++) {
                String label = rows[r][c];
                gbc.gridx = c;
                gbc.gridy = r;
                gbc.gridwidth = 1;
                grid.add(createButton(label), gbc);
            }
        }

        // Bottom row: wide "0", ".", "="
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        grid.add(createButton("0"), gbc);

        gbc.gridx = 2;
        gbc.gridwidth = 1;
        grid.add(createButton("."), gbc);

        gbc.gridx = 3;
        gbc.gridwidth = 1;
        grid.add(createButton("="), gbc);

        return grid;
    }

    private JButton createButton(String text) {
        Color bg;
        Color hover;
        Color press;
        Color fg;
        Font font;

        switch (text) {
            case "C":
                bg = CLEAR_BG;
                hover = CLEAR_HOVER;
                press = CLEAR_PRESS;
                fg = CLEAR_FG;
                font = new Font("SansSerif", Font.BOLD, 20);
                break;
            case "⌫":
            case "±":
                bg = UTILITY_BG;
                hover = UTILITY_HOVER;
                press = UTILITY_PRESS;
                fg = UTILITY_FG;
                font = new Font("SansSerif", Font.BOLD, 20);
                break;
            case "+":
            case "−":
            case "×":
            case "÷":
            case "=":
                bg = OPERATOR_BG;
                hover = OPERATOR_HOVER;
                press = OPERATOR_PRESS;
                fg = OPERATOR_FG;
                font = new Font("SansSerif", Font.BOLD, 24);
                break;
            default:
                bg = DIGIT_BG;
                hover = DIGIT_HOVER;
                press = DIGIT_PRESS;
                fg = DIGIT_FG;
                font = new Font("SansSerif", Font.BOLD, 22);
                break;
        }

        RoundedButton button = new RoundedButton(text, bg, hover, press, fg);
        button.setFont(font);
        int width = "0".equals(text) ? 152 : 70;
        button.setPreferredSize(new Dimension(width, 60));
        button.addActionListener(e -> handleCommand(text));
        return button;
    }

    private void registerKeyboardShortcuts(JComponent root) {
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();

        for (char d = '0'; d <= '9'; d++) {
            String key = String.valueOf(d);
            bindKey(im, am, KeyStroke.getKeyStroke(d), "digit_" + key, () -> handleCommand(key));
        }

        bindKey(im, am, KeyStroke.getKeyStroke('.'), "dot", () -> handleCommand("."));
        bindKey(im, am, KeyStroke.getKeyStroke('+'), "add", () -> handleCommand("+"));
        bindKey(im, am, KeyStroke.getKeyStroke('-'), "sub", () -> handleCommand("−"));
        bindKey(im, am, KeyStroke.getKeyStroke('*'), "mul", () -> handleCommand("×"));
        bindKey(im, am, KeyStroke.getKeyStroke('/'), "div", () -> handleCommand("÷"));
        bindKey(im, am, KeyStroke.getKeyStroke('='), "eq_char", () -> handleCommand("="));
        bindKey(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "eq_enter", () -> handleCommand("="));
        bindKey(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), "backspace", () -> handleCommand("⌫"));
        bindKey(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "clear_esc", () -> handleCommand("C"));
        bindKey(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_C, 0), "clear_c", () -> handleCommand("C"));
    }

    private void bindKey(InputMap im, ActionMap am, KeyStroke stroke, String name, Runnable action) {
        im.put(stroke, name);
        am.put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    private void handleCommand(String command) {
        switch (command) {
            case "C":
                engine.clear();
                break;
            case "⌫":
                engine.backspace();
                break;
            case "±":
                engine.toggleSign();
                break;
            case ".":
                engine.inputDecimal();
                break;
            case "+":
            case "−":
            case "×":
            case "÷":
                engine.setOperator(command);
                break;
            case "=":
                engine.equalsPressed();
                break;
            default:
                if (command.length() == 1 && Character.isDigit(command.charAt(0))) {
                    engine.inputDigit(command.charAt(0));
                }
                break;
        }
        refreshDisplay();
    }

    private void refreshDisplay() {
        String text = engine.getDisplayText();
        String expr = engine.getExpressionText();

        expressionLabel.setText(expr.isEmpty() ? " " : expr);
        displayLabel.setText(text);

        int fontSize = 38;
        if (text.length() > 15) {
            fontSize = 18;
        } else if (text.length() > 12) {
            fontSize = 22;
        } else if (text.length() > 9) {
            fontSize = 28;
        }
        displayLabel.setFont(new Font("Monospaced", Font.BOLD, fontSize));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Calculator().setVisible(true));
    }

    /**
     * Custom rounded flat button with hover and pressed visual feedback.
     */
    private static class RoundedButton extends JButton {
        private final Color baseColor;
        private final Color hoverColor;
        private final Color pressColor;

        RoundedButton(String text, Color baseColor, Color hoverColor, Color pressColor, Color textColor) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            this.pressColor = pressColor;

            setForeground(textColor);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFocusable(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill = baseColor;
            if (getModel().isPressed()) {
                fill = pressColor;
            } else if (getModel().isRollover()) {
                fill = hoverColor;
            }

            // Subtle bottom shadow for tactile key depth
            g2.setColor(new Color(10, 22, 48, 120));
            g2.fillRoundRect(0, 3, getWidth(), getHeight() - 3, 14, 14);

            g2.setColor(fill);
            g2.fillRoundRect(0, getModel().isPressed() ? 2 : 0, getWidth(), getHeight() - 3, 14, 14);

            g2.setColor(getForeground());
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - 3 - fm.getHeight()) / 2 + fm.getAscent() + (getModel().isPressed() ? 2 : 0);
            g2.drawString(getText(), x, y);

            g2.dispose();
        }
    }

    /**
     * Pure calculation state machine separated from Swing UI for clarity and testability.
     */
    static class CalculatorEngine {
        private String display = "0";
        private String expression = "";
        private BigDecimal storedValue = null;
        private String pendingOperator = null;
        private BigDecimal lastOperand = null;
        private String lastOperator = null;
        private boolean startNewNumber = true;
        private boolean hasError = false;
        private boolean justEvaluated = false;

        String getDisplayText() {
            return display;
        }

        String getExpressionText() {
            return expression;
        }

        void clear() {
            display = "0";
            expression = "";
            storedValue = null;
            pendingOperator = null;
            lastOperand = null;
            lastOperator = null;
            startNewNumber = true;
            hasError = false;
            justEvaluated = false;
        }

        void inputDigit(char digit) {
            if (hasError) {
                clear();
            }
            if (justEvaluated) {
                expression = "";
                justEvaluated = false;
            }
            if (startNewNumber) {
                display = String.valueOf(digit);
                startNewNumber = false;
            } else if ("0".equals(display)) {
                display = String.valueOf(digit);
            } else if (countDigits(display) < MAX_INPUT_DIGITS) {
                display += digit;
            }
        }

        void inputDecimal() {
            if (hasError) {
                clear();
            }
            if (justEvaluated) {
                expression = "";
                justEvaluated = false;
            }
            if (startNewNumber) {
                display = "0.";
                startNewNumber = false;
            } else if (!display.contains(".")) {
                display += ".";
            }
        }

        void backspace() {
            if (hasError || justEvaluated) {
                clear();
                return;
            }
            if (startNewNumber) {
                return;
            }
            if (display.length() <= 1 || (display.length() == 2 && display.startsWith("-"))) {
                display = "0";
            } else {
                display = display.substring(0, display.length() - 1);
            }
        }

        void toggleSign() {
            if (hasError || "0".equals(display) || "0.".equals(display)) {
                return;
            }
            if (display.startsWith("-")) {
                display = display.substring(1);
            } else {
                display = "-" + display;
            }
            justEvaluated = false;
        }

        void setOperator(String op) {
            if (hasError) {
                return;
            }

            BigDecimal current = parseCurrent();
            if (pendingOperator != null && !startNewNumber) {
                BigDecimal result = apply(storedValue, current, pendingOperator);
                if (result == null) {
                    return;
                }
                storedValue = result;
                display = format(result);
            } else {
                storedValue = current;
            }

            pendingOperator = op;
            lastOperator = null;
            lastOperand = null;
            startNewNumber = true;
            justEvaluated = false;
            expression = format(storedValue) + " " + op;
        }

        void equalsPressed() {
            if (hasError) {
                return;
            }

            if (pendingOperator != null) {
                BigDecimal right = parseCurrent();
                BigDecimal left = storedValue != null ? storedValue : BigDecimal.ZERO;
                String op = pendingOperator;

                BigDecimal result = apply(left, right, op);
                if (result == null) {
                    return;
                }

                expression = format(left) + " " + op + " " + format(right) + " =";
                display = format(result);
                storedValue = result;
                lastOperand = right;
                lastOperator = op;
                pendingOperator = null;
                startNewNumber = true;
                justEvaluated = true;
            } else if (lastOperator != null && lastOperand != null) {
                BigDecimal left = parseCurrent();
                BigDecimal result = apply(left, lastOperand, lastOperator);
                if (result == null) {
                    return;
                }

                expression = format(left) + " " + lastOperator + " " + format(lastOperand) + " =";
                display = format(result);
                storedValue = result;
                startNewNumber = true;
                justEvaluated = true;
            }
        }

        private BigDecimal apply(BigDecimal left, BigDecimal right, String op) {
            switch (op) {
                case "+":
                    return left.add(right, CALC_CONTEXT);
                case "−":
                    return left.subtract(right, CALC_CONTEXT);
                case "×":
                    return left.multiply(right, CALC_CONTEXT);
                case "÷":
                    if (right.compareTo(BigDecimal.ZERO) == 0) {
                        display = "Cannot divide by 0";
                        expression = format(left) + " ÷ 0 =";
                        hasError = true;
                        pendingOperator = null;
                        storedValue = null;
                        startNewNumber = true;
                        justEvaluated = false;
                        return null;
                    }
                    return left.divide(right, CALC_CONTEXT);
                default:
                    return right;
            }
        }

        private BigDecimal parseCurrent() {
            try {
                return new BigDecimal(display);
            } catch (NumberFormatException ex) {
                return BigDecimal.ZERO;
            }
        }

        private static int countDigits(String s) {
            int count = 0;
            for (int i = 0; i < s.length(); i++) {
                if (Character.isDigit(s.charAt(i))) {
                    count++;
                }
            }
            return count;
        }

        static String format(BigDecimal value) {
            if (value.compareTo(BigDecimal.ZERO) == 0) {
                return "0";
            }
            BigDecimal normalized = value.stripTrailingZeros();
            String plain = normalized.toPlainString();
            if (plain.length() <= 16) {
                return plain;
            }
            return normalized.round(new MathContext(10, RoundingMode.HALF_UP)).toString();
        }
    }
}
