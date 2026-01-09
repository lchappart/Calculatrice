import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class Calculatrice extends JFrame {
    private JTextField display;
    private String currentNumber = "0";
    private String previousNumber = "";
    private String operator = "";
    private boolean newNumber = true;
    private boolean darkTheme = false;
    private List<String> history = new ArrayList<>();
    private JTextArea historyArea;
    private JPanel buttonPanel;
    
    private Color lightBg = new Color(245, 245, 245);
    private Color lightFg = new Color(0, 0, 0);
    private Color darkBg = new Color(30, 30, 30);
    private Color darkFg = new Color(255, 255, 255);
    private Color lightButton = new Color(240, 240, 240);
    private Color darkButton = new Color(50, 50, 50);
    private Color lightOperator = new Color(200, 200, 200);
    private Color darkOperator = new Color(70, 70, 70);
    
    public Calculatrice() {
        setTitle("Calculatrice");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        display = new JTextField("0");
        display.setEditable(false);
        display.setFont(new Font("Arial", Font.BOLD, 32));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(display, BorderLayout.NORTH);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        createButtons();
        
        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        
        JPanel sidePanel = new JPanel(new BorderLayout());
        sidePanel.setBorder(BorderFactory.createTitledBorder("Historique"));
        
        historyArea = new JTextArea(10, 15);
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(historyArea);
        sidePanel.add(scrollPane, BorderLayout.CENTER);
        
        JButton clearHistoryBtn = new JButton("Effacer l'historique");
        clearHistoryBtn.addActionListener(e -> {
            history.clear();
            historyArea.setText("");
        });
        sidePanel.add(clearHistoryBtn, BorderLayout.SOUTH);
        
        mainPanel.add(sidePanel, BorderLayout.EAST);
        
        JButton themeBtn = new JButton("Thème");
        themeBtn.addActionListener(e -> toggleTheme());
        add(themeBtn, BorderLayout.SOUTH);
        
        add(mainPanel, BorderLayout.CENTER);
        
        setupKeyboard();
        applyTheme();
        
        setSize(600, 500);
        setLocationRelativeTo(null);
        setResizable(false);
    }
    
    private void createButtons() {
        String[] buttons = {
            "C", "DEL", "%", "÷",
            "√", "x²", "1/x", "×",
            "7", "8", "9", "−",
            "4", "5", "6", "+",
            "1", "2", "3", "±",
            "0", ".", "="
        };
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        int index = 0;
        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 4; col++) {
                if (row == 5 && col == 2) {
                    gbc.gridx = 2;
                    gbc.gridy = 5;
                    gbc.gridwidth = 2;
                    if (index < buttons.length) {
                        JButton btn = new JButton(buttons[index]);
                        btn.setFont(new Font("Arial", Font.BOLD, 18));
                        btn.addActionListener(new ButtonListener());
                        buttonPanel.add(btn, gbc);
                    }
                    break;
                } else if (index < buttons.length) {
                    gbc.gridx = col;
                    gbc.gridy = row;
                    gbc.gridwidth = 1;
                    JButton btn = new JButton(buttons[index]);
                    btn.setFont(new Font("Arial", Font.BOLD, 18));
                    btn.addActionListener(new ButtonListener());
                    buttonPanel.add(btn, gbc);
                    index++;
                }
            }
            if (row == 5) break;
        }
    }
    
    private void setupKeyboard() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                char key = e.getKeyChar();
                int code = e.getKeyCode();
                
                if (key >= '0' && key <= '9') {
                    appendNumber(String.valueOf(key));
                } else if (key == '.') {
                    appendDecimal();
                } else if (key == '+' || key == '-') {
                    setOperator(String.valueOf(key));
                } else if (key == '*') {
                    setOperator("×");
                } else if (key == '/') {
                    setOperator("÷");
                } else if (code == KeyEvent.VK_ENTER || key == '=') {
                    calculate();
                } else if (code == KeyEvent.VK_BACK_SPACE || code == KeyEvent.VK_DELETE) {
                    deleteLast();
                } else if (code == KeyEvent.VK_ESCAPE) {
                    clear();
                }
            }
        });
        setFocusable(true);
    }
    
    private void toggleTheme() {
        darkTheme = !darkTheme;
        applyTheme();
    }
    
    private void applyTheme() {
        Color bg = darkTheme ? darkBg : lightBg;
        Color fg = darkTheme ? darkFg : lightFg;
        Color btnColor = darkTheme ? darkButton : lightButton;
        Color op = darkTheme ? darkOperator : lightOperator;
        
        getContentPane().setBackground(bg);
        display.setBackground(bg);
        display.setForeground(fg);
        buttonPanel.setBackground(bg);
        
        for (Component comp : buttonPanel.getComponents()) {
            if (comp instanceof JButton) {
                JButton btn = (JButton) comp;
                String text = btn.getText();
                if (text.matches("[0-9.]")) {
                    btn.setBackground(btnColor);
                    btn.setForeground(fg);
                } else if (text.matches("[+−×÷=]")) {
                    btn.setBackground(op);
                    btn.setForeground(fg);
                } else {
                    btn.setBackground(btnColor);
                    btn.setForeground(fg);
                }
            }
        }
    }
    
    private void appendNumber(String number) {
        if (newNumber) {
            currentNumber = number;
            newNumber = false;
        } else {
            if (currentNumber.equals("0")) {
                currentNumber = number;
            } else {
                currentNumber += number;
            }
        }
        updateDisplay();
    }
    
    private void appendDecimal() {
        if (newNumber) {
            currentNumber = "0.";
            newNumber = false;
        } else if (!currentNumber.contains(".")) {
            currentNumber += ".";
        }
        updateDisplay();
    }
    
    private void setOperator(String op) {
        if (!previousNumber.isEmpty() && !operator.isEmpty() && !newNumber) {
            calculate();
        }
        operator = op;
        previousNumber = currentNumber;
        newNumber = true;
    }
    
    private void calculate() {
        if (previousNumber.isEmpty() || operator.isEmpty() || newNumber) {
            return;
        }
        
        try {
            double prev = Double.parseDouble(previousNumber);
            double curr = Double.parseDouble(currentNumber);
            double result = 0;
            
            String expression = previousNumber + " " + operator + " " + currentNumber + " = ";
            
            switch (operator) {
                case "+":
                    result = prev + curr;
                    break;
                case "−":
                    result = prev - curr;
                    break;
                case "×":
                    result = prev * curr;
                    break;
                case "÷":
                    if (curr == 0) {
                        showError("Division par zéro");
                        return;
                    }
                    result = prev / curr;
                    break;
            }
            
            expression += formatResult(result);
            history.add(expression);
            updateHistory();
            
            currentNumber = formatResult(result);
            previousNumber = "";
            operator = "";
            newNumber = true;
            updateDisplay();
            
            if (!operator.isEmpty()) {
                newNumber = false;
            }
        } catch (NumberFormatException e) {
            showError("Erreur de calcul");
        }
    }
    
    private void performScientificOperation(String op) {
        try {
            double num = Double.parseDouble(currentNumber);
            double result = 0;
            String expression = "";
            
            switch (op) {
                case "√":
                    if (num < 0) {
                        showError("Racine négative impossible");
                        return;
                    }
                    result = Math.sqrt(num);
                    expression = "√(" + currentNumber + ") = " + formatResult(result);
                    break;
                case "x²":
                    result = num * num;
                    expression = currentNumber + "² = " + formatResult(result);
                    break;
                case "1/x":
                    if (num == 0) {
                        showError("Division par zéro");
                        return;
                    }
                    result = 1.0 / num;
                    expression = "1/(" + currentNumber + ") = " + formatResult(result);
                    break;
            }
            
            history.add(expression);
            updateHistory();
            currentNumber = formatResult(result);
            newNumber = true;
            updateDisplay();
        } catch (NumberFormatException e) {
            showError("Erreur de calcul");
        }
    }
    
    private void calculatePercentage() {
        try {
            double num = Double.parseDouble(currentNumber);
            double result = num / 100.0;
            String expression = currentNumber + "% = " + formatResult(result);
            history.add(expression);
            updateHistory();
            currentNumber = formatResult(result);
            newNumber = true;
            updateDisplay();
        } catch (NumberFormatException e) {
            showError("Erreur de calcul");
        }
    }
    
    private void toggleSign() {
        try {
            double num = Double.parseDouble(currentNumber);
            currentNumber = formatResult(-num);
            updateDisplay();
        } catch (NumberFormatException e) {
            showError("Erreur");
        }
    }
    
    private void clear() {
        currentNumber = "0";
        previousNumber = "";
        operator = "";
        newNumber = true;
        updateDisplay();
    }
    
    private void deleteLast() {
        if (!newNumber && currentNumber.length() > 1) {
            currentNumber = currentNumber.substring(0, currentNumber.length() - 1);
        } else {
            currentNumber = "0";
            newNumber = true;
        }
        updateDisplay();
    }
    
    private void updateDisplay() {
        display.setText(currentNumber);
    }
    
    private void updateHistory() {
        StringBuilder sb = new StringBuilder();
        for (int i = history.size() - 1; i >= 0 && i >= history.size() - 20; i--) {
            sb.append(history.get(i)).append("\n");
        }
        historyArea.setText(sb.toString());
    }
    
    private String formatResult(double result) {
        if (result == (long) result) {
            return String.valueOf((long) result);
        } else {
            return String.format("%.10f", result).replaceAll("0*$", "").replaceAll("\\.$", "");
        }
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
        clear();
    }
    
    private class ButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String command = ((JButton) e.getSource()).getText();
            
            switch (command) {
                case "0":
                case "1":
                case "2":
                case "3":
                case "4":
                case "5":
                case "6":
                case "7":
                case "8":
                case "9":
                    appendNumber(command);
                    break;
                case ".":
                    appendDecimal();
                    break;
                case "+":
                case "−":
                case "×":
                case "÷":
                    if (!previousNumber.isEmpty() && !operator.isEmpty() && !newNumber) {
                        calculate();
                        setOperator(command);
                    } else {
                        setOperator(command);
                    }
                    break;
                case "=":
                    calculate();
                    break;
                case "C":
                    clear();
                    break;
                case "DEL":
                    deleteLast();
                    break;
                case "%":
                    calculatePercentage();
                    break;
                case "±":
                    toggleSign();
                    break;
                case "√":
                case "x²":
                case "1/x":
                    performScientificOperation(command);
                    break;
            }
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new Calculatrice().setVisible(true);
        });
    }
}
