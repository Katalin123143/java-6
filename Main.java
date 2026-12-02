import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Лабораторна робота №6. Графічний інтерфейс (Swing). Варіант 2. Головне вікно-меню. */
public class Main6 {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Лабораторна робота №6 (варіант 2)");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLayout(new GridLayout(3, 1, 10, 10));
            ((JComponent) frame.getContentPane()).setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

            JLabel title = new JLabel("Оберіть завдання", SwingConstants.CENTER);
            JButton b1 = new JButton("Завдання 1: Конвертер довжин та мас");
            JButton b2 = new JButton("Завдання 2: Форма замовлення піци");
            b1.addActionListener(e -> new ConverterFrame().setVisible(true));
            b2.addActionListener(e -> new PizzaFrame().setVisible(true));

            frame.add(title);
            frame.add(b1);
            frame.add(b2);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}

class ConverterFrame extends JFrame {
    static class Conversion {
        final String from, to, kind;   
        final double factor;          

        Conversion(String from, String to, double factor, String kind) {
            this.from = from;
            this.to = to;
            this.factor = factor;
            this.kind = kind;
        }

        @Override
        public String toString() { return from + " → " + to; }
    }

    private static final Conversion[] CONVERSIONS = {
        new Conversion("км", "милі", 0.621371, "довжина"),
        new Conversion("милі", "км", 1.609344, "довжина"),
        new Conversion("м", "фути", 3.280840, "довжина"),
        new Conversion("фути", "м", 0.3048, "довжина"),
        new Conversion("кг", "фунти", 2.204623, "маса"),
        new Conversion("фунти", "кг", 0.453592, "маса"),
    };

    final JTextField input = new JTextField(12);
    final JComboBox<Conversion> units = new JComboBox<>(CONVERSIONS);
    final JButton convert = new JButton("Перевести");
    final JLabel result = new JLabel("Результат: ", SwingConstants.CENTER);

    ConverterFrame() {
        super("Конвертер довжин та мас");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Значення:"));
        form.add(input);
        form.add(new JLabel("Одиниці:"));
        form.add(units);

        result.setFont(result.getFont().deriveFont(Font.BOLD, 15f));
        result.setBorder(BorderFactory.createTitledBorder("Результат"));

        add(form, BorderLayout.NORTH);
        add(convert, BorderLayout.CENTER);
        add(result, BorderLayout.SOUTH);

        convert.addActionListener(e -> calculate());
        input.addActionListener(e -> calculate());  

        pack();
        setMinimumSize(new Dimension(380, getHeight()));
        setLocationRelativeTo(null);
    }

    private void calculate() {
        String text = input.getText().trim();
        if (!text.matches("-?\\d+([.,]\\d+)?")) {
            error("Введіть число (літери, порожнє поле та інші символи не допускаються).");
            return;
        }
        double value = Double.parseDouble(text.replace(',', '.'));
        Conversion c = (Conversion) units.getSelectedItem();
        if (value < 0) {
            error("Значення (" + c.kind + ") не може бути від'ємним.");
            return;
        }
        result.setText(fmt(value) + " " + c.from + " = " + fmt(value * c.factor) + " " + c.to);
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Помилка введення", JOptionPane.ERROR_MESSAGE);
    }

    static String fmt(double v) {
        return new BigDecimal(v).setScale(4, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }
}

/** Завдання 2 (варіант 2): форма замовлення піци. */
class PizzaFrame extends JFrame {
    private static final String[] SIZES = {"Мала", "Середня", "Велика"};
    private static final int[] SIZE_PRICES = {100, 140, 180};
    private static final String[] EXTRAS = {"Сир", "Гриби", "Соус"};
    private static final int[] EXTRA_PRICES = {20, 25, 10};

    final JRadioButton[] sizeButtons = new JRadioButton[SIZES.length];
    final JCheckBox[] extraBoxes = new JCheckBox[EXTRAS.length];
    final JTextField address = new JTextField(20);
    final JLabel priceLabel = new JLabel();
    final JButton order = new JButton("Оформити");
    final JButton reset = new JButton("Скинути");

    PizzaFrame() {
        super("Замовлення піци");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel sizePanel = new JPanel(new GridLayout(SIZES.length, 1));
        sizePanel.setBorder(BorderFactory.createTitledBorder("Розмір піци"));
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < SIZES.length; i++) {
            sizeButtons[i] = new JRadioButton(SIZES[i] + " — " + SIZE_PRICES[i] + " грн");
            group.add(sizeButtons[i]);
            sizePanel.add(sizeButtons[i]);
            sizeButtons[i].addActionListener(e -> updatePrice());
        }

        JPanel extraPanel = new JPanel(new GridLayout(EXTRAS.length, 1));
        extraPanel.setBorder(BorderFactory.createTitledBorder("Додаткові інгредієнти"));
        for (int i = 0; i < EXTRAS.length; i++) {
            extraBoxes[i] = new JCheckBox(EXTRAS[i] + " +" + EXTRA_PRICES[i] + " грн");
            extraPanel.add(extraBoxes[i]);
            extraBoxes[i].addActionListener(e -> updatePrice());
        }

        JPanel choices = new JPanel(new GridLayout(1, 2, 10, 0));
        choices.add(sizePanel);
        choices.add(extraPanel);

        JPanel bottom = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 4);
        gc.anchor = GridBagConstraints.WEST;
        gc.gridx = 0; gc.gridy = 0;
        bottom.add(new JLabel("Адреса доставки:"), gc);
        gc.gridx = 1; gc.fill = GridBagConstraints.HORIZONTAL; gc.weightx = 1;
        bottom.add(address, gc);
        gc.gridx = 0; gc.gridy = 1; gc.gridwidth = 2; gc.weightx = 0;
        priceLabel.setFont(priceLabel.getFont().deriveFont(Font.BOLD, 16f));
        bottom.add(priceLabel, gc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        buttons.add(order);
        buttons.add(reset);

        JPanel south = new JPanel(new BorderLayout());
        south.add(bottom, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);

        add(choices, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        order.addActionListener(e -> placeOrder());
        reset.addActionListener(e -> resetForm());

        resetForm();
        pack();
        setLocationRelativeTo(null);
    }

    void resetForm() {
        sizeButtons[1].setSelected(true); 
        for (JCheckBox box : extraBoxes) box.setSelected(false);
        address.setText("");
        updatePrice();
    }

    private int selectedSize() {
        for (int i = 0; i < sizeButtons.length; i++) if (sizeButtons[i].isSelected()) return i;
        return 1;
    }

    private int totalPrice() {
        int sum = SIZE_PRICES[selectedSize()];
        for (int i = 0; i < extraBoxes.length; i++) if (extraBoxes[i].isSelected()) sum += EXTRA_PRICES[i];
        return sum;
    }

    private void updatePrice() {
        priceLabel.setText("Вартість: " + totalPrice() + " грн");
    }

    private void placeOrder() {
        String addr = address.getText().trim();
        if (addr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введіть адресу доставки.",
                    "Увага", JOptionPane.WARNING_MESSAGE);
            address.requestFocus();
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("ЧЕК ЗАМОВЛЕННЯ\n").append("------------------------------\n");
        sb.append("Піца: ").append(SIZES[selectedSize()].toLowerCase()).append(" — ")
          .append(SIZE_PRICES[selectedSize()]).append(" грн\n");
        boolean any = false;
        for (int i = 0; i < extraBoxes.length; i++) {
            if (extraBoxes[i].isSelected()) {
                if (!any) { sb.append("Додатково:\n"); any = true; }
                sb.append("  ").append(EXTRAS[i]).append(" — ").append(EXTRA_PRICES[i]).append(" грн\n");
            }
        }
        if (!any) sb.append("Додатково: без добавок\n");
        sb.append("Адреса: ").append(addr).append("\n");
        sb.append("------------------------------\n");
        sb.append("РАЗОМ: ").append(totalPrice()).append(" грн\n");

        JDialog dialog = new JDialog(this, "Чек замовлення", true);
        JTextArea area = new JTextArea(sb.toString(), 12, 34);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JButton ok = new JButton("OK");
        ok.addActionListener(e -> dialog.dispose());
        dialog.add(new JScrollPane(area), BorderLayout.CENTER);
        JPanel p = new JPanel();
        p.add(ok);
        dialog.add(p, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}
