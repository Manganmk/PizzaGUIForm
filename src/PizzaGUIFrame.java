import javax.swing.*;
import java.awt.*;

public class PizzaGUIFrame extends JFrame
{
    private static final String[] SIZES = {"Small", "Medium", "Large", "Super"};
    private static final double[] SIZE_PRICES = {8.00, 12.00, 16.00, 20.00};
    private static final String[] TOPPINGS = {"Ground Beef", "Mayonaise", "Sprinkles", "Onions",
            "Green Peppers", "Tire Shavings...", "Pineapple", "Extra Cheese"};
    private static final double TOPPING_PRICE = 1.00;
    private static final double TAX_RATE = 0.07;

    private JPanel mainPanel;
    private JPanel optionsPanel;
    private JPanel crustPanel;
    private JPanel sizePanel;
    private JPanel toppingsPanel;
    private JPanel receiptPanel;
    private JPanel buttonPanel;

    private JRadioButton thinButton;
    private JRadioButton regularButton;
    private JRadioButton deepDishButton;
    private ButtonGroup crustGroup;

    private JComboBox<String> sizeBox;

    private JCheckBox[] toppingBoxes = new JCheckBox[TOPPINGS.length];

    private JTextArea receiptArea;
    private JScrollPane scrollPane;

    private JButton orderButton;
    private JButton clearButton;
    private JButton quitButton;

    private Font labelFont = new Font("SansSerif", Font.PLAIN, 16);
    private Font buttonFont = new Font("SansSerif", Font.BOLD, 18);

    public PizzaGUIFrame()
    {
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        createOptionsPanel();
        mainPanel.add(optionsPanel, BorderLayout.NORTH);

        createReceiptPanel();
        mainPanel.add(receiptPanel, BorderLayout.CENTER);

        createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        setSize(950, 750);
        setLocationRelativeTo(null);
    }

    private void createOptionsPanel()
    {
        optionsPanel = new JPanel(new BorderLayout(10, 0));

        JPanel leftSide = new JPanel(new GridLayout(2, 1, 0, 10));
        createCrustPanel();
        createSizePanel();
        leftSide.add(crustPanel);
        leftSide.add(sizePanel);

        createToppingsPanel();

        optionsPanel.add(leftSide, BorderLayout.WEST);
        optionsPanel.add(toppingsPanel, BorderLayout.CENTER);
    }

    private void createCrustPanel()
    {
        crustPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        crustPanel.setBorder(BorderFactory.createTitledBorder("Crust"));

        thinButton = new JRadioButton("Thin");
        regularButton = new JRadioButton("Regular");
        deepDishButton = new JRadioButton("Deep-dish");

        crustGroup = new ButtonGroup();
        crustGroup.add(thinButton);
        crustGroup.add(regularButton);
        crustGroup.add(deepDishButton);

        thinButton.setFont(labelFont);
        regularButton.setFont(labelFont);
        deepDishButton.setFont(labelFont);

        crustPanel.add(thinButton);
        crustPanel.add(regularButton);
        crustPanel.add(deepDishButton);
    }

    private void createSizePanel()
    {
        sizePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        sizePanel.setBorder(BorderFactory.createTitledBorder("Size"));

        sizeBox = new JComboBox<>(SIZES);
        sizeBox.setFont(labelFont);
        sizeBox.setSelectedIndex(-1);

        JLabel priceLabel = new JLabel("Small $8  |  Medium $12  |  Large $16  |  Super $20");
        priceLabel.setFont(new Font("SansSerif", Font.ITALIC, 13));

        sizePanel.add(sizeBox);
        sizePanel.add(priceLabel);
    }

    private void createToppingsPanel()
    {
        toppingsPanel = new JPanel(new GridLayout(4, 2, 10, 5));
        toppingsPanel.setBorder(BorderFactory.createTitledBorder("Toppings ($1.00 each)"));

        for (int i = 0; i < TOPPINGS.length; i++)
        {
            toppingBoxes[i] = new JCheckBox(TOPPINGS[i]);
            toppingBoxes[i].setFont(labelFont);
            toppingsPanel.add(toppingBoxes[i]);
        }
    }

    private void createReceiptPanel()
    {
        receiptPanel = new JPanel(new BorderLayout());
        receiptPanel.setBorder(BorderFactory.createTitledBorder("Your Order"));

        receiptArea = new JTextArea(14, 45);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 16));
        receiptArea.setEditable(false);
        receiptArea.setMargin(new Insets(5, 15, 5, 15));

        scrollPane = new JScrollPane(receiptArea);
        receiptPanel.add(scrollPane, BorderLayout.CENTER);
    }

    private void createButtonPanel()
    {
        buttonPanel = new JPanel(new GridLayout(1, 3, 30, 0));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(5, 100, 5, 100));

        orderButton = new JButton("Order");
        clearButton = new JButton("Clear");
        quitButton = new JButton("Quit");

        orderButton.setFont(buttonFont);
        clearButton.setFont(buttonFont);
        quitButton.setFont(buttonFont);

        orderButton.addActionListener(e -> placeOrder());
        clearButton.addActionListener(e -> clearForm());
        quitButton.addActionListener(e -> quit());

        buttonPanel.add(orderButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(quitButton);
    }

    private void placeOrder()
    {
        String crust = getSelectedCrust();
        int sizeIndex = sizeBox.getSelectedIndex();

        if (crust.isEmpty())
        {
            JOptionPane.showMessageDialog(this, "Please choose a crust.", "Missing Crust",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (sizeIndex == -1)
        {
            JOptionPane.showMessageDialog(this, "Please choose a size.", "Missing Size",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int toppingCount = 0;
        for (JCheckBox box : toppingBoxes)
        {
            if (box.isSelected())
            {
                toppingCount++;
            }
        }
        if (toppingCount == 0)
        {
            JOptionPane.showMessageDialog(this, "Please choose at least one topping.", "Missing Topping",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String line = "=".repeat(44) + "\n";
        String dashes = "-".repeat(44) + "\n";
        StringBuilder receipt = new StringBuilder();

        double basePrice = SIZE_PRICES[sizeIndex];
        double subTotal = basePrice;

        receipt.append(line);
        receipt.append(receiptLine(crust + " crust, " + SIZES[sizeIndex], basePrice));

        for (JCheckBox box : toppingBoxes)
        {
            if (box.isSelected())
            {
                receipt.append(receiptLine("  " + box.getText(), TOPPING_PRICE));
                subTotal += TOPPING_PRICE;
            }
        }

        double tax = Math.round(subTotal * TAX_RATE * 100) / 100.0;
        double total = subTotal + tax;

        receipt.append("\n");
        receipt.append(receiptLine("Sub-total:", subTotal));
        receipt.append(receiptLine("Tax:", tax));
        receipt.append(dashes);
        receipt.append(receiptLine("Total:", total));
        receipt.append(line);

        receiptArea.setText(receipt.toString());
        receiptArea.setCaretPosition(0);
    }

    private String receiptLine(String item, double price)
    {
        return String.format("%-34s%10s%n", item, String.format("$%.2f", price));
    }

    private String getSelectedCrust()
    {
        if (thinButton.isSelected())
        {
            return "Thin";
        }
        if (regularButton.isSelected())
        {
            return "Regular";
        }
        if (deepDishButton.isSelected())
        {
            return "Deep-dish";
        }
        return "";
    }

    private void clearForm()
    {
        crustGroup.clearSelection();
        sizeBox.setSelectedIndex(-1);
        for (JCheckBox box : toppingBoxes)
        {
            box.setSelected(false);
        }
        receiptArea.setText("");
    }

    private void quit()
    {
        int answer = JOptionPane.showConfirmDialog(this, "Are you sure you want to quit?", "Quit",
                JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION)
        {
            System.exit(0);
        }
    }
}
